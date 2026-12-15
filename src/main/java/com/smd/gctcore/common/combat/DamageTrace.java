package com.smd.gctcore.common.combat;

import baubles.api.cap.BaublesCapabilities;
import baubles.api.cap.IBaublesItemHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.smd.gctcore.misc.ItemRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.IEventListener;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class DamageTrace {
    private static final ThreadLocal<DamageTrace> ACTIVE = new ThreadLocal<>();
    private static final ThreadLocal<Origin> ORIGIN = new ThreadLocal<>();
    private static final ThreadLocal<PlayerAttack> PLAYER_ATTACK = new ThreadLocal<>();
    private static final String[] LISTENER_FIELDS = {"event_value", "canceled", "event_result", "knockback_x",
            "knockback_z", "knockback_attacker", "health", "absorption", "armor", "toughness", "attack_attribute"};

    private final EntityPlayerMP player;
    private final DamageSource source;
    private final List<ITextComponent> lines = new ArrayList<>();
    private final DamageTraceReport.Entry report = new DamageTraceReport.Entry(null);
    private DamageTraceReport.Entry section = report;
    private final float healthBefore;
    private boolean damageAnimation;
    private boolean reachedDamage;
    private float prevented;
    private double directPrevented;
    private final float incoming;
    private float afterDifficulty;
    private float resistanceInput;
    private DamageTraceReport.Entry resistanceParent;
    private float afterPotions;
    private boolean protectionApplied;

    private DamageTrace(EntityPlayerMP player, DamageSource source, float amount, @Nullable PlayerAttack attack) {
        this.player = player;
        this.source = source;
        this.incoming = this.afterDifficulty = amount;
        this.healthBefore = player.getHealth();
        Entity attacker = source.getTrueSource();
        Entity immediate = source.getImmediateSource();
        line("header", source.getDamageType(), name(attacker), name(immediate), number(amount));
        DamageTraceReport.Entry originSection = beginSection("report_origin");
        if (attack != null) {
            lines.addAll(attack.lines);
            attack.lines.clear();
            attack.report.moveChildrenTo(section);
        }
        Origin origin = ORIGIN.get();
        if (origin != null && origin.target == player && origin.source == source) {
            origin.describe.accept(this);
        } else if (attacker != null || immediate != null) {
            if (attacker instanceof EntityLivingBase) {
                attackAttribute((EntityLivingBase) attacker);
            }
            line("origin_unobserved");
        }
        line("traits", source.isUnblockable(), source.isDamageAbsolute(), source.isMagicDamage());
        section = originSection;
    }

    public static boolean traceHit(EntityPlayerMP player, DamageSource source, float amount, Operation<Boolean> hit) {
        DamageTrace previous = ACTIVE.get();
        if (!isCarried(player)) {
            if (previous == null) return hit.call(source, amount);
            ACTIVE.remove();
            try {
                return hit.call(source, amount);
            } finally {
                ACTIVE.set(previous);
            }
        }

        PlayerAttack attack = PLAYER_ATTACK.get();
        if (attack != null && (attack.target != player || attack.attacker != source.getTrueSource())) attack = null;
        DamageTrace trace = new DamageTrace(player, source, amount, attack);
        ACTIVE.set(trace);
        try {
            boolean accepted = hit.call(source, amount);
            trace.finish(accepted);
            if (attack == null) DamageTraceReport.save(player, trace.report, trace.lines);
            else attack.hits.add(trace);
            return accepted;
        } finally {
            if (previous == null) ACTIVE.remove();
            else ACTIVE.set(previous);
        }
    }

    public static boolean isCarried(EntityPlayerMP player) {
        Item probe = ItemRegistry.DAMAGE_TRACE;
        if (probe == null) return false;
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            if (player.inventory.getStackInSlot(i).getItem() == probe) return true;
        }
        IBaublesItemHandler baubles = player.getCapability(BaublesCapabilities.CAPABILITY_BAUBLES, null);
        if (baubles != null) {
            for (int i = 0; i < baubles.getSlots(); i++) {
                if (baubles.getStackInSlot(i).getItem() == probe) return true;
            }
        }
        return false;
    }

    public static boolean dispatch(Entity target, DamageSource source, float amount, Operation<Boolean> attack,
                                   Consumer<DamageTrace> describe) {
        Origin previous = ORIGIN.get();
        ORIGIN.set(new Origin(target, source, describe));
        try {
            return attack.call(target, source, amount);
        } finally {
            if (previous == null) ORIGIN.remove();
            else ORIGIN.set(previous);
        }
    }

    public static void tracePlayerAttack(EntityPlayer attacker, Entity target, Operation<Void> original) {
        PlayerAttack previous = PLAYER_ATTACK.get();
        if (!(target instanceof EntityPlayerMP) || !isCarried((EntityPlayerMP) target)) {
            if (previous == null) {
                original.call(target);
                return;
            }
            PLAYER_ATTACK.remove();
            try {
                original.call(target);
            } finally {
                PLAYER_ATTACK.set(previous);
            }
            return;
        }
        PlayerAttack attack = new PlayerAttack(attacker, (EntityPlayerMP) target);
        PLAYER_ATTACK.set(attack);
        try {
            original.call(target);
            if (!attack.lines.isEmpty()) {
                ITextComponent header = message(attack.hits.isEmpty() ? "listener_no_hit" : "listener_followup", name(attacker));
                attack.target.sendMessage(header);
                for (ITextComponent line : attack.lines) attack.target.sendMessage(line);
                if (attack.hits.isEmpty()) {
                    DamageTraceReport.Entry canceled = new DamageTraceReport.Entry(null);
                    attack.report.moveChildrenTo(canceled.add(header));
                    attack.lines.add(0, header);
                    DamageTraceReport.save(attack.target, canceled, attack.lines);
                } else {
                    DamageTrace last = attack.hits.get(attack.hits.size() - 1);
                    attack.report.moveChildrenTo(last.report.add(header));
                    last.lines.add(header);
                    last.lines.addAll(attack.lines);
                }
            }
            for (DamageTrace hit : attack.hits) DamageTraceReport.save(hit.player, hit.report, hit.lines);
        } finally {
            if (previous == null) PLAYER_ATTACK.remove();
            else PLAYER_ATTACK.set(previous);
        }
    }

    public static boolean tracesKnockback(Entity victim, @Nullable Entity attacker) {
        if (current(victim) != null) return true;
        PlayerAttack attack = PLAYER_ATTACK.get();
        return attack != null && attack.target == victim && attack.attacker == attacker;
    }

    @Nullable
    public static DamageTrace current(Entity entity) {
        DamageTrace trace = ACTIVE.get();
        return trace != null && trace.player == entity ? trace : null;
    }

    @Nullable
    public static DamageTrace current(Entity entity, DamageSource source) {
        DamageTrace trace = current(entity);
        return trace != null && trace.source == source ? trace : null;
    }

    public static void invokeListener(IEventListener listener, Event event, Operation<Void> original) {
        DamageTrace trace = ACTIVE.get();
        PlayerAttack attack = PLAYER_ATTACK.get();
        boolean hitEvent = trace != null && trace.matches(event);
        if (!hitEvent && (attack == null || !attack.matches(event))) {
            original.call(listener, event);
            return;
        }
        EntityLivingBase victim = hitEvent ? trace.player : attack.target;
        Entity attacker = hitEvent ? trace.source.getTrueSource() : attack.attacker;
        List<ITextComponent> output = hitEvent ? trace.lines : attack.lines;
        DamageTraceReport.Entry parent = hitEvent ? trace.section : attack.section;
        double directBefore = hitEvent ? trace.directPrevented : 0;
        Object[] before = snapshot(event, victim, attacker);
        original.call(listener, event);
        Object[] after = snapshot(event, victim, attacker);
        double direct = hitEvent ? trace.directPrevented - directBefore : 0;
        if (!Arrays.equals(before, after) || direct > 0) {
            ITextComponent label = message("listener", event.getClass().getName(), listener.toString());
            output.add(label);
            DamageTraceReport.Entry handler = parent.add(label);
            for (int i = 0; i < LISTENER_FIELDS.length; i++) {
                if (!Objects.equals(before[i], after[i])) {
                    ITextComponent change = message("listener_change", message("field." + LISTENER_FIELDS[i]),
                            display(before[i]), display(after[i]));
                    output.add(change);
                    handler.add(change);
                }
            }
            if (direct > 0) {
                ITextComponent change = message("listener_direct", number(direct));
                output.add(change);
                handler.add(change);
            }
        }
    }

    public static boolean reportEvent(Event event, Operation<Boolean> original) {
        DamageTrace trace = ACTIVE.get();
        PlayerAttack attack = PLAYER_ATTACK.get();
        boolean hitEvent = trace != null && trace.matches(event);
        if (!hitEvent && (attack == null || !attack.matches(event))) return original.call(event);

        DamageTraceReport.Entry parent = hitEvent ? trace.section : attack.section;
        String name = event.getClass().getSimpleName();
        DamageTraceReport.Entry group = parent.add(message("report_event", name));
        Float before = eventValue(event);
        if (hitEvent) trace.section = group;
        else attack.section = group;
        try {
            boolean canceled = original.call(event);
            Float after = eventValue(event);
            group.complete(before == null ? message("report_event", name)
                            : message("report_event_total", name, display(before), display(after)),
                    canceled ? message("report_canceled") : null);
            return canceled;
        } finally {
            if (hitEvent) trace.section = parent;
            else attack.section = parent;
        }
    }

    private boolean matches(Event event) {
        if (!(event instanceof EntityEvent) || ((EntityEvent) event).getEntity() != player) return false;
        if (event instanceof LivingAttackEvent) return ((LivingAttackEvent) event).getSource() == source;
        if (event instanceof LivingHurtEvent) return ((LivingHurtEvent) event).getSource() == source;
        if (event instanceof LivingDamageEvent) return ((LivingDamageEvent) event).getSource() == source;
        if (event instanceof LivingDeathEvent) return ((LivingDeathEvent) event).getSource() == source;
        return true;
    }

    private static Object[] snapshot(Event event, EntityLivingBase victim, @Nullable Entity attacker) {
        LivingKnockBackEvent knockback = event instanceof LivingKnockBackEvent ? (LivingKnockBackEvent) event : null;
        return new Object[]{eventValue(event), event.isCanceled(), event.hasResult() ? event.getResult() : null,
                knockback == null ? null : knockback.getRatioX(), knockback == null ? null : knockback.getRatioZ(),
                knockback == null ? null : knockback.getAttacker(),
                victim.getHealth(), victim.getAbsorptionAmount(), victim.getTotalArmorValue(),
                attributeValue(victim, SharedMonsterAttributes.ARMOR_TOUGHNESS),
                attributeValue(attacker, SharedMonsterAttributes.ATTACK_DAMAGE)};
    }

    @Nullable
    private static Double attributeValue(@Nullable Entity entity, IAttribute attribute) {
        if (!(entity instanceof EntityLivingBase)) return null;
        IAttributeInstance instance = ((EntityLivingBase) entity).getEntityAttribute(attribute);
        return instance == null ? null : instance.getAttributeValue();
    }

    @Nullable
    private static Float eventValue(Event event) {
        if (event instanceof LivingAttackEvent) return ((LivingAttackEvent) event).getAmount();
        if (event instanceof LivingHurtEvent) return ((LivingHurtEvent) event).getAmount();
        if (event instanceof LivingDamageEvent) return ((LivingDamageEvent) event).getAmount();
        if (event instanceof CriticalHitEvent) return ((CriticalHitEvent) event).getDamageModifier();
        return event instanceof LivingKnockBackEvent ? ((LivingKnockBackEvent) event).getStrength() : null;
    }

    private static String display(@Nullable Object value) {
        if (value instanceof Number) return number(((Number) value).doubleValue());
        return value instanceof Entity ? name((Entity) value) : String.valueOf(value);
    }

    public void attackAttribute(EntityLivingBase attacker) {
        IAttributeInstance attribute = attacker.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
        if (attribute != null) {
            line("attribute", number(attribute.getBaseValue()), number(attribute.getAttributeValue()));
        }
        ItemStack weapon = attacker.getHeldItemMainhand();
        if (!weapon.isEmpty()) line("weapon", weapon.getDisplayName());
    }

    public void amount(String stage, float before, float after) {
        line(stage, number(before), number(after), number(after - before));
    }

    public static void armorCalculation(float amount, float armor, float toughness, float result) {
        DamageTrace trace = ACTIVE.get();
        if (trace != null) {
            trace.line("armor_formula", number(armor), number(toughness), number(amount), number(result));
        }
    }

    public void difficulty(float amount) {
        amount("difficulty", incoming, amount);
        afterDifficulty = amount;
    }

    public void defenseInput(float amount) {
        amount("hit_window", afterDifficulty, amount);
    }

    public void beginResistance(float amount) {
        resistanceInput = amount;
        protectionApplied = false;
        resistanceParent = beginSection("report_potions");
    }

    public void protection(float amount, float protection, float result) {
        amount("resistance", resistanceInput, amount);
        line("protection", number(protection), number(amount), number(result));
        protectionApplied = true;
    }

    public void finishResistance(float result) {
        if (!protectionApplied) amount("resistance", resistanceInput, result);
        section.complete(message("report_potions_total", number(resistanceInput), number(result)), null);
        section = resistanceParent;
        afterPotions = result;
    }

    public void absorption(float amount) {
        amount("absorption", afterPotions, amount);
    }

    public void line(String key, Object... values) {
        ITextComponent entry = message(key, values);
        lines.add(entry);
        section.add(entry);
    }

    private DamageTraceReport.Entry beginSection(String key) {
        DamageTraceReport.Entry parent = section;
        section = parent.add(message(key));
        return parent;
    }

    public float measure(String key, float input, Supplier<Float> calculation) {
        DamageTraceReport.Entry parent = beginSection(key);
        DamageTraceReport.Entry group = section;
        try {
            float output = calculation.get();
            ITextComponent summary = message(key, number(input), number(output), number(output - input));
            lines.add(summary);
            group.complete(summary, null);
            return output;
        } finally {
            section = parent;
        }
    }

    private static ITextComponent message(String key, Object... values) {
        return new TextComponentTranslation("damage_trace.gctcore." + key, values);
    }

    public float prevent(float evaluated) {
        reachedDamage = true;
        if (evaluated > 0) prevented = Math.max(prevented, evaluated);
        return 0;
    }

    public void markAnimation() {
        damageAnimation = true;
    }

    public void preventDirect(float amount) {
        directPrevented += amount;
        line("direct", number(amount));
        prevented = Math.max(prevented, amount);
    }

    private void finish(boolean accepted) {
        if (!reachedDamage) line("stopped", accepted);
        if (prevented > 0 && !damageAnimation) player.world.setEntityState(player, (byte) 2);
        line("result", number(prevented), number(healthBefore), number(player.getHealth()));
        for (ITextComponent line : lines) player.sendMessage(line);
    }

    public static String number(double value) {
        return String.format(Locale.ROOT, "%.7g", value);
    }

    private static String name(@Nullable Entity entity) {
        return entity == null ? "-" : entity.getName();
    }

    private static final class Origin {
        private final Entity target;
        private final DamageSource source;
        private final Consumer<DamageTrace> describe;

        private Origin(Entity target, DamageSource source, Consumer<DamageTrace> describe) {
            this.target = target;
            this.source = source;
            this.describe = describe;
        }
    }

    private static final class PlayerAttack {
        private final EntityPlayer attacker;
        private final EntityPlayerMP target;
        private final List<ITextComponent> lines = new ArrayList<>();
        private final List<DamageTrace> hits = new ArrayList<>();
        private final DamageTraceReport.Entry report = new DamageTraceReport.Entry(null);
        private DamageTraceReport.Entry section = report;

        private PlayerAttack(EntityPlayer attacker, EntityPlayerMP target) {
            this.attacker = attacker;
            this.target = target;
        }

        private boolean matches(Event event) {
            if (event instanceof AttackEntityEvent) {
                AttackEntityEvent attack = (AttackEntityEvent) event;
                return attack.getEntityPlayer() == attacker && attack.getTarget() == target;
            }
            if (event instanceof CriticalHitEvent) {
                CriticalHitEvent critical = (CriticalHitEvent) event;
                return critical.getEntityPlayer() == attacker && critical.getTarget() == target;
            }
            if (event instanceof LivingKnockBackEvent) {
                LivingKnockBackEvent knockback = (LivingKnockBackEvent) event;
                return knockback.getEntityLiving() == target && knockback.getOriginalAttacker() == attacker;
            }
            return false;
        }

    }
}

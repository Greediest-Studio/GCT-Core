package com.smd.gctcore.common.mixin.vanilla.damagetrace;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.smd.gctcore.common.combat.DamageTrace;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.ISpecialArmor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ISpecialArmor.ArmorProperties.class, remap = false)
abstract class MixinArmorDamage {
    @WrapOperation(method = "applyArmor", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/util/CombatRules;getDamageAfterAbsorb(FFF)F"))
    private static float gctcore$vanillaArmor(float amount, float armor, float toughness,
                                             Operation<Float> original) {
        float result = original.call(amount, armor, toughness);
        DamageTrace.armorCalculation(amount, armor, toughness, result);
        return result;
    }

    @WrapOperation(method = "applyArmor", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/item/ItemStack;damageItem(ILnet/minecraft/entity/EntityLivingBase;)V"), require = 2)
    private static void gctcore$durability(ItemStack stack, int damage, EntityLivingBase wearer,
                                          Operation<Void> original) {
        if (DamageTrace.current(wearer) == null) original.call(stack, damage, wearer);
    }

    @WrapOperation(method = "applyArmor", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/common/ISpecialArmor;damageArmor(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;Lnet/minecraft/util/DamageSource;II)V"))
    private static void gctcore$specialDurability(ISpecialArmor item, EntityLivingBase wearer, ItemStack stack,
                                                 DamageSource source, int damage, int slot,
                                                 Operation<Void> original) {
        if (DamageTrace.current(wearer, source) == null) original.call(item, wearer, stack, source, damage, slot);
    }
}

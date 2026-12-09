package com.smd.gctcore.common.mixin.hooked;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.smd.gctcore.common.integration.hooked.VoidHookIntegration;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import thecodewarrior.hooked.common.HookType;
import thecodewarrior.hooked.common.HookTickHandler;
import thecodewarrior.hooked.common.capability.EnumHookStatus;
import thecodewarrior.hooked.common.capability.HookInfo;
import thecodewarrior.hooked.common.capability.HooksCap;
import thecodewarrior.hooked.common.items.ItemHook;

@Pseudo
@Mixin(targets = "thecodewarrior.hooked.common.HookTickHandler", remap = false)
public abstract class MixinHookTickHandler {
    @Redirect(method = "entityTick", at = @At(value = "INVOKE",
            target = "Lthecodewarrior/hooked/common/items/ItemHook$Companion;getType(Lnet/minecraft/item/ItemStack;)Lthecodewarrior/hooked/common/HookType;"))
    private HookType gctcore$recognizeVoidHookItem(ItemHook.Companion companion, ItemStack stack,
                                                   LivingEvent.LivingUpdateEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer
                && VoidHookIntegration.isVoidHookActive((EntityPlayer) event.getEntityLiving())) {
            return HookType.ENDER;
        }
        return companion.getType(stack);
    }

    @WrapOperation(method = "entityTick", at = @At(value = "INVOKE",
            target = "Lcom/teamwizardry/librarianlib/features/utilities/RaycastUtils;raycast$default(Lnet/minecraft/world/World;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;ZILjava/lang/Object;)Lnet/minecraft/util/math/RayTraceResult;"),
            require = 1)
    private RayTraceResult gctcore$plantVoidHookAtMaximumRange(World world, Vec3d start, Vec3d end,
            boolean stopOnLiquid, int mask, Object marker, Operation<RayTraceResult> original,
            LivingEvent.LivingUpdateEvent event) {
        RayTraceResult hit = original.call(world, start, end, stopOnLiquid, mask, marker);
        if ((hit != null && hit.typeOfHit != RayTraceResult.Type.MISS)
                || !(event.getEntityLiving() instanceof EntityPlayer)
                || !VoidHookIntegration.isVoidHookActive((EntityPlayer) event.getEntityLiving())) {
            return hit;
        }

        Vec3d direction = end.subtract(start).normalize();
        if (direction.lengthSquared() == 0.0D) return hit;

        Vec3d offset = start.subtract(HookTickHandler.INSTANCE.getWaistPos(event.getEntityLiving()));
        double along = offset.dotProduct(direction);
        // Intersect the aim ray with the range sphere. Hooked subtracts the tip length when planting.
        double remaining = along * along + HookType.ENDER.getRangeSq() - offset.lengthSquared();
        if (remaining < 0.0D) return hit;
        double distance = Math.sqrt(remaining) - along;
        if (distance <= 0.0D) return hit;
        Vec3d tip = start.add(direction.scale(distance + HookType.ENDER.getHookLength()));
        return new RayTraceResult(tip, EnumFacing.getFacingFromVector(
                (float) -direction.x, (float) -direction.y, (float) -direction.z), null);
    }

    @Redirect(method = "entityTick", slice = @Slice(
            from = @At(value = "INVOKE", target = "Lthecodewarrior/hooked/common/HookType;getRangeSq()I"),
            to = @At(value = "INVOKE", target = "Lthecodewarrior/hooked/common/capability/HookInfo;getBlock()Lnet/minecraft/util/math/BlockPos;")),
            at = @At(value = "INVOKE", target = "Lthecodewarrior/hooked/common/capability/HookInfo;setStatus(Lthecodewarrior/hooked/common/capability/EnumHookStatus;)V"), require = 1)
    private void gctcore$keepAirAnchorAttached(HookInfo hook, EnumHookStatus status,
            LivingEvent.LivingUpdateEvent event) {
        if (hook.getStatus() == EnumHookStatus.PLANTED && hook.getBlock() == null
                && event.getEntityLiving() instanceof EntityPlayer
                && VoidHookIntegration.isVoidHookActive((EntityPlayer) event.getEntityLiving())) return;
        hook.setStatus(status);
    }

    @Inject(method = "entityTick", at = @At("TAIL"))
    private void gctcore$retractVoidAnchorAtDestination(LivingEvent.LivingUpdateEvent event, CallbackInfo ci) {
        if (!(event.getEntityLiving() instanceof EntityPlayer)) return;

        EntityPlayer player = (EntityPlayer) event.getEntityLiving();
        if (!VoidHookIntegration.isVoidHookActive(player)) return;

        HooksCap cap = player.getCapability(HooksCap.Companion.getCAPABILITY(), null);
        if (cap == null) return;

        Vec3d waist = HookTickHandler.INSTANCE.getWaistPos(player);
        boolean arrived = false;
        for (HookInfo hook : cap.getHooks()) {
            if (hook.getStatus() == EnumHookStatus.PLANTED && hook.getBlock() == null
                    && hook.getPos().squareDistanceTo(waist) <= 0.25D) {
                hook.setStatus(EnumHookStatus.TORETRACT);
                arrived = true;
            }
        }
        if (arrived) {
            cap.updatePos();
            cap.update(player);
        }
    }
}

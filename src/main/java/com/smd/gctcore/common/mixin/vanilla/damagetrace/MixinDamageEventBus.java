package com.smd.gctcore.common.mixin.vanilla.damagetrace;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.smd.gctcore.common.combat.DamageTrace;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventBus;
import net.minecraftforge.fml.common.eventhandler.IEventListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = EventBus.class, remap = false)
abstract class MixinDamageEventBus {
    @WrapOperation(method = "post", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/fml/common/eventhandler/IEventListener;invoke(Lnet/minecraftforge/fml/common/eventhandler/Event;)V"))
    private void gctcore$observeListener(IEventListener listener, Event event, Operation<Void> original) {
        DamageTrace.invokeListener(listener, event, original);
    }
}

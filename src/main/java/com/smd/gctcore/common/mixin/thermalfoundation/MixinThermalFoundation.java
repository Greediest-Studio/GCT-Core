package com.smd.gctcore.common.mixin.thermalfoundation;

import cofh.thermalfoundation.ThermalFoundation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ThermalFoundation.class, remap = false)
public abstract class MixinThermalFoundation {
    @Redirect(method = "preInit", at = @At(value = "INVOKE",
            target = "Lcofh/thermalfoundation/init/TFEquipment;preInit()V"), require = 1)
    private void gctcore$skipEquipmentRegistration() {
        // 整合包不注册热力装备；两台机器也不再生成对应的回收配方。
    }
}

package com.smd.gctcore.common.mixin.thermalexpansion;

import cofh.thermalexpansion.util.managers.machine.PulverizerManager;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(value = PulverizerManager.class, remap = false)
public abstract class MixinPulverizerManager {
    @Unique
    private static final String ADD_RECYCLE = "Lcofh/thermalexpansion/util/managers/machine/PulverizerManager;"
            + "addRecycleRecipe(ILnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;I)V";

    // 只跳过两组热力装备的回收，保留两组前面的原版木制和钻石装备配方。
    @WrapWithCondition(method = "initialize", at = {
            @At(value = "INVOKE", target = ADD_RECYCLE, slice = "thermalWood"),
            @At(value = "INVOKE", target = ADD_RECYCLE, slice = "thermalDiamond")
    }, slice = {
            @Slice(id = "thermalWood", from = @At(value = "FIELD", ordinal = 0,
                    target = "Lcofh/thermalfoundation/init/TFEquipment$ToolSetVanilla;WOOD:Lcofh/thermalfoundation/init/TFEquipment$ToolSetVanilla;"),
                    to = @At(value = "FIELD", remap = true, target = "Lnet/minecraft/init/Items;DIAMOND:Lnet/minecraft/item/Item;")),
            @Slice(id = "thermalDiamond", from = @At(value = "FIELD", ordinal = 0,
                    target = "Lcofh/thermalfoundation/init/TFEquipment$ToolSetVanilla;DIAMOND:Lcofh/thermalfoundation/init/TFEquipment$ToolSetVanilla;"),
                    to = @At(value = "INVOKE", target = "Lnet/minecraftforge/oredict/OreDictionary;getOreNames()[Ljava/lang/String;"))
    }, require = 14, allow = 14)
    private static boolean gctcore$skipEquipmentRecycling(int energy, ItemStack input, ItemStack output, int count) {
        return false;
    }
}

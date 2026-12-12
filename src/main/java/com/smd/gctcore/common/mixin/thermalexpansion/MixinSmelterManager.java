package com.smd.gctcore.common.mixin.thermalexpansion;

import cofh.thermalexpansion.util.managers.machine.SmelterManager;
import net.minecraftforge.oredict.OreDictionary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SmelterManager.class, remap = false)
public abstract class MixinSmelterManager {
    @Shadow
    private static boolean isStandardOre(String name) {
        throw new AssertionError();
    }

    @Shadow
    private static void addDefaultRecipes(String oreType, String name) {
        throw new AssertionError();
    }

    // 原版装备的最后一条回收配方是金马铠；跳过后续的热力装备组，只补跑末尾的矿辞扫描。
    @Inject(method = "initialize", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lcofh/thermalexpansion/util/managers/machine/SmelterManager;"
                    + "addRecycleRecipe(ILnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;IZ)V"),
            slice = @Slice(from = @At(value = "FIELD", remap = true,
                    target = "Lnet/minecraft/init/Items;GOLDEN_HORSE_ARMOR:Lnet/minecraft/item/Item;"),
                    to = @At(value = "FIELD", ordinal = 0,
                            target = "Lcofh/thermalfoundation/init/TFEquipment$ToolSetVanilla;IRON:Lcofh/thermalfoundation/init/TFEquipment$ToolSetVanilla;")),
            cancellable = true, require = 1, allow = 1)
    private static void gctcore$skipEquipmentRecycling(CallbackInfo ci) {
        for (String ore : OreDictionary.getOreNames()) {
            int prefixLength = ore.startsWith("ore") ? 3 : ore.startsWith("dust") ? 4 : 0;
            if (prefixLength != 0 && isStandardOre(ore)) {
                addDefaultRecipes(ore.substring(prefixLength), "");
            }
        }
        ci.cancel();
    }
}

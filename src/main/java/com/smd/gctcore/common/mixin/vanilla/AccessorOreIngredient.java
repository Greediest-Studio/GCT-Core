package com.smd.gctcore.common.mixin.vanilla;

import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.oredict.OreIngredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = OreIngredient.class, remap = false)
public interface AccessorOreIngredient {

    @Accessor("ores")
    NonNullList<ItemStack> gctcore$getRawOres();
}

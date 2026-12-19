package com.smd.gctcore.common.mixin.tconstruct;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.smd.gctcore.common.optimization.TinkerOredictMeltingOptimizer.MeltingIndex;
import com.smd.gctcore.common.optimization.TinkerOredictMeltingOptimizer.OreIndex;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import slimeknights.tconstruct.library.smeltery.MeltingRecipe;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;

@Mixin(value = TinkerSmeltery.class, remap = false)
public abstract class MixinTinkerSmeltery {

    @Redirect(method = "registerRecipeOredictMelting()V", at = @At(value = "INVOKE",
            target = "Lslimeknights/tconstruct/library/TinkerRegistry;getMelting(Lnet/minecraft/item/ItemStack;)Lslimeknights/tconstruct/library/smeltery/MeltingRecipe;"), require = 1)
    private static MeltingRecipe gctcore$findMelting(ItemStack output,
            @Share("meltingIndex") LocalRef<MeltingIndex> index) {
        if (index.get() == null) {
            index.set(new MeltingIndex(AccessorTinkerRegistry.gctcore$getMeltingRegistry()));
        }
        return index.get().find(output);
    }

    @Redirect(method = "registerRecipeOredictMelting()V", at = @At(value = "INVOKE",
            target = "Lit/unimi/dsi/fastutil/objects/Object2ObjectOpenHashMap;keySet()Lit/unimi/dsi/fastutil/objects/ObjectSet;"), require = 1)
    private static ObjectSet<ItemStack> gctcore$oreCandidates(Object2ObjectOpenHashMap<ItemStack, ?> ores,
            @Local Ingredient ingredient, @Share("oreIndex") LocalRef<OreIndex> index) {
        if (index.get() == null) {
            index.set(new OreIndex(ores.keySet()));
        }
        return index.get().candidates(ingredient);
    }
}

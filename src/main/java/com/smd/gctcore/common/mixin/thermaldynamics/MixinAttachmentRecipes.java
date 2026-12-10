package com.smd.gctcore.common.mixin.thermaldynamics;

import cofh.core.util.helpers.RecipeHelper;
import cofh.thermaldynamics.init.TDItems;
import cofh.thermaldynamics.item.ItemFilter;
import cofh.thermaldynamics.item.ItemRetriever;
import cofh.thermaldynamics.item.ItemServo;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.event.RegistryEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TDItems.class, remap = false)
abstract class MixinAttachmentRecipes {
    @Inject(method = "registerRecipes", at = @At("RETURN"), require = 1)
    private void gctcore$registerTierRecipes(RegistryEvent.Register<IRecipe> event, CallbackInfo ci) {
        for (ConductiveTier tier : ConductiveTier.values()) {
            gctcore$registerAttachment(ItemServo.servoResonant.getItem(), "dustRedstone", tier);
            gctcore$registerAttachment(ItemFilter.filterResonant.getItem(), Items.PAPER, tier);
            gctcore$registerAttachment(ItemRetriever.retrieverResonant.getItem(), Items.ENDER_EYE, tier);
        }
    }

    @Unique
    private static void gctcore$registerAttachment(Item item, Object component, ConductiveTier tier) {
        String ingot = "ingot" + tier.primary;
        RecipeHelper.addShapedRecipe(new ItemStack(item, 2, tier.level),
                "iGi", "IRI", 'i', "nugget" + tier.secondary, 'G', "blockGlass", 'I', ingot, 'R', component);
        for (int source = 0; source < tier.level; source++) {
            RecipeHelper.addShapelessRecipe(new ItemStack(item, 1, tier.level), new ItemStack(item, 1, source), ingot);
        }
    }
}

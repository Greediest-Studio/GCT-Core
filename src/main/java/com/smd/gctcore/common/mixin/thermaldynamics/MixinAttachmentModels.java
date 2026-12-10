package com.smd.gctcore.common.mixin.thermaldynamics;

import cofh.thermaldynamics.item.ItemFilter;
import cofh.thermaldynamics.item.ItemRetriever;
import cofh.thermaldynamics.item.ItemServo;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.model.ModelLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {ItemServo.class, ItemFilter.class, ItemRetriever.class}, remap = false)
abstract class MixinAttachmentModels {
    @Inject(method = "registerModels", at = @At("RETURN"), require = 1)
    private void gctcore$registerTierModels(CallbackInfo ci) {
        Item item = (Item) (Object) this;
        for (ConductiveTier tier : ConductiveTier.values()) {
            String model = "gctcore:thermaldynamics/" + item.getRegistryName().getPath() + "_" + tier.level;
            ModelLoader.setCustomModelResourceLocation(item, tier.level, new ModelResourceLocation(model, "inventory"));
        }
    }
}

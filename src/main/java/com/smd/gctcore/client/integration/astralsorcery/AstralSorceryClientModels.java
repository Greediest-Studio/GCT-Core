package com.smd.gctcore.client.integration.astralsorcery;

import com.smd.gctcore.common.integration.astralsorcery.AstralSorceryExpansion;
import com.smd.gctcore.common.integration.astralsorcery.EternalCollectorCrystalTile;
import hellfirepvp.astralsorcery.client.util.item.ItemRenderRegistry;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.ClientRegistry;

import java.util.Objects;

/** Client registrations for optional Astral Sorcery content. */
public final class AstralSorceryClientModels {

    private AstralSorceryClientModels() {}

    /** Call only after confirming that Astral Sorcery is loaded. */
    public static void registerModels() {
        if (AstralSorceryExpansion.ETERNAL_CRYSTAL == null) return;

        registerItemModel(AstralSorceryExpansion.ETERNAL_CRYSTAL);
        registerItemModel(AstralSorceryExpansion.TUNED_ETERNAL_CRYSTAL);

        EternalCollectorCrystalRenderer renderer = new EternalCollectorCrystalRenderer();
        ItemRenderRegistry.register(Item.getItemFromBlock(AstralSorceryExpansion.ETERNAL_COLLECTOR_CRYSTAL), renderer);
        ClientRegistry.bindTileEntitySpecialRenderer(EternalCollectorCrystalTile.class, renderer);
    }

    private static void registerItemModel(Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(Objects.requireNonNull(item.getRegistryName()), "inventory"));
    }
}

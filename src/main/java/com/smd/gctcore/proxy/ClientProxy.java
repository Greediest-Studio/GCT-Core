package com.smd.gctcore.proxy;

import WayofTime.bloodmagic.client.IMeshProvider;
import com.google.common.collect.Sets;
import com.smd.gctcore.Tags;
import com.smd.gctcore.client.render.tile.RenderNilfheimPortal;
import com.smd.gctcore.client.render.tile.RenderJotunheimPortal;
import com.smd.gctcore.client.render.tile.RenderGctManaSpreader;
import com.smd.gctcore.client.render.tile.RenderGctManaPylon;
import com.smd.gctcore.common.blocks.botania.BlockGctManaPool;
import com.smd.gctcore.common.botania.GctManaPoolTier;
import com.smd.gctcore.common.botania.GctManaWoodVariant;
import com.smd.gctcore.common.entity.EntityRenders;
import com.smd.gctcore.client.extendedcrafting.EncodedExtendedPatternBakedModel;
import com.smd.gctcore.common.integration.extendedcrafting.BlockExtendedCraftingAutomation;
import com.smd.gctcore.common.integration.extendedcrafting.ExtendedCraftingAutomation;
import com.smd.gctcore.common.integration.extendedcrafting.ExtendedCraftingTier;
import com.smd.gctcore.common.integration.extendedcrafting.ExtendedPatternData;
import com.smd.gctcore.common.events.MiningSpeedHandler;
import com.smd.gctcore.client.ClientFullGcHandler;
import com.smd.gctcore.client.JotunheimBlockModels;
import com.smd.gctcore.client.YmirBlockModels;
import com.smd.gctcore.client.YmirForceOverlay;
import com.smd.gctcore.common.items.ItemGiantTalisman;
import com.smd.gctcore.common.items.abyssalcraft.PotentialEnergyCanisterItem;
import com.smd.gctcore.common.tile.NilfheimPortalTileEntity;
import com.smd.gctcore.common.tile.JotunheimPortalTileEntity;
import com.smd.gctcore.common.tile.botania.TileGctManaPool;
import com.smd.gctcore.common.tile.botania.TileGctManaPylon;
import com.smd.gctcore.common.tile.botania.TileGctManaSpreader;
import com.smd.gctcore.misc.BlockRegistry;
import com.smd.gctcore.misc.ItemRegistry;
import com.smd.gctcore.client.integration.astralsorcery.AstralSorceryClientModels;
import com.smd.gctcore.client.integration.celestial.RenderAdvancedCelestial;
import com.smd.gctcore.common.integration.celestial.AdvancedCelestial;
import com.smd.gctcore.common.integration.celestial.TileAdvancedCelestial;
import com.smd.gctcore.client.integration.ThermalClientIntegrations;
import com.smd.gctcore.misc.Mods;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.obj.OBJLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import vazkii.botania.api.state.BotaniaStateProps;
import vazkii.botania.client.render.tile.RenderTilePool;

import java.util.Objects;
import java.util.Set;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        OBJLoader.INSTANCE.addDomain(Tags.MOD_ID);

        // 注册事件监听器
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new ThermalClientIntegrations());

        MinecraftForge.EVENT_BUS.register(new MiningSpeedHandler());
        MinecraftForge.EVENT_BUS.register(new YmirForceOverlay());
        ClientRegistry.registerKeyBinding(MiningSpeedHandler.KEY_MINING_SPEED_ADD);
        ClientRegistry.registerKeyBinding(MiningSpeedHandler.KEY_MINING_SPEED_MINUS);

        // 注册实体渲染器
        EntityRenders.registerEntityRenders();
        ClientRegistry.bindTileEntitySpecialRenderer(NilfheimPortalTileEntity.class, new RenderNilfheimPortal());
        ClientRegistry.bindTileEntitySpecialRenderer(JotunheimPortalTileEntity.class, new RenderJotunheimPortal());
        ClientRegistry.bindTileEntitySpecialRenderer(TileGctManaPylon.class, new RenderGctManaPylon());
        if (AdvancedCelestial.enabled()) {
            ClientRegistry.bindTileEntitySpecialRenderer(TileAdvancedCelestial.class, new RenderAdvancedCelestial());
        }
        if (com.smd.gctcore.misc.Mods.BOT.isLoading()) {
            ClientRegistry.bindTileEntitySpecialRenderer(TileGctManaPool.class, new RenderTilePool());
            ClientRegistry.bindTileEntitySpecialRenderer(TileGctManaSpreader.class, new RenderGctManaSpreader());
        }
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        ThermalClientIntegrations.init();
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
    }

    @Override
    public void triggerClientFullGc(EntityPlayer player, Item item) {
        ClientFullGcHandler.trigger(player, item);
    }

    @Mod.EventBusSubscriber(value = Side.CLIENT, modid = Tags.MOD_ID)
    public static class ModelRegistration {

        @SubscribeEvent
        public static void registerItemColors(ColorHandlerEvent.Item event) {
            for (PotentialEnergyCanisterItem canister : ItemRegistry.POTENTIAL_ENERGY_CANISTERS) {
                event.getItemColors().registerItemColorHandler(canister::getTint, canister);
            }
            // 精灵火花 #C0CCE0
            event.getItemColors().registerItemColorHandler(
                    (stack, tintIndex) -> tintIndex == 0 ? 0xC0CCE0 : -1,
                    ItemRegistry.ALF_SPARK
            );
            // 盖亚火花 #97808B
            event.getItemColors().registerItemColorHandler(
                    (stack, tintIndex) -> tintIndex == 0 ? 0x97808B : -1,
                    ItemRegistry.GAIA_SPARK
            );
            // GCT-Core spark colours are the average RGB of their mana-pool rock textures.
            event.getItemColors().registerItemColorHandler(
                    (stack, tintIndex) -> tintIndex == 0 ? GctManaPoolTier.JOETUNHEIM.getColor() : -1,
                    ItemRegistry.JOETUNHEIM_SPARK
            );
            event.getItemColors().registerItemColorHandler(
                    (stack, tintIndex) -> tintIndex == 0 ? GctManaPoolTier.NIDAVELLIR.getColor() : -1,
                    ItemRegistry.NIDAVELLIR_SPARK
            );
            event.getItemColors().registerItemColorHandler(
                    (stack, tintIndex) -> tintIndex == 0 ? GctManaPoolTier.VANAHEIM.getColor() : -1,
                    ItemRegistry.VANAHEIM_SPARK
            );
            if (ExtendedCraftingAutomation.enabled()) {
                for (ExtendedCraftingTier tier : ExtendedCraftingTier.values()) {
                    event.getItemColors().registerItemColorHandler((stack, tintIndex) -> {
                        if (!EncodedExtendedPatternBakedModel.isShiftDown()) return 0xFFFFFF;
                        net.minecraft.item.ItemStack output = ExtendedPatternData.readOutput(stack);
                        return output.isEmpty() ? 0xFFFFFF : event.getItemColors().colorMultiplier(output, tintIndex);
                    }, ExtendedCraftingAutomation.encodedPattern(tier));
                }
            }
        }

        @SubscribeEvent
        public static void registerModels(ModelRegistryEvent event) {
            for (PotentialEnergyCanisterItem canister : ItemRegistry.POTENTIAL_ENERGY_CANISTERS) {
                registerItemModel(canister, "potential_energy_canister");
            }
            registerItemModel(ItemRegistry.CHAOTIC_FLUX_CAPACITOR, "dragonevolution/chaotic_flux_capacitor");
            registerItemModel(ItemRegistry.ORDERED_FLUX_CAPACITOR, "dragonevolution/ordered_flux_capacitor");
            registerItemModel(ItemRegistry.FROSTBURN_FLUX_CAPACITOR, "dragonevolution/frostburn_flux_capacitor");
            registerItemModel(ItemRegistry.CRIMSON_ANCHOR);
            registerItemModel(ItemRegistry.ALF_SPARK, "botania/alf_spark");
            registerItemModel(ItemRegistry.GAIA_SPARK, "botania/gaia_spark");
            registerItemModel(ItemRegistry.JOETUNHEIM_SPARK, "botania/joetunheim_spark");
            registerItemModel(ItemRegistry.NIDAVELLIR_SPARK, "botania/nidavellir_spark");
            registerItemModel(ItemRegistry.VANAHEIM_SPARK, "botania/vanaheim_spark");
            registerItemModel(ItemRegistry.RAW_QUARTZ, "arcanearchives/raw_quartz");
            registerItemModel(ItemRegistry.SHAPED_QUARTZ, "arcanearchives/shaped_quartz");
            registerItemModel(ItemRegistry.APATHY_INGOT);
            registerItemModel(ItemRegistry.IMAGINATIVE_SNOWBALL);
            registerItemModel(ItemRegistry.CLOUD_SACRIFICIAL_EYE);
            registerItemModel(ItemRegistry.BIRD_OF_EDWIN);
            ModelLoader.registerItemVariants(ItemRegistry.BIRD_OF_EDWIN,
                    new ModelResourceLocation(new ResourceLocation(Tags.MOD_ID, "bird_of_edwin_cage"), "inventory"));
            registerItemModel(ItemRegistry.TIME_ADJUSTER);
            if (ItemRegistry.DAMAGE_TRACE != null) {
                registerItemModel(ItemRegistry.DAMAGE_TRACE);
            }
            registerItemModel(ItemRegistry.FULL_GC_TRIGGER);
            registerItemModel(ItemRegistry.DIAMOND_DUNGEON_KEY);
            registerItemModel(ItemRegistry.HIGHFIELD_GEM);
            registerItemModel(ItemRegistry.GIANT_SPIRIT_DUST);
            if (ItemRegistry.VOID_HOOK != null) {
                registerItemModel(ItemRegistry.VOID_HOOK);
            }
            for (int metadata = 0; metadata < ItemGiantTalisman.VARIANT_COUNT; metadata++) {
                ModelLoader.setCustomModelResourceLocation(ItemRegistry.GIANT_TALISMAN, metadata,
                        new ModelResourceLocation(new ResourceLocation(Tags.MOD_ID,
                                "giant_talisman_" + ItemGiantTalisman.variantNameForMetadata(metadata)), "inventory"));
            }
            if (ItemRegistry.MINING_LEVEL_UPGRADE != null) {
                registerItemModel(ItemRegistry.MINING_LEVEL_UPGRADE);
            }
            if (ItemRegistry.ENERGY_MK2_UPGRADE != null) {
                registerItemModel(ItemRegistry.ENERGY_MK2_UPGRADE);
            }
            if (ItemRegistry.MINER_RANGE_UPGRADE != null) {
                registerItemModel(ItemRegistry.MINER_RANGE_UPGRADE);
            }
            registerBlockModel(BlockRegistry.RADIANT_RESONATOR);
            if (AdvancedCelestial.enabled()) registerBlockModel(AdvancedCelestial.block());
            registerBlockModel(BlockRegistry.RAW_QUARTZ_CLUSTER);
            registerBlockModel(BlockRegistry.STORAGE_RAW_QUARTZ);
            registerBlockModel(BlockRegistry.STORAGE_SHAPED_QUARTZ);
            registerGctManaTierModels();
            registerGctManaWoodModels();
            registerNilfheimBlockModels();
            JotunheimBlockModels.registerModels();
            YmirBlockModels.registerModels();
            registerSoulGemMeshModel();
            registerExtendedCraftingModels();
            if (Mods.AS.isLoading()) {
                AstralSorceryClientModels.registerModels();
            }
        }

        @SubscribeEvent
        public static void bakeExtendedPatternModels(ModelBakeEvent event) {
            if (!ExtendedCraftingAutomation.enabled()) return;
            for (ExtendedCraftingTier tier : ExtendedCraftingTier.values()) {
                Item item = ExtendedCraftingAutomation.encodedPattern(tier);
                ModelResourceLocation location = new ModelResourceLocation(Objects.requireNonNull(item.getRegistryName()), "inventory");
                net.minecraft.client.renderer.block.model.IBakedModel model = event.getModelRegistry().getObject(location);
                if (model != null) event.getModelRegistry().putObject(location, new EncodedExtendedPatternBakedModel(model));
            }
        }

        private static void registerExtendedCraftingModels() {
            if (!ExtendedCraftingAutomation.enabled()) return;
            for (ExtendedCraftingTier tier : ExtendedCraftingTier.values()) {
                for (BlockExtendedCraftingAutomation.Kind kind : BlockExtendedCraftingAutomation.Kind.values())
                    registerBlockModel(ExtendedCraftingAutomation.block(kind, tier));
                registerItemModel(ExtendedCraftingAutomation.blankPattern(tier));
                registerItemModel(ExtendedCraftingAutomation.encodedPattern(tier));
            }
        }

        @SubscribeEvent
        public static void stitchTextures(TextureStitchEvent.Pre event) {
            RenderNilfheimPortal.registerTextures(event);
            RenderJotunheimPortal.registerTextures(event);
            event.getMap().registerSprite(new ResourceLocation(Tags.MOD_ID, "hooks/void/hook"));
        }

        private static void registerNilfheimBlockModels() {
            registerBlockModel(BlockRegistry.RIMESTEEL_STONE);
            registerBlockModel(BlockRegistry.BLACK_RIME_STONE);
            registerBlockModel(BlockRegistry.HIGHCLOUD_STONE);
            registerBlockModel(BlockRegistry.DARK_HIGHCLOUD_STONE);
            registerBlockModel(BlockRegistry.CLOUD_GIANT_PRIEST_SPAWNER);
            registerBlockModel(BlockRegistry.LOCKED_HIGHCLOUD_STONE);
            registerBlockModel(BlockRegistry.LIGHT_HIGHCLOUD_STONE);
            registerBlockModel(BlockRegistry.LOCKED_LIGHT_HIGHCLOUD_STONE);
            registerBlockModel(BlockRegistry.HIGHCLOUD_STONE_STAIRS);
            registerBlockModel(BlockRegistry.HIGHCLOUD_STONE_WALL);
            registerBlockModel(BlockRegistry.MIST_CRYSTAL_STONE);
            registerBlockModel(BlockRegistry.APATHY_ORE);
            registerBlockModel(BlockRegistry.GLASSROCK);
            registerBlockModel(BlockRegistry.ANCIENT_RUNESTONE);
            registerBlockModel(BlockRegistry.EROSION_MOSS);
            registerBlockModel(BlockRegistry.PERMAFROST);
            registerBlockModel(BlockRegistry.ANCIENT_SNOW);
            registerBlockModel(BlockRegistry.ASHEN_SOIL);
            registerBlockModel(BlockRegistry.BOILING_MUD);
            registerBlockModel(BlockRegistry.SOUL_ICE);
            registerBlockModel(BlockRegistry.MISTWOOD_LOG);
            registerBlockModel(BlockRegistry.DARKRUNED_LOG);
            registerBlockModel(BlockRegistry.SNOWPINE_LOG);
            registerBlockModel(BlockRegistry.MISTWOOD_PLANKS);
            registerBlockModel(BlockRegistry.SNOWPINE_PLANKS);
            registerBlockModel(BlockRegistry.MISTWOOD_SLAB);
            registerBlockModel(BlockRegistry.SNOWPINE_SLAB);
            registerBlockModel(BlockRegistry.MISTWOOD_STAIRS);
            registerBlockModel(BlockRegistry.SNOWPINE_STAIRS);
            registerBlockModel(BlockRegistry.MISTWOOD_FENCE);
            registerBlockModel(BlockRegistry.SNOWPINE_FENCE);
            registerBlockModel(BlockRegistry.MISTWOOD_FENCE_GATE);
            registerBlockModel(BlockRegistry.SNOWPINE_FENCE_GATE);
            registerBlockModel(BlockRegistry.POLISHED_RIMESTEEL);
            registerBlockModel(BlockRegistry.RIMESTEEL_BRICKS);
            registerBlockModel(BlockRegistry.CRACKED_RIMESTEEL_BRICKS);
            registerBlockModel(BlockRegistry.CHISELED_RIMESTEEL);
            registerBlockModel(BlockRegistry.RIMESTEEL_SLAB);
            registerBlockModel(BlockRegistry.RIMESTEEL_STAIRS);
            registerBlockModel(BlockRegistry.RIMESTEEL_WALL);
            registerBlockModel(BlockRegistry.POLISHED_BLACK_RIME);
            registerBlockModel(BlockRegistry.BLACK_RIME_BRICKS);
            registerBlockModel(BlockRegistry.CRACKED_BLACK_RIME_BRICKS);
            registerBlockModel(BlockRegistry.CHISELED_BLACK_RIME);
            registerBlockModel(BlockRegistry.BLACK_RIME_SLAB);
            registerBlockModel(BlockRegistry.BLACK_RIME_STAIRS);
            registerBlockModel(BlockRegistry.BLACK_RIME_WALL);
            registerBlockModel(BlockRegistry.MISTWOOD_LEAVES);
            registerBlockModel(BlockRegistry.SNOWPINE_LEAVES);
            ModelLoader.setCustomStateMapper(BlockRegistry.MISTWOOD_LEAVES, new StateMap.Builder().ignore(BlockLeaves.CHECK_DECAY, BlockLeaves.DECAYABLE).build());
            ModelLoader.setCustomStateMapper(BlockRegistry.SNOWPINE_LEAVES, new StateMap.Builder().ignore(BlockLeaves.CHECK_DECAY, BlockLeaves.DECAYABLE).build());
            registerBlockModel(BlockRegistry.MIST_FERN);
            registerBlockModel(BlockRegistry.FROSTBOUND_VINE);
            registerBlockModel(BlockRegistry.WEEPING_ICE_FLOWER);
            registerBlockModel(BlockRegistry.MIST_LOTUS);
            registerBlockModel(BlockRegistry.SOULFIRE_GRASS);
            registerBlockModel(BlockRegistry.ASHEN_SHRUB);
            registerBlockModel(BlockRegistry.GLOWING_CREEPER);
            registerBlockModel(BlockRegistry.SHADOWBERRY_BUSH);
            registerBlockModel(BlockRegistry.ASHEN_MUSHROOM);
            registerBlockModel(BlockRegistry.NILFHEIM_PORTAL_CORE);
            registerBlockModel(BlockRegistry.JOTUNHEIM_PORTAL_CORE);
            registerBlockModel(BlockRegistry.THERMAL_EVAPORATION_BLOCK);
        }

        private static void registerGctManaTierModels() {
            ModelLoader.setCustomStateMapper(BlockRegistry.GCT_MANA_POOL,
                    new StateMap.Builder()
                            .ignore(BotaniaStateProps.COLOR, BotaniaStateProps.POOL_VARIANT)
                            .build());

            Item rock = Item.getItemFromBlock(BlockRegistry.GCT_MANA_ROCK);
            Item pool = Item.getItemFromBlock(BlockRegistry.GCT_MANA_POOL);
            Item pylon = Item.getItemFromBlock(BlockRegistry.GCT_MANA_PYLON);
            Item spreader = Item.getItemFromBlock(BlockRegistry.GCT_MANA_SPREADER);
            for (GctManaPoolTier tier : GctManaPoolTier.values()) {
                ModelLoader.setCustomModelResourceLocation(pylon, tier.ordinal(),
                        new ModelResourceLocation(new ResourceLocation(Tags.MOD_ID,
                                "itemblock/pylon_" + tier.getName()), "inventory"));
                ModelLoader.setCustomModelResourceLocation(rock, tier.ordinal(),
                        new ModelResourceLocation(
                                new ResourceLocation(Tags.MOD_ID, tier.getName() + "_rock"),
                                "inventory"));
                ModelLoader.setCustomModelResourceLocation(pool, tier.ordinal(),
                        new ModelResourceLocation(
                                new ResourceLocation(Tags.MOD_ID, tier.getName() + "_mana_pool"),
                                "inventory"));
                ModelLoader.setCustomModelResourceLocation(spreader, tier.ordinal(),
                        new ModelResourceLocation(
                                new ResourceLocation(Tags.MOD_ID, tier.getName() + "_mana_spreader"),
                                "inventory"));
            }
        }

        private static void registerGctManaWoodModels() {
            Item wood = Item.getItemFromBlock(BlockRegistry.GCT_MANA_WOOD);
            for (GctManaWoodVariant variant : GctManaWoodVariant.values()) {
                String modelName = variant.getTier().getName() + "_wood"
                        + (variant.isGlowing() ? "_glowing" : "");
                ModelLoader.setCustomModelResourceLocation(wood, variant.ordinal(),
                        new ModelResourceLocation(
                                new ResourceLocation(Tags.MOD_ID, modelName),
                                "inventory"));
            }
        }

        private static void registerBlockModel(Block block) {
            ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(block), 0, new ModelResourceLocation(Objects.requireNonNull(block.getRegistryName()), "inventory"));
        }

        private static void registerItemModel(Item item) {
            ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(Objects.requireNonNull(item.getRegistryName()), "inventory"));
        }

        private static void registerItemModel(Item item, String modelPath) {
            ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(new ResourceLocation(Tags.MOD_ID, modelPath), "inventory"));
        }
        
        private static void registerSoulGemMeshModel() {
            Item soulGem = ItemRegistry.ITEM_SOUL_GEM;
            if (!(soulGem instanceof IMeshProvider)) {
                return;
            }
            
            IMeshProvider mesh = (IMeshProvider) soulGem;
            ResourceLocation loc = mesh.getCustomLocation();
            if (loc == null) {
                loc = soulGem.getRegistryName();
            }
            Set<String> variants = Sets.newHashSet();
            mesh.gatherVariants(variants::add);
            for (String variant : variants) {
                ModelLoader.registerItemVariants(soulGem, new ModelResourceLocation(loc, variant));
            }
            ModelLoader.setCustomMeshDefinition(soulGem, mesh.getMeshDefinition());
        }

    }
}

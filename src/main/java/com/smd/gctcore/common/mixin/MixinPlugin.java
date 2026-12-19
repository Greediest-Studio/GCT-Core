package com.smd.gctcore.common.mixin;

import com.smd.gctcore.common.config.GCTMixinConfig;
import org.objectweb.asm.tree.ClassNode;
import net.minecraftforge.fml.common.Loader;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;

public class MixinPlugin implements IMixinConfigPlugin {

    private static final Map<String, BooleanSupplier> MIXIN_GROUPS = new HashMap<>();

    private String mixinPackage;

    static {
        addMixinGroup(
                () -> GCTMixinConfig.enableJAOPCAResourceCache
                        || GCTMixinConfig.enableDirectoryResourcePackOptimization,
                "resources.MixinSimpleReloadableResourceManager"
        );
        addMixinGroup(
                () -> GCTMixinConfig.enableDamageParticleMixin,
                "damageparticle.MixinEntityPlayer",
                "damageparticle.MixinEntity"
        );
        addMixinGroup(
                () -> GCTMixinConfig.enableDamageTrace,
                "damagetrace.MixinServerPlayerDamage",
                "damagetrace.MixinPlayerDamage",
                "damagetrace.MixinLivingDamage",
                "damagetrace.MixinArmorDamage",
                "damagetrace.MixinDamageEventBus",
                "damagetrace.MixinPlayerDamageSource",
                "damagetrace.MixinMeleeSource",
                "damagetrace.MixinArrowDamageSource"
        );
        addMixinGroup(
                () -> GCTMixinConfig.enableWitherLootMixin,
                "entity.MixinEntityWither"
        );
        addMixinGroup(
                () -> GCTMixinConfig.enableChunkQueueResizingMixin,
                "renderer.MixinRenderGlobal"
        );
        addMixinGroup(
                () -> GCTMixinConfig.enableChunkRenderBuilderCap,
                "renderer.MixinChunkRenderDispatcher"
        );
        addMixinGroup(
                () -> GCTMixinConfig.enableLazyStatNames,
                "stats.MixinStatBase",
                "stats.MixinStatCrafting",
                "stats.MixinStatList"
        );
        addMixinGroup(
                () -> GCTMixinConfig.enablePreInitResourceReloadCoalescing,
                "resources.MixinMinecraftResourceReload",
                "resources.MixinFMLClientHandlerResourceReload"
        );
        addMixinGroup(
                () -> GCTMixinConfig.enableKirinoECSScanOptimization && isKirinoScanPresent(),
                "kirino.MixinClassScanUtils"
        );
        addMixinGroup(
                () -> GCTMixinConfig.enableWorldEntitySpawnerLoadedChunkCheck,
                "world.MixinWorldEntitySpawner"
        );
        addMixinGroup(
                () -> GCTMixinConfig.enableClientCommandAutoCompleteFix,
                "MixinClientCommandHandler"
        );
        addMixinGroup(
                () -> GCTMixinConfig.enableHEIBackgroundWorldListUnlock,
                "MixinMinecraftHeiWait",
                "MixinGuiConnectingHeiWait"
        );
        addMixinGroup(
                () -> GCTMixinConfig.enableWorldLoadFullGcOptimization,
                "MixinMinecraftWorldLoadGc"
        );
        addMixinGroup(
                () -> GCTMixinConfig.enableBetweenlandsRecipeConflictOptimization
                        || GCTMixinConfig.enableTinkerOredictMeltingOptimization,
                "AccessorOreIngredient"
        );
        addMixinGroup(
                () -> GCTMixinConfig.enableThaumcraftCraftingAspectIndex,
                "MixinForgeRegistry",
                "MixinRegistrySimple",
                "MixinRegistryNamespaced"
        );
    }

    private static boolean isKirinoScanPresent() {
        ClassLoader loader = MixinPlugin.class.getClassLoader();
        return loader != null && loader.getResource("com/cleanroommc/kirino/ecs/component/scan/helper/ClassScanUtils.class") != null;
    }

    @Override
    public void onLoad(String mixinPackage) {
        this.mixinPackage = mixinPackage;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.endsWith("MixinBlockPatternEvent") && !Loader.isModLoaded("babymobs")) {
            return false;
        }
        return isMixinEnabled(mixinClassName);
    }

    private boolean isMixinEnabled(String mixinClassName) {
        String relativeMixinName = getRelativeMixinName(mixinClassName);
        BooleanSupplier condition = MIXIN_GROUPS.get(relativeMixinName);
        return condition == null || condition.getAsBoolean();
    }

    private String getRelativeMixinName(String mixinClassName) {
        if (mixinPackage != null && mixinClassName.startsWith(mixinPackage + ".")) {
            return mixinClassName.substring(mixinPackage.length() + 1);
        }
        return mixinClassName;
    }

    private static void addMixinGroup(BooleanSupplier condition, String... mixins) {
        for (String mixin : mixins) {
            MIXIN_GROUPS.put(mixin, condition);
        }
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}

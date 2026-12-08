package com.smd.gctcore.common.mixin.farmersfuturedelight;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fixes Farmer's Future Delight's {@code FFDRawOreOreDictionaryCompat} unconditionally mutating
 * the Forge {@code OreDictionary} during {@code RegistryEvent.Register<Item>} / init / loadComplete:
 * <ul>
 *     <li>Skips {@code register()} entirely when FFD's {@code rawOreMode} is {@code DISABLED},
 *     preventing unsolicited oredict entries and bidirectional alias merges
 *     ({@code Aluminum <-> Aluminium}, {@code Chrome <-> Chromium}, {@code Mythril <-> Mithril},
 *     {@code Thorium232 <-> Thorium}) that cause JAOPCA to generate duplicate materials.</li>
 *     <li>Blocks registering {@code thaumcraft:quicksilver} as {@code ingotCinnabar} even when
 *     raw ores are enabled, preventing JAOPCA from reclassifying {@code Cinnabar} as an
 *     {@code INGOT} material.</li>
 * </ul>
 */
@Pseudo
@Mixin(targets = "xy177.farmersfuturedelight.common.registry.FFDRawOreOreDictionaryCompat", remap = false)
public abstract class MixinFFDRawOreOreDictionaryCompat {

    @Unique
    private static final String GCTCORE$FFD_CONFIG_CLASS = "xy177.farmersfuturedelight.common.FFDConfig";

    @Inject(method = "register()V", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private static void gctcore$skipWhenRawOreDisabled(CallbackInfo ci) {
        if (gctcore$isRawOreDisabled()) {
            ci.cancel();
        }
    }

    @Inject(
            method = "register(Ljava/lang/String;Ljava/lang/String;I)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private static void gctcore$skipInvalidIngotCinnabar(String oreName, String registryName, int metadata, CallbackInfo ci) {
        if ("ingotCinnabar".equals(oreName) && "thaumcraft:quicksilver".equals(registryName)) {
            ci.cancel();
        }
    }

    @Unique
    private static boolean gctcore$isRawOreDisabled() {
        try {
            Class<?> configClass = Class.forName(GCTCORE$FFD_CONFIG_CLASS);
            Object rawOreMode = configClass.getField("rawOreMode").get(null);
            return rawOreMode instanceof Enum && "DISABLED".equals(((Enum<?>) rawOreMode).name());
        } catch (Throwable ignored) {
            return false;
        }
    }
}

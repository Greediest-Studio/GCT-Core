package com.smd.gctcore.common.mixin.extrautils2;

import net.minecraftforge.oredict.OreDictionary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;

/**
 * Replaces ExtraUtils2's O(N^2) {@code MachineInit.onOreRegister} scan (which copied all ore names
 * into a new {@link HashSet} and compiled two {@link java.util.regex.Pattern}s per dust on every
 * {@code ingot*}/{@code ore*}/{@code dust*} OreRegisterEvent) with a single initial sweep followed
 * by O(1) prefix lookups.
 */
@Pseudo
@Mixin(targets = "com.rwtema.extrautils2.machine.MachineInit", remap = false)
public abstract class MixinMachineInit {

    @Shadow
    static HashSet<String> registeredDusts;

    @Shadow
    static void addCrusherOreRecipe(Object input, Object output, int amount) {
        throw new AssertionError();
    }

    @Unique
    private static boolean gctcore$initialOreScanDone = false;

    @Inject(method = "onOreRegister", at = @At("HEAD"), cancellable = true)
    private static void gctcore$fastOnOreRegister(OreDictionary.OreRegisterEvent event, CallbackInfo ci) {
        ci.cancel();

        if (!gctcore$initialOreScanDone) {
            gctcore$initialOreScanDone = true;
            for (String ore : OreDictionary.getOreNames()) {
                if (ore.startsWith("dust")) {
                    gctcore$tryRegisterCrusherTriplet(ore.substring(4));
                }
            }
        }

        String name = event.getName();
        if (name == null) {
            return;
        }
        if (name.startsWith("ingot")) {
            gctcore$tryRegisterCrusherTriplet(name.substring(5));
        } else if (name.startsWith("ore")) {
            gctcore$tryRegisterCrusherTriplet(name.substring(3));
        } else if (name.startsWith("dust")) {
            gctcore$tryRegisterCrusherTriplet(name.substring(4));
        }
    }

    @Unique
    private static void gctcore$tryRegisterCrusherTriplet(String suffix) {
        String dustName = "dust" + suffix;
        if (registeredDusts.contains(dustName)) {
            return;
        }
        String oreName = "ore" + suffix;
        String ingotName = "ingot" + suffix;
        if (OreDictionary.doesOreNameExist(dustName)
                && OreDictionary.doesOreNameExist(oreName)
                && OreDictionary.doesOreNameExist(ingotName)) {
            addCrusherOreRecipe(oreName, dustName, 2);
            addCrusherOreRecipe(ingotName, dustName, 1);
            registeredDusts.add(dustName);
        }
    }
}

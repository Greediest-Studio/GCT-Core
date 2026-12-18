package com.smd.gctcore.common.mixin.isorropia;

import fr.wind_blade.isorropia.common.config.OrePigEntry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.NonNullList;
import net.minecraftforge.oredict.OreDictionary;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * {@code Config.initOreDictionary()} originally called {@code OreDictionary.getOreNames()} inside
 * the outer loop for every {@code nugget*} and {@code dust*} entry and linearly scanned all ore names
 * (O(N^2), ~370ms). Indexing {@code ore*} names into a {@link HashSet} reduces this to O(N) (&lt;2ms)
 * while preserving exact iteration order and outputs.
 */
@Pseudo
@Mixin(targets = "fr.wind_blade.isorropia.common.config.Config", remap = false)
public abstract class MixinIsorropiaConfig {

    @Shadow
    @Final
    public static List<OrePigEntry> ORE_PIG_ENTRIES;

    @Shadow
    public static Ingredient oreWithDust;

    @Shadow
    public static Ingredient oreWithNugget;

    @Shadow
    public static Ingredient orePig;

    @Shadow
    public static Map<String, ItemStack> orePigOreDictionary;

    @Inject(method = "initOreDictionary()V", at = @At("HEAD"), cancellable = true, require = 0)
    private static void gctcore$fastInitOreDictionary(CallbackInfo ci) {
        List<ItemStack> nuggetOres = new ArrayList<>();
        List<ItemStack> dustOres = new ArrayList<>();
        List<String> matchedOreNames = new ArrayList<>();
        Map<String, ItemStack> dropMap = new HashMap<>();

        String[] allOreNames = OreDictionary.getOreNames();
        Set<String> orePrefixSet = new HashSet<>(Math.max(16, allOreNames.length / 4));
        for (int i = 0; i < allOreNames.length; i++) {
            String name = allOreNames[i];
            if (name != null && name.startsWith("ore")) {
                orePrefixSet.add(name);
            }
        }

        for (int i = 0; i < allOreNames.length; i++) {
            String name = allOreNames[i];
            if (name == null) {
                continue;
            }
            if (name.startsWith("nugget")) {
                String oreKey = "ore" + name.substring(6);
                if (orePrefixSet.contains(oreKey)) {
                    NonNullList<ItemStack> nuggets = OreDictionary.getOres(name);
                    NonNullList<ItemStack> ores = OreDictionary.getOres(oreKey);
                    if (!nuggets.isEmpty() && !ores.isEmpty()) {
                        nuggetOres.add(ores.get(0));
                        matchedOreNames.add(oreKey);
                        dropMap.put(oreKey, nuggets.get(0));
                    }
                }
            } else if (name.startsWith("dust")) {
                String oreKey = "ore" + name.substring(4);
                if (orePrefixSet.contains(oreKey)) {
                    NonNullList<ItemStack> dusts = OreDictionary.getOres(name);
                    NonNullList<ItemStack> ores = OreDictionary.getOres(oreKey);
                    if (!dusts.isEmpty() && !ores.isEmpty()) {
                        dustOres.add(ores.get(0));
                        matchedOreNames.add(oreKey);
                        dropMap.put(oreKey, dusts.get(0));
                    }
                }
            }
        }

        oreWithNugget = Ingredient.fromStacks(nuggetOres.toArray(new ItemStack[0]));
        oreWithDust = Ingredient.fromStacks(dustOres.toArray(new ItemStack[0]));
        nuggetOres.addAll(dustOres);
        orePig = Ingredient.fromStacks(nuggetOres.toArray(new ItemStack[0]));
        orePigOreDictionary = dropMap;
        for (int i = 0, len = matchedOreNames.size(); i < len; i++) {
            ORE_PIG_ENTRIES.add(new OrePigEntry(matchedOreNames.get(i), 1.0F, 1.0F));
        }

        ci.cancel();
    }
}

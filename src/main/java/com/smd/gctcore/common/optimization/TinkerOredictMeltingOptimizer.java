package com.smd.gctcore.common.optimization;

import com.smd.gctcore.common.mixin.tconstruct.AccessorRecipeMatchOredict;
import com.smd.gctcore.common.mixin.vanilla.AccessorOreIngredient;
import com.smd.gctcore.common.mixin.vanilla.IngredientInvoker;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.OreIngredient;
import slimeknights.mantle.util.RecipeMatch;
import slimeknights.tconstruct.library.smeltery.MeltingRecipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** 两个索引仅在怀古版扫描合成配方期间使用，随本次方法调用结束释放。 */
public final class TinkerOredictMeltingOptimizer {
    private TinkerOredictMeltingOptimizer() {}

    public static final class OreIndex {
        private final ObjectSet<ItemStack> ores;
        private final List<ItemStack> ordered = new ArrayList<>();
        private final Map<Item, Map<Integer, Integer>> first = new IdentityHashMap<>();
        private final Map<Ingredient, ObjectSet<ItemStack>> matches = new IdentityHashMap<>();

        public OreIndex(ObjectSet<ItemStack> ores) {
            this.ores = ores;
            // 保留怀古版 keySet 的遍历顺序和键对象，原方法仍用该键查询流体和数量。
            for (ItemStack ore : ores) {
                if (ore.getMetadata() == OreDictionary.WILDCARD_VALUE) {
                    // 展开后仍有通配矿辞时，交给原方法再次展开匹配。
                    first.clear();
                    return;
                }
                int position = ordered.size();
                ordered.add(ore);
                if (ore.isEmpty()) continue;
                Map<Integer, Integer> byMeta = first.computeIfAbsent(ore.getItem(), item -> new HashMap<>());
                byMeta.putIfAbsent(ore.getMetadata(), position);
                byMeta.putIfAbsent(OreDictionary.WILDCARD_VALUE, position);
            }
        }

        public ObjectSet<ItemStack> candidates(Ingredient ingredient) {
            if (first.isEmpty()) return ores;
            return matches.computeIfAbsent(ingredient, this::findFirst);
        }

        private ObjectSet<ItemStack> findFirst(Ingredient ingredient) {
            // 读取未展开的输入，保留通配元数据。
            List<ItemStack> targets;
            if (ingredient.getClass() == Ingredient.class) {
                targets = Arrays.asList(((IngredientInvoker) ingredient).gctcore$getRawMatchingStacks());
            } else if (ingredient.getClass() == OreIngredient.class) {
                targets = ((AccessorOreIngredient) ingredient).gctcore$getRawOres();
            } else {
                // 此处矿辞已展开。按原顺序缓存首个匹配或空集，避免每个变体重复扫描。
                for (ItemStack ore : ordered) {
                    if (ingredient.apply(ore)) return ObjectSets.singleton(ore);
                }
                return ObjectSets.emptySet();
            }

            int best = ordered.size();
            for (ItemStack target : targets) {
                if (target.isEmpty()) continue;
                Map<Integer, Integer> byMeta = first.get(target.getItem());
                if (byMeta != null) {
                    best = Math.min(best, byMeta.getOrDefault(target.getMetadata(), best));
                }
            }
            return best == ordered.size() ? ObjectSets.emptySet() : ObjectSets.singleton(ordered.get(best));
        }
    }

    public static final class MeltingIndex {
        private final List<MeltingRecipe> registry;
        private final Map<Item, IntArrayList> byItem = new IdentityHashMap<>();
        private final IntArrayList fallback = new IntArrayList();
        private int indexed;

        public MeltingIndex(List<MeltingRecipe> registry) {
            this.registry = registry;
        }

        public MeltingRecipe find(ItemStack output) {
            // 注册事件可以取消配方，只索引实际追加到注册表的项。
            while (indexed < registry.size()) {
                add(registry.get(indexed), indexed);
                indexed++;
            }

            // 按注册顺序合并物品候选和自定义配方，仍由配方自身判断是否匹配。
            IntArrayList candidates = byItem.get(output.getItem());
            int count = candidates == null ? 0 : candidates.size();
            int i = 0, j = 0;
            while (i < count || j < fallback.size()) {
                boolean useItem = j == fallback.size() || i < count && candidates.getInt(i) < fallback.getInt(j);
                MeltingRecipe recipe = registry.get(useItem ? candidates.getInt(i++) : fallback.getInt(j++));
                if (recipe.matches(output)) return recipe;
            }
            return null;
        }

        private void add(MeltingRecipe recipe, int position) {
            RecipeMatch match = recipe.input;
            if (recipe.getClass() != MeltingRecipe.class || match == null) {
                fallback.add(position);
                return;
            }

            if (match instanceof SingleItemNbtRecipeMatch) {
                ItemStack single = ((SingleItemNbtRecipeMatch) match).getTemplate();
                if (single.isEmpty()) fallback.add(position);
                else addToBucket(single, position);
            } else if (match.getClass() == RecipeMatch.ItemCombination.class) {
                // getMelting 只传入一个物品栈，每个非空需求都需要独立的输入。
                ItemStack single = null;
                for (ItemStack stack : match.getInputs()) {
                    if (stack.isEmpty()) continue;
                    if (single != null) return;
                    single = stack;
                }
                if (single == null) fallback.add(position);
                else addToBucket(single, position);
            } else if (match.getClass() == RecipeMatch.Item.class) {
                addToBucket(match.getInputs().get(0), position);
            } else if (match.getClass() == RecipeMatch.Oredict.class) {
                for (ItemStack stack : ((AccessorRecipeMatchOredict) match).gctcore$getOredictEntry()) {
                    addToBucket(stack, position);
                }
            } else {
                fallback.add(position);
            }
        }

        private void addToBucket(ItemStack stack, int position) {
            if (stack.isEmpty()) return;
            IntArrayList bucket = byItem.computeIfAbsent(stack.getItem(), item -> new IntArrayList());
            if (bucket.isEmpty() || bucket.getInt(bucket.size() - 1) != position) {
                bucket.add(position);
            }
        }
    }
}

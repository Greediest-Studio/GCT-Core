package com.smd.gctcore.common.optimization;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraftforge.common.util.Constants;
import slimeknights.mantle.util.RecipeMatch;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.materials.Material;
import slimeknights.tconstruct.library.tools.IToolPart;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Consolidated {@link RecipeMatch} for cast-creation recipes (pouring gold/brass/alubrass/clay over
 * any integrated castable material's tool part or shard).
 *
 * <p>Replaces {@code N_materials} per-material {@link slimeknights.tconstruct.library.smeltery.CastingRecipe}
 * registrations with a single rule per {@code (partItem, castFluid)} while preserving exact
 * gameplay matching semantics and exposing a single representative part stack to JEI/HEI.
 */
public final class ToolPartCastRecipeMatch extends RecipeMatch {

    private static final String TAG_MATERIAL = "Material";

    private final net.minecraft.item.Item partItem;
    private final IToolPart toolPart;
    private final boolean shardMode;
    private final Set<String> allowedMaterialIds;

    private volatile ItemStack representativeStack;
    private volatile int representativePriority;
    private volatile List<ItemStack> representativeInputs;

    public ToolPartCastRecipeMatch(
            net.minecraft.item.Item partItem,
            IToolPart toolPart,
            boolean shardMode,
            Set<String> allowedMaterialIds,
            ItemStack initialRepresentative,
            String initialMaterialId) {
        super(1, 0);
        this.partItem = partItem;
        this.toolPart = toolPart;
        this.shardMode = shardMode;
        this.allowedMaterialIds = allowedMaterialIds;
        this.representativeStack = initialRepresentative;
        this.representativePriority = materialPriority(initialMaterialId);
        this.representativeInputs = Collections.singletonList(initialRepresentative);
    }

    /**
     * Promotes a more recognizable representative material (stone > wood > iron > first valid) for JEI display.
     */
    public void considerRepresentative(ItemStack candidate, String materialId) {
        int priority = materialPriority(materialId);
        if (priority > this.representativePriority) {
            this.representativePriority = priority;
            this.representativeStack = candidate;
            this.representativeInputs = Collections.singletonList(candidate);
        }
    }

    public net.minecraft.item.Item getPartItem() {
        return this.partItem;
    }

    public boolean isShardMode() {
        return this.shardMode;
    }

    public ItemStack getRepresentativeStack() {
        return this.representativeStack;
    }

    @Override
    public Optional<Match> matches(NonNullList<ItemStack> stacks) {
        if (stacks == null || stacks.isEmpty()) {
            return Optional.empty();
        }
        for (int i = 0, size = stacks.size(); i < size; i++) {
            ItemStack stack = stacks.get(i);
            if (matchesSingle(stack)) {
                ItemStack copy = stack.copy();
                copy.setCount(1);
                return Optional.of(new Match(Collections.singletonList(copy), this.amountMatched));
            }
        }
        return Optional.empty();
    }

    public boolean matchesSingle(ItemStack stack) {
        if (stack == null || stack.isEmpty() || stack.getItem() != this.partItem || stack.getMetadata() != 0) {
            return false;
        }
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null || tag.getSize() != 1 || !tag.hasKey(TAG_MATERIAL, Constants.NBT.TAG_STRING)) {
            return false;
        }
        String materialId = tag.getString(TAG_MATERIAL);
        if (!this.allowedMaterialIds.contains(materialId)) {
            return false;
        }
        if (this.shardMode) {
            // allowedMaterialIds contains exactly the materials consolidated into shard mode at registration.
            return true;
        }
        Material material = TinkerRegistry.getMaterial(materialId);
        if (material == null || material == Material.UNKNOWN) {
            return false;
        }
        return this.toolPart != null && this.toolPart.canBeCasted() && this.toolPart.canUseMaterial(material);
    }

    @Override
    public List<ItemStack> getInputs() {
        return this.representativeInputs;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ToolPartCastRecipeMatch)) {
            return false;
        }
        ToolPartCastRecipeMatch other = (ToolPartCastRecipeMatch) obj;
        return this.partItem == other.partItem
                && this.shardMode == other.shardMode
                && this.amountMatched == other.amountMatched;
    }

    @Override
    public int hashCode() {
        int result = System.identityHashCode(this.partItem);
        result = 31 * result + (this.shardMode ? 1 : 0);
        result = 31 * result + this.amountMatched;
        return result;
    }

    private static int materialPriority(String materialId) {
        if ("stone".equals(materialId)) {
            return 3;
        }
        if ("wood".equals(materialId)) {
            return 2;
        }
        if ("iron".equals(materialId)) {
            return 1;
        }
        return 0;
    }
}

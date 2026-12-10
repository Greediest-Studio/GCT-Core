package com.smd.gctcore.common.mixin.itemstages;

import net.darkhax.bookshelf.util.StackUtils;
import net.darkhax.itemstages.StageCompare;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Short-circuits {@link StageCompare#isValid(ItemStack, Object)} by checking
 * {@link StackUtils#areStacksSimilar(ItemStack, ItemStack)} BEFORE inspecting NBT,
 * and avoids allocating {@code NBTTagCompound} or {@code LoliTagMap.keySet()} on empty tags.
 * Runs at priority 1100 so UniversalTweaks' {@code UTStageCompareMixin} (if enabled) keeps precedence.
 */
@Pseudo
@Mixin(value = StageCompare.class, priority = 1100, remap = false)
public abstract class MixinStageCompare {

    @Unique
    private static final NBTTagCompound GCTCORE$EMPTY_TAG = new NBTTagCompound();

    @Inject(method = "isValid", at = @At("HEAD"), cancellable = true, remap = false)
    private void gctcore$fastIsValid(ItemStack entryStack, Object other, CallbackInfoReturnable<Boolean> cir) {
        if (!(other instanceof ItemStack)) {
            cir.setReturnValue(Boolean.FALSE);
            return;
        }
        ItemStack query = (ItemStack) other;
        if (!StackUtils.areStacksSimilar(query, entryStack)) {
            cir.setReturnValue(Boolean.FALSE);
            return;
        }
        NBTTagCompound queryTag = query.getTagCompound();
        boolean queryEmpty = queryTag == null || queryTag.isEmpty();
        NBTTagCompound entryTag = entryStack.getTagCompound();
        boolean entryEmpty = entryTag == null || entryTag.isEmpty();
        if (queryEmpty) {
            cir.setReturnValue(entryEmpty);
            return;
        }
        NBTTagCompound cleanEntry = entryEmpty ? GCTCORE$EMPTY_TAG : entryTag;
        cir.setReturnValue(StageCompare.arePartiallySimilar(cleanEntry, queryTag));
    }
}

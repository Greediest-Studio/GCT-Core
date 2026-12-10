package com.smd.gctcore.common.mixin.evilcraft;

import com.google.common.collect.Multimap;
import com.smd.gctcore.common.optimization.BroomPartEntry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Indexes EvilCraft's {@code BroomPartRegistry.partItems} by {@link Item} for O(1) lookup in
 * {@code getPartFromItem(ItemStack)}, eliminating full {@code Multimap.entries()} iteration on
 * every item tooltip (especially during HEI tooltip search index generation).
 */
@Pseudo
@Mixin(targets = "org.cyclops.evilcraft.core.broom.BroomPartRegistry", remap = false)
public abstract class MixinBroomPartRegistry {

    @Shadow
    @Final
    private Multimap<Object, ItemStack> partItems;

    @Unique
    private volatile IdentityHashMap<Item, List<BroomPartEntry>> gctcore$partItemsByItem;

    @Unique
    private volatile int gctcore$indexedSize = -1;

    @Inject(method = "registerPartItem", at = @At("RETURN"))
    private void gctcore$onRegisterPartItem(CallbackInfo ci) {
        this.gctcore$indexedSize = -1;
        this.gctcore$partItemsByItem = null;
    }

    @Inject(method = "beforeItemsRegistered", at = @At("RETURN"))
    private void gctcore$onClearRegistry(CallbackInfo ci) {
        this.gctcore$indexedSize = -1;
        this.gctcore$partItemsByItem = null;
    }

    @Inject(method = "getPartFromItem(Lnet/minecraft/item/ItemStack;)Lorg/cyclops/evilcraft/api/broom/IBroomPart;",
            at = @At("HEAD"), cancellable = true)
    private void gctcore$fastGetPartFromItem(ItemStack item, CallbackInfoReturnable<Object> cir) {
        if (item == null || item.isEmpty()) {
            cir.setReturnValue(null);
            return;
        }
        IdentityHashMap<Item, List<BroomPartEntry>> index = this.gctcore$partItemsByItem;
        int currentSize = this.partItems.size();
        if (index == null || this.gctcore$indexedSize != currentSize) {
            index = gctcore$buildIndex(this.partItems);
            this.gctcore$partItemsByItem = index;
            this.gctcore$indexedSize = currentSize;
        }
        List<BroomPartEntry> candidates = index.get(item.getItem());
        if (candidates == null) {
            cir.setReturnValue(null);
            return;
        }
        for (int i = 0, len = candidates.size(); i < len; i++) {
            BroomPartEntry entry = candidates.get(i);
            if (ItemStack.areItemsEqual(item, entry.stack) && ItemStack.areItemStackTagsEqual(item, entry.stack)) {
                cir.setReturnValue(entry.part);
                return;
            }
        }
        cir.setReturnValue(null);
    }

    @Unique
    private static IdentityHashMap<Item, List<BroomPartEntry>> gctcore$buildIndex(Multimap<Object, ItemStack> map) {
        IdentityHashMap<Item, List<BroomPartEntry>> byItem = new IdentityHashMap<>(Math.max(16, map.size() * 2));
        for (Map.Entry<Object, ItemStack> entry : map.entries()) {
            ItemStack stack = entry.getValue();
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            Item item = stack.getItem();
            List<BroomPartEntry> bucket = byItem.get(item);
            if (bucket == null) {
                bucket = new ArrayList<>(2);
                byItem.put(item, bucket);
            }
            bucket.add(new BroomPartEntry(entry.getKey(), stack));
        }
        return byItem;
    }
}

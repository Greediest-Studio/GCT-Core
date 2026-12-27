package com.smd.gctcore.common.mixin.ftbquests;

import com.feed_the_beast.ftbquests.item.ItemLootCrate;
import com.feed_the_beast.ftbquests.quest.loot.LootCrate;
import com.feed_the_beast.ftbquests.tile.TileLootCrateOpener;
import com.smd.gctcore.common.integration.ftbquests.LootCrateOpening;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TileLootCrateOpener.class, remap = false)
public abstract class MixinTileLootCrateOpener {
    @Inject(method = "insertItem", at = @At("HEAD"), cancellable = true, require = 1)
    private void gctcore$openCrates(int slot, ItemStack stack, boolean simulate,
                                    CallbackInfoReturnable<ItemStack> cir) {
        TileLootCrateOpener opener = (TileLootCrateOpener) (Object) this;
        World world = opener.getWorld();
        if (slot != 0 || stack.isEmpty() || world == null || world.isRemote) {
            cir.setReturnValue(stack);
            return;
        }
        LootCrate crate = ItemLootCrate.getCrate(world, stack);
        if (crate == null) {
            cir.setReturnValue(stack);
            return;
        }
        EntityPlayerMP player = opener.owner == null ? null
                : world.getMinecraftServer().getPlayerList().getPlayerByUUID(opener.owner);
        cir.setReturnValue(LootCrateOpening.insert(opener, crate.table, stack, simulate, world.rand, player));
    }
}

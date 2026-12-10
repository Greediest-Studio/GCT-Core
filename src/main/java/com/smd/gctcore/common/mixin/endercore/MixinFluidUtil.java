package com.smd.gctcore.common.mixin.endercore;

import com.enderio.core.common.util.FluidUtil;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidBlock;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * {@code FluidUtil.getFluidTypeFromItem(ItemStack)} is called for every item tooltip via EnderIO's
 * {@code TooltipHandlerFluid.shouldHandleItem}. The stock implementation unconditionally calls
 * {@code stack.copy()} before checking {@code FLUID_HANDLER_ITEM_CAPABILITY}, triggering item stack
 * initialization, NBT copy, and {@code ForgeEventFactory.gatherCapabilities} on a throwaway copy
 * for tens of thousands of non-fluid items during HEI tooltip indexing.
 * <p>
 * Checking the original stack's capability first (and avoiding {@code copy()} when {@code count == 1}
 * because {@code drain(1000, false)} is read-only simulation) preserves identical behavior with zero
 * throwaway copies for non-fluid items.
 */
@Mixin(value = FluidUtil.class, remap = false)
public abstract class MixinFluidUtil {

    @Inject(method = "getFluidTypeFromItem(Lnet/minecraft/item/ItemStack;)Lnet/minecraftforge/fluids/FluidStack;",
            at = @At("HEAD"), cancellable = true)
    private static void gctcore$fastGetFluidTypeFromItem(ItemStack stack, CallbackInfoReturnable<FluidStack> cir) {
        if (stack == null || stack.isEmpty()) {
            cir.setReturnValue(null);
            return;
        }
        if (CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY != null
                && stack.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY, null)) {
            ItemStack probe = stack;
            if (stack.getCount() != 1) {
                probe = stack.copy();
                probe.setCount(1);
            }
            IFluidHandlerItem handler = probe.getCapability(CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY, null);
            if (handler != null) {
                cir.setReturnValue(handler.drain(1000, false));
                return;
            }
        }
        Block block = Block.getBlockFromItem(stack.getItem());
        if (block instanceof IFluidBlock) {
            Fluid fluid = ((IFluidBlock) block).getFluid();
            if (fluid != null) {
                cir.setReturnValue(new FluidStack(fluid, 1000));
                return;
            }
        }
        cir.setReturnValue(null);
    }
}

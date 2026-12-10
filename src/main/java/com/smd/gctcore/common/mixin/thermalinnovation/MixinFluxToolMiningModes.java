package com.smd.gctcore.common.mixin.thermalinnovation;

import cofh.core.init.CoreProps;
import cofh.core.util.RayTracer;
import cofh.thermalinnovation.item.ItemDrill;
import cofh.thermalinnovation.item.ItemMultiRFTool;
import cofh.thermalinnovation.item.ItemSaw;
import com.google.common.collect.ImmutableList;
import com.smd.gctcore.common.integration.thermalinnovation.FluxToolMiningMode;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;

@Mixin(value = {ItemDrill.class, ItemSaw.class}, remap = false)
abstract class MixinFluxToolMiningModes extends ItemMultiRFTool {
    @Shadow(remap = false) @Final @Mutable public static float[] MODE_EFF;

    protected MixinFluxToolMiningModes(String modName) {
        super(modName);
    }

    @Inject(method = "<clinit>", at = @At("RETURN"), require = 1)
    private static void gctcore$extendMiningPenalties(CallbackInfo ci) {
        float areaPenalty = MODE_EFF[FluxToolMiningMode.FIRST_MODE - 1];
        int originalLength = MODE_EFF.length;
        MODE_EFF = Arrays.copyOf(MODE_EFF, FluxToolMiningMode.FIRST_MODE + FluxToolMiningMode.values().length);
        Arrays.fill(MODE_EFF, originalLength, MODE_EFF.length, areaPenalty);
    }

    @Inject(method = "onBlockStartBreak", at = @At("HEAD"), cancellable = true, require = 1)
    private void gctcore$mineNewArea(ItemStack stack, BlockPos pos, EntityPlayer player,
                                    CallbackInfoReturnable<Boolean> cir) {
        FluxToolMiningMode mode = FluxToolMiningMode.find(getMode(stack), getNumModes(stack));
        if (mode == null) return;

        World world = player.world;
        if (world.isRemote) {
            cir.setReturnValue(false);
            return;
        }
        if (player.isSneaking() || !canHarvestBlock(world.getBlockState(pos), stack)) return;

        int count = 1;
        for (BlockPos target : gctcore$miningTargets(stack, pos, player, mode)) {
            if (harvestBlock(world, target, player)) count++;
        }
        if (!player.capabilities.isCreativeMode) useEnergy(stack, count, false);
        // Let Minecraft finish breaking the original target.
        cir.setReturnValue(false);
    }

    @Inject(method = "getAOEBlocks", at = @At("HEAD"), cancellable = true, require = 1)
    private void gctcore$previewNewArea(ItemStack stack, BlockPos pos, EntityPlayer player,
                                       CallbackInfoReturnable<ImmutableList<BlockPos>> cir) {
        FluxToolMiningMode mode = FluxToolMiningMode.find(getMode(stack), getNumModes(stack));
        if (mode != null) cir.setReturnValue(gctcore$miningTargets(stack, pos, player, mode));
    }

    @Unique
    private ImmutableList<BlockPos> gctcore$miningTargets(ItemStack stack, BlockPos origin, EntityPlayer player,
                                                         FluxToolMiningMode mode) {
        World world = player.world;
        IBlockState original = world.getBlockState(origin);
        if (player.isSneaking() || !canHarvestBlock(original, stack)
                || original.getBlockHardness(world, origin) <= 0.0F) return ImmutableList.of();

        RayTraceResult hit = RayTracer.retrace(player, false);
        if (hit == null || hit.sideHit == null || !origin.equals(hit.getBlockPos())) return ImmutableList.of();

        float minimumStrength = original.getPlayerRelativeBlockHardness(player, world, origin)
                / CoreProps.AOE_BREAK_FACTOR;
        EnumFacing inward = hit.sideHit.getOpposite();
        EnumFacing.Axis axis = inward.getAxis();
        EnumFacing across = axis == EnumFacing.Axis.X ? EnumFacing.SOUTH : EnumFacing.EAST;
        EnumFacing vertical = axis == EnumFacing.Axis.Y ? EnumFacing.SOUTH : EnumFacing.UP;
        int remaining = player.capabilities.isCreativeMode ? Integer.MAX_VALUE
                : getEnergyStored(stack) / energyPerUse - 1;
        ImmutableList.Builder<BlockPos> targets = ImmutableList.builder();

        for (int layer = 0; layer < mode.depth; layer++) {
            BlockPos center = origin.offset(inward, layer);
            for (int row = -mode.radius; row <= mode.radius; row++) {
                for (int column = -mode.radius; column <= mode.radius; column++) {
                    if (remaining <= 0) return targets.build();
                    BlockPos target = center.offset(across, column).offset(vertical, row);
                    if (target.equals(origin) || !world.isBlockLoaded(target)
                            || !world.isBlockModifiable(player, target) || world.isAirBlock(target)) continue;
                    IBlockState state = world.getBlockState(target);
                    float strength = state.getPlayerRelativeBlockHardness(player, world, target);
                    if (strength > 0.0F && strength >= minimumStrength && canHarvestBlock(state, stack)) {
                        targets.add(target);
                        remaining--;
                    }
                }
            }
        }
        return targets.build();
    }
}

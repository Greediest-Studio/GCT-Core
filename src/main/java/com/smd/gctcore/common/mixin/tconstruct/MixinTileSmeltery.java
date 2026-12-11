package com.smd.gctcore.common.mixin.tconstruct;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.smd.gctcore.common.config.GCTCompatConfig;
import com.smd.gctcore.common.integration.smeltery.AlloyBlocking;
import com.smd.gctcore.common.integration.smeltery.BlockAlloyControl;
import com.smd.gctcore.common.integration.smeltery.TileAlloyBlocker;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.smeltery.SmelteryTank;
import slimeknights.tconstruct.smeltery.multiblock.MultiblockDetection;
import slimeknights.tconstruct.smeltery.tileentity.TileSmeltery;
import slimeknights.tconstruct.smeltery.tileentity.TileSmelteryComponent;
import sol3675.smeltryaccelerator.BlockSmelteryAccelerator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Mixin(value = TileSmeltery.class, remap = false)
public class MixinTileSmeltery {
    @Unique private final List<BlockPos> gctcore_alloyControls = new ArrayList<>();

    @Inject(method = "updateStructureInfo", at = @At("RETURN"))
    private void gctcore_cacheAlloyControls(MultiblockDetection.MultiblockStructure structure, CallbackInfo ci) {
        TileSmeltery smeltery = (TileSmeltery) (Object) this;
        World world = smeltery.getWorld();
        gctcore_alloyControls.clear();
        if (world == null || world.isRemote) return;

        for (BlockPos pos : structure.blocks) {
            if (world.isBlockLoaded(pos) && world.getBlockState(pos).getBlock() instanceof BlockAlloyControl) {
                gctcore_alloyControls.add(pos.toImmutable());
            }
        }
    }

    @WrapMethod(method = "alloyAlloys")
    private void gctcore_applyAlloyControls(Operation<Void> original) {
        if (gctcore_alloyControls.isEmpty()) {
            original.call();
            return;
        }

        TileSmeltery smeltery = (TileSmeltery) (Object) this;
        World world = smeltery.getWorld();
        Set<String> blockedOutputs = null;
        for (BlockPos pos : gctcore_alloyControls) {
            if (!world.isBlockLoaded(pos) || !(world.getBlockState(pos).getBlock() instanceof BlockAlloyControl)) {
                continue;
            }
            TileEntity tile = world.getTileEntity(pos);
            if (tile instanceof TileAlloyBlocker) {
                TileAlloyBlocker blocker = (TileAlloyBlocker) tile;
                if (!blocker.isEnabled()) continue;
                if (blockedOutputs == null) blockedOutputs = new HashSet<>();
                blocker.collectBlockedOutputs(blockedOutputs);
            } else if (tile instanceof TileSmelteryComponent && world.isBlockPowered(pos)) {
                return;
            }
        }

        SmelteryTank tank = smeltery.getTank();
        if (tank != null && blockedOutputs != null && !blockedOutputs.isEmpty()) {
            AlloyBlocking.run(tank, blockedOutputs, original::call);
        } else {
            original.call();
        }
    }

    @ModifyConstant(method = "alloyAlloys", constant = @Constant(intValue = 10))
    private int gctcore_accelerateAlloyConstant(int constant) {
        TileEntity te = (TileEntity) (Object) this;
        if (te.getWorld() == null || te.getWorld().isRemote || !Loader.isModLoaded("simplesmelteryaccelerator")) {
            return constant;
        }
        if (!(te.getWorld().getBlockState(te.getPos().up()).getBlock() instanceof BlockSmelteryAccelerator)) return constant;

        int multiplier = GCTCompatConfig.smelteryIntegration.smelteryMultiplier;
        return multiplier > 1 ? constant * multiplier : constant;

    }
}

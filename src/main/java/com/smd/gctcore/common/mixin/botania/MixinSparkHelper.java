package com.smd.gctcore.common.mixin.botania;

import com.smd.gctcore.common.entity.botania.EntityCustomSpark;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.botania.api.mana.spark.ISparkAttachable;
import vazkii.botania.api.mana.spark.ISparkEntity;
import vazkii.botania.api.mana.spark.SparkHelper;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = SparkHelper.class, remap = false)
public abstract class MixinSparkHelper {

    @Inject(method = "getSparksAround", at = @At("RETURN"), cancellable = true, require = 1)
    private static void gctcore$findTieredSparks(World world, double x, double y, double z,
                                               CallbackInfoReturnable<List<ISparkEntity>> cir) {
        int receiverRange = SparkHelper.SPARK_SCAN_RANGE;
        TileEntity tile = world.getTileEntity(new BlockPos(x, y, z));
        if (tile instanceof ISparkAttachable) {
            ISparkEntity attachedSpark = ((ISparkAttachable) tile).getAttachedSpark();
            if (attachedSpark instanceof EntityCustomSpark) {
                receiverRange = ((EntityCustomSpark) attachedSpark).getSparkScanRange();
            }
        }

        AxisAlignedBB origin = new AxisAlignedBB(x, y, z, x, y, z);
        AxisAlignedBB receiverBounds = origin.grow(receiverRange);
        List<Entity> candidates = world.getEntitiesWithinAABB(Entity.class,
                origin.grow(EntityCustomSpark.MAX_SCAN_RANGE), entity -> entity instanceof ISparkEntity);
        List<ISparkEntity> sparks = new ArrayList<>(cir.getReturnValue());
        for (Entity candidate : candidates) {
            ISparkEntity spark = (ISparkEntity) candidate;
            if (sparks.contains(spark)) {
                continue;
            }
            boolean inRange = candidate.getEntityBoundingBox().intersects(receiverBounds);
            if (!inRange && candidate instanceof EntityCustomSpark) {
                int sourceRange = ((EntityCustomSpark) candidate).getSparkScanRange();
                inRange = candidate.getEntityBoundingBox().intersects(origin.grow(sourceRange));
            }
            if (inRange) {
                sparks.add(spark);
            }
        }
        cir.setReturnValue(sparks);
    }
}

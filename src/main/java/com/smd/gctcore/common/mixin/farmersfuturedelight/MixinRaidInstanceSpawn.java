package com.smd.gctcore.common.mixin.farmersfuturedelight;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.smd.gctcore.common.integration.farmersfuturedelight.RaidSpawnContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.objectweb.asm.Opcodes;
import xy177.farmersfuturedelight.api.raid.RaidEventDefinition;
import xy177.farmersfuturedelight.api.raid.RaidScriptRules;

@Pseudo
@Mixin(targets = "xy177.farmersfuturedelight.common.raid.RaidInstance", remap = false)
abstract class MixinRaidInstanceSpawn implements RaidSpawnContext {
    @Shadow BlockPos center;
    @Shadow @Final RaidEventDefinition definition;
    @Shadow private int cooldown;
    @Shadow abstract WorldServer world();
    @Shadow abstract boolean contains(BlockPos position);

    @Override
    public WorldServer gctcore$raidWorld() {
        return world();
    }

    @Override
    public BlockPos gctcore$raidCenter() {
        return center;
    }

    @Override
    public double gctcore$minimumSpawnDistance() {
        RaidScriptRules rules = definition.getScriptRules();
        return rules != null && rules.hasGeometry() ? rules.size() / 2.0 : definition.getRadius();
    }

    @Override
    public boolean gctcore$isInRaidRange(BlockPos position) {
        return contains(position);
    }

    // FFD 1.8.1 只有一次 spawn 调用。仅在最后一次选址和生成之间拦截找不到位置导致的停止。
    @Inject(method = "tick()V", cancellable = true, require = 1, allow = 1,
            slice = @Slice(
                    from = @At(value = "INVOKE:LAST", target = "Lxy177/farmersfuturedelight/common/raid/RaidWaveSpawner;findPosition(Lxy177/farmersfuturedelight/common/raid/RaidInstance;I)Lnet/minecraft/util/math/BlockPos;"),
                    to = @At(value = "INVOKE:LAST", target = "Lxy177/farmersfuturedelight/common/raid/RaidInstance;spawn(Lnet/minecraft/util/math/BlockPos;)V")),
            at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
                    target = "Lxy177/farmersfuturedelight/api/raid/RaidEventCallbacks$Outcome;STOPPED:Lxy177/farmersfuturedelight/api/raid/RaidEventCallbacks$Outcome;"))
    private void gctcore$retryWhenNoPosition(CallbackInfo ci) {
        cooldown = 20;
        ci.cancel();
    }

    // FFD retries obstructed scripted waves twice before stopping the raid.
    @ModifyExpressionValue(method = "spawn(Lnet/minecraft/util/math/BlockPos;)V",
            at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, ordinal = 0,
                    target = "Lxy177/farmersfuturedelight/common/raid/RaidInstance;spawnRetries:I"), require = 1)
    private int gctcore$keepRetryingObstructedScriptedWaves(int retries) {
        return 0;
    }
}

package com.smd.gctcore.common.mixin.chiselsandbits;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Random;

/**
 * 缓存 {@code ReflectionHelperBlock} 9 个探测方法的运行时方法名，
 * 仅在首次调用时通过原始 {@code markMethod()} 捕获一次，后续调用直接赋缓存值，
 * 消除启动阶段数万次 {@code new Throwable().fillInStackTrace()} 与 ~688 MB 栈帧对象分配。
 */
@Pseudo
@Mixin(targets = "mod.chiselsandbits.chiseledblock.ReflectionHelperBlock", remap = false)
public abstract class MixinReflectionHelperBlock {

    @Shadow
    public String MethodName;

    @Unique private static volatile String gctcore$nameBlockHardness;
    @Unique private static volatile String gctcore$nameAddCollisionBox;
    @Unique private static volatile String gctcore$namePlayerRelativeHardness;
    @Unique private static volatile String gctcore$nameExplosionEntity;
    @Unique private static volatile String gctcore$nameExplosionWorld;
    @Unique private static volatile String gctcore$nameQuantityDroppedState;
    @Unique private static volatile String gctcore$nameQuantityDroppedRand;
    @Unique private static volatile String gctcore$nameQuantityDroppedBonus;
    @Unique private static volatile String gctcore$nameEntityCollision;

    @Inject(method = {
            "func_176195_g(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)F",
            "getBlockHardness(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)F"
    }, at = @At("HEAD"), cancellable = true, require = 0)
    private void gctcore$headBlockHardness(IBlockState s, World w, BlockPos p, CallbackInfoReturnable<Float> cir) {
        String cached = gctcore$nameBlockHardness;
        if (cached != null) {
            this.MethodName = cached;
            cir.setReturnValue(0.0F);
        }
    }

    @Inject(method = {
            "func_176195_g(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)F",
            "getBlockHardness(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)F"
    }, at = @At("RETURN"), require = 0)
    private void gctcore$retBlockHardness(IBlockState s, World w, BlockPos p, CallbackInfoReturnable<Float> cir) {
        if (gctcore$nameBlockHardness == null && this.MethodName != null) {
            gctcore$nameBlockHardness = this.MethodName;
        }
    }

    @Inject(method = {
            "func_185477_a(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/AxisAlignedBB;Ljava/util/List;Lnet/minecraft/entity/Entity;Z)V",
            "addCollisionBoxToList(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/AxisAlignedBB;Ljava/util/List;Lnet/minecraft/entity/Entity;Z)V"
    }, at = @At("HEAD"), cancellable = true, require = 0)
    private void gctcore$headAddCollisionBox(IBlockState s, World w, BlockPos p, AxisAlignedBB b, List<AxisAlignedBB> l, Entity e, boolean u, CallbackInfo ci) {
        String cached = gctcore$nameAddCollisionBox;
        if (cached != null) {
            this.MethodName = cached;
            ci.cancel();
        }
    }

    @Inject(method = {
            "func_185477_a(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/AxisAlignedBB;Ljava/util/List;Lnet/minecraft/entity/Entity;Z)V",
            "addCollisionBoxToList(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/AxisAlignedBB;Ljava/util/List;Lnet/minecraft/entity/Entity;Z)V"
    }, at = @At("RETURN"), require = 0)
    private void gctcore$retAddCollisionBox(IBlockState s, World w, BlockPos p, AxisAlignedBB b, List<AxisAlignedBB> l, Entity e, boolean u, CallbackInfo ci) {
        if (gctcore$nameAddCollisionBox == null && this.MethodName != null) {
            gctcore$nameAddCollisionBox = this.MethodName;
        }
    }

    @Inject(method = {
            "func_180647_a(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)F",
            "getPlayerRelativeBlockHardness(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)F"
    }, at = @At("HEAD"), cancellable = true, require = 0)
    private void gctcore$headPlayerRelativeHardness(IBlockState s, EntityPlayer pl, World w, BlockPos p, CallbackInfoReturnable<Float> cir) {
        String cached = gctcore$namePlayerRelativeHardness;
        if (cached != null) {
            this.MethodName = cached;
            cir.setReturnValue(0.0F);
        }
    }

    @Inject(method = {
            "func_180647_a(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)F",
            "getPlayerRelativeBlockHardness(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)F"
    }, at = @At("RETURN"), require = 0)
    private void gctcore$retPlayerRelativeHardness(IBlockState s, EntityPlayer pl, World w, BlockPos p, CallbackInfoReturnable<Float> cir) {
        if (gctcore$namePlayerRelativeHardness == null && this.MethodName != null) {
            gctcore$namePlayerRelativeHardness = this.MethodName;
        }
    }

    @Inject(method = {
            "func_149638_a(Lnet/minecraft/entity/Entity;)F",
            "getExplosionResistance(Lnet/minecraft/entity/Entity;)F"
    }, at = @At("HEAD"), cancellable = true, require = 0)
    private void gctcore$headExplosionEntity(Entity e, CallbackInfoReturnable<Float> cir) {
        String cached = gctcore$nameExplosionEntity;
        if (cached != null) {
            this.MethodName = cached;
            cir.setReturnValue(0.0F);
        }
    }

    @Inject(method = {
            "func_149638_a(Lnet/minecraft/entity/Entity;)F",
            "getExplosionResistance(Lnet/minecraft/entity/Entity;)F"
    }, at = @At("RETURN"), require = 0)
    private void gctcore$retExplosionEntity(Entity e, CallbackInfoReturnable<Float> cir) {
        if (gctcore$nameExplosionEntity == null && this.MethodName != null) {
            gctcore$nameExplosionEntity = this.MethodName;
        }
    }

    @Inject(method = "getExplosionResistance(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/entity/Entity;Lnet/minecraft/world/Explosion;)F",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void gctcore$headExplosionWorld(World w, BlockPos p, Entity e, Explosion ex, CallbackInfoReturnable<Float> cir) {
        String cached = gctcore$nameExplosionWorld;
        if (cached != null) {
            this.MethodName = cached;
            cir.setReturnValue(0.0F);
        }
    }

    @Inject(method = "getExplosionResistance(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/entity/Entity;Lnet/minecraft/world/Explosion;)F",
            at = @At("RETURN"), require = 0)
    private void gctcore$retExplosionWorld(World w, BlockPos p, Entity e, Explosion ex, CallbackInfoReturnable<Float> cir) {
        if (gctcore$nameExplosionWorld == null && this.MethodName != null) {
            gctcore$nameExplosionWorld = this.MethodName;
        }
    }

    @Inject(method = "quantityDropped(Lnet/minecraft/block/state/IBlockState;ILjava/util/Random;)I",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void gctcore$headQuantityDroppedState(IBlockState s, int f, Random r, CallbackInfoReturnable<Integer> cir) {
        String cached = gctcore$nameQuantityDroppedState;
        if (cached != null) {
            this.MethodName = cached;
            cir.setReturnValue(0);
        }
    }

    @Inject(method = "quantityDropped(Lnet/minecraft/block/state/IBlockState;ILjava/util/Random;)I",
            at = @At("RETURN"), require = 0)
    private void gctcore$retQuantityDroppedState(IBlockState s, int f, Random r, CallbackInfoReturnable<Integer> cir) {
        if (gctcore$nameQuantityDroppedState == null && this.MethodName != null) {
            gctcore$nameQuantityDroppedState = this.MethodName;
        }
    }

    @Inject(method = {
            "func_149745_a(Ljava/util/Random;)I",
            "quantityDropped(Ljava/util/Random;)I"
    }, at = @At("HEAD"), cancellable = true, require = 0)
    private void gctcore$headQuantityDroppedRand(Random r, CallbackInfoReturnable<Integer> cir) {
        String cached = gctcore$nameQuantityDroppedRand;
        if (cached != null) {
            this.MethodName = cached;
            cir.setReturnValue(0);
        }
    }

    @Inject(method = {
            "func_149745_a(Ljava/util/Random;)I",
            "quantityDropped(Ljava/util/Random;)I"
    }, at = @At("RETURN"), require = 0)
    private void gctcore$retQuantityDroppedRand(Random r, CallbackInfoReturnable<Integer> cir) {
        if (gctcore$nameQuantityDroppedRand == null && this.MethodName != null) {
            gctcore$nameQuantityDroppedRand = this.MethodName;
        }
    }

    @Inject(method = {
            "func_149679_a(ILjava/util/Random;)I",
            "quantityDroppedWithBonus(ILjava/util/Random;)I"
    }, at = @At("HEAD"), cancellable = true, require = 0)
    private void gctcore$headQuantityDroppedBonus(int f, Random r, CallbackInfoReturnable<Integer> cir) {
        String cached = gctcore$nameQuantityDroppedBonus;
        if (cached != null) {
            this.MethodName = cached;
            cir.setReturnValue(0);
        }
    }

    @Inject(method = {
            "func_149679_a(ILjava/util/Random;)I",
            "quantityDroppedWithBonus(ILjava/util/Random;)I"
    }, at = @At("RETURN"), require = 0)
    private void gctcore$retQuantityDroppedBonus(int f, Random r, CallbackInfoReturnable<Integer> cir) {
        if (gctcore$nameQuantityDroppedBonus == null && this.MethodName != null) {
            gctcore$nameQuantityDroppedBonus = this.MethodName;
        }
    }

    @Inject(method = {
            "func_180634_a(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/Entity;)V",
            "onEntityCollision(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/Entity;)V"
    }, at = @At("HEAD"), cancellable = true, require = 0)
    private void gctcore$headEntityCollision(World w, BlockPos p, IBlockState s, Entity e, CallbackInfo ci) {
        String cached = gctcore$nameEntityCollision;
        if (cached != null) {
            this.MethodName = cached;
            ci.cancel();
        }
    }

    @Inject(method = {
            "func_180634_a(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/Entity;)V",
            "onEntityCollision(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/Entity;)V"
    }, at = @At("RETURN"), require = 0)
    private void gctcore$retEntityCollision(World w, BlockPos p, IBlockState s, Entity e, CallbackInfo ci) {
        if (gctcore$nameEntityCollision == null && this.MethodName != null) {
            gctcore$nameEntityCollision = this.MethodName;
        }
    }
}

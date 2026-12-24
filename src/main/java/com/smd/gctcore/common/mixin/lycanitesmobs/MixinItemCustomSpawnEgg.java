package com.smd.gctcore.common.mixin.lycanitesmobs;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.item.ItemCustomSpawnEgg;
import com.smd.gctcore.common.integration.lycanitesmobs.CreatureSpawnAttributes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ItemCustomSpawnEgg.class, remap = false)
abstract class MixinItemCustomSpawnEgg {
    @Unique
    private static final ThreadLocal<ItemStack> gctcore$blockUseEgg = new ThreadLocal<>();

    @WrapOperation(method = {"func_180614_a", "onItemUse"}, at = @At(value = "INVOKE", target =
            "Lcom/lycanitesmobs/core/item/ItemCustomSpawnEgg;spawnCreature(Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;DDD)Lnet/minecraft/entity/EntityLivingBase;"), require = 1)
    private EntityLivingBase gctcore$deferBlockUseJoin(ItemCustomSpawnEgg egg, World world, ItemStack stack,
            double x, double y, double z, Operation<EntityLivingBase> spawn) {
        ItemStack previous = gctcore$blockUseEgg.get();
        gctcore$blockUseEgg.set(stack);
        try {
            return spawn.call(egg, world, stack, x, y, z);
        } finally {
            if (previous == null) gctcore$blockUseEgg.remove();
            else gctcore$blockUseEgg.set(previous);
        }
    }

    @WrapOperation(method = {"func_180614_a", "onItemUse"}, at = @At(value = "INVOKE", target =
            "Lcom/lycanitesmobs/core/item/ItemCustomSpawnEgg;applyItemEntityDataToEntity(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/Entity;)V"), require = 1)
    private void gctcore$joinAfterEggData(ItemCustomSpawnEgg egg, World world, EntityPlayer player,
            ItemStack stack, Entity entity, Operation<Void> apply) {
        if (!world.isRemote && entity instanceof BaseCreatureEntity) {
            BaseCreatureEntity creature = (BaseCreatureEntity) entity;
            boolean needsInitialLevel = creature.needsInitialLevel;
            apply.call(egg, world, player, stack, entity);
            if (needsInitialLevel && stack.getTagCompound() != null
                    && !stack.getTagCompound().getCompoundTag("CreatureInfoSpawnEgg").hasKey("MobLevel", 99)) {
                creature.needsInitialLevel = true;
            }
            gctcore$prepareCreature(creature);
            world.spawnEntity(creature);
        } else {
            apply.call(egg, world, player, stack, entity);
        }
    }

    @WrapOperation(method = "spawnCreature", at = @At(value = "INVOKE", remap = true, target =
            "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z"), require = 1)
    private boolean gctcore$prepareBeforeJoin(World world, Entity entity, Operation<Boolean> spawn,
            World spawnWorld, ItemStack stack) {
        if (!world.isRemote && entity instanceof BaseCreatureEntity) {
            if (gctcore$blockUseEgg.get() == stack) return true;
            gctcore$prepareCreature((BaseCreatureEntity) entity);
        }
        return spawn.call(world, entity);
    }

    @Unique
    private static void gctcore$prepareCreature(BaseCreatureEntity creature) {
        ((CreatureSpawnAttributes) creature).gctcore$prepareSpawnAttributes(creature.firstSpawn, -1, -1, 0);
    }
}

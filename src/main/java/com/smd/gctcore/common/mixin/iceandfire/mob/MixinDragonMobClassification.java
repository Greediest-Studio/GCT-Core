package com.smd.gctcore.common.mixin.iceandfire.mob;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.github.alexthe666.iceandfire.entity.EntityDragonBase", remap = false)
public abstract class MixinDragonMobClassification extends EntityTameable implements IMob {
    protected MixinDragonMobClassification(World world) {
        super(world);
    }

    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return type != EnumCreatureType.CREATURE && super.isCreatureType(type, forSpawnCount);
    }
}

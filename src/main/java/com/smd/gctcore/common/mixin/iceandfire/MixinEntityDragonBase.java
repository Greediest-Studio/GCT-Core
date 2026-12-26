package com.smd.gctcore.common.mixin.iceandfire;

import com.smd.gctcore.common.config.GCTCompatConfig;
import com.smd.gctstages.Stages;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.github.alexthe666.iceandfire.entity.EntityDragonBase", remap = false)
public abstract class MixinEntityDragonBase {
    @Shadow(remap = false)
    public abstract boolean isModelDead();

    @Inject(method = {
            "processInteract(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/EnumHand;)Z",
            "func_184645_a(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/EnumHand;)Z"
    }, at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void gctcore$requireDragonCorpseStage(EntityPlayer player, EnumHand hand,
                                                   CallbackInfoReturnable<Boolean> cir) {
        if (player.world.isRemote || !isModelDead()) {
            return;
        }

        String requiredStage = GCTCompatConfig.iceAndFireIntegration.dragonCorpseRequiredStage.trim();
        if (!requiredStage.isEmpty() && !Stages.has(player, requiredStage)) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + "你暂时没有解剖巨龙的资格！"));
            cir.setReturnValue(true);
        }
    }
}

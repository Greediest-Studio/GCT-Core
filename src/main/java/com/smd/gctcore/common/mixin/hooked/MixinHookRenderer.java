package com.smd.gctcore.common.mixin.hooked;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.smd.gctcore.common.integration.hooked.VoidHookIntegration;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import thecodewarrior.hooked.client.ModelHandle;

@Pseudo
@Mixin(targets = "thecodewarrior.hooked.client.HookRenderer", remap = false)
public abstract class MixinHookRenderer {
    private static final ModelHandle GCTCORE$VOID_ANCHOR_MODEL =
            new ModelHandle(new ResourceLocation("gctcore", "hook/void"));
    private static final ResourceLocation GCTCORE$ENDER_CHAIN_VERTICAL =
            new ResourceLocation("hooked", "textures/hooks/ender/chain1.png");
    private static final ResourceLocation GCTCORE$ENDER_CHAIN_HORIZONTAL =
            new ResourceLocation("hooked", "textures/hooks/ender/chain2.png");
    private static final ResourceLocation GCTCORE$VOID_CHAIN_VERTICAL =
            new ResourceLocation("gctcore", "textures/hooks/void/chain1.png");
    private static final ResourceLocation GCTCORE$VOID_CHAIN_HORIZONTAL =
            new ResourceLocation("gctcore", "textures/hooks/void/chain2.png");

    @Redirect(method = "renderHook", at = @At(value = "INVOKE",
            target = "Lthecodewarrior/hooked/client/ModelHandle;get()Lnet/minecraft/client/renderer/block/model/IBakedModel;"))
    private IBakedModel gctcore$useVoidAnchorModel(ModelHandle original) {
        return VoidHookIntegration.isRenderingVoidHook() ? GCTCORE$VOID_ANCHOR_MODEL.get() : original.get();
    }

    @WrapOperation(method = "renderHook", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureManager;func_110577_a(Lnet/minecraft/util/ResourceLocation;)V")
    }, require = 1)
    private void gctcore$bindVoidChainTexture(TextureManager manager, ResourceLocation texture, Operation<Void> original) {
        ResourceLocation selected = texture;
        if (VoidHookIntegration.isRenderingVoidHook()) {
            if (GCTCORE$ENDER_CHAIN_VERTICAL.equals(texture)) selected = GCTCORE$VOID_CHAIN_VERTICAL;
            if (GCTCORE$ENDER_CHAIN_HORIZONTAL.equals(texture)) selected = GCTCORE$VOID_CHAIN_HORIZONTAL;
        }
        original.call(manager, selected);
    }
}

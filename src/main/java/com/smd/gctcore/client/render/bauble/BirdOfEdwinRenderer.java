package com.smd.gctcore.client.render.bauble;

import com.smd.gctcore.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class BirdOfEdwinRenderer {

    private static final ModelResourceLocation MODEL = new ModelResourceLocation(Tags.MOD_ID + ":bird_of_edwin_cage", "inventory");

    private BirdOfEdwinRenderer() {
    }

    public static void render(ItemStack stack, EntityPlayer player) {
        Minecraft minecraft = Minecraft.getMinecraft();
        Render<?> renderer = minecraft.getRenderManager().getEntityRenderObject(player);
        if (stack.isEmpty() || !(renderer instanceof RenderPlayer)) {
            return;
        }

        TextureManager textures = minecraft.getTextureManager();
        textures.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        ITextureObject atlas = textures.getTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        atlas.setBlurMipmap(false, false);
        GlStateManager.pushMatrix();
        try {
            // Baubles' BODY pass preserves model space; HEAD applies its own rotations.
            // Use the already posed head instead, just like vanilla's LayerCustomHead.
            if (player.isSneaking()) {
                GlStateManager.translate(0.0F, 0.2F, 0.0F);
            }
            ((RenderPlayer) renderer).getMainModel().bipedHead.postRender(1.0F / 16.0F);

            GlStateManager.translate(0.0F, -0.25F, 0.0F);
            GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.scale(0.625F, -0.625F, -0.625F);
            RenderItem itemRenderer = minecraft.getRenderItem();
            // Resolve after resource reloads, without changing the stack's normal item model.
            IBakedModel model = itemRenderer.getItemModelMesher().getModelManager().getModel(MODEL);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableRescaleNormal();
            GlStateManager.alphaFunc(516, 0.1F);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(
                    GlStateManager.SourceFactor.SRC_ALPHA,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                    GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ZERO
            );
            model = ForgeHooksClient.handleCameraTransforms(model, ItemCameraTransforms.TransformType.HEAD, false);
            itemRenderer.renderItem(stack, model);
        } finally {
            GlStateManager.cullFace(GlStateManager.CullFace.BACK);
            GlStateManager.popMatrix();
            GlStateManager.disableRescaleNormal();
            GlStateManager.disableBlend();
            textures.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
            atlas.restoreLastBlurMipmap();
        }
    }
}

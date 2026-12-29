package com.smd.gctcore.client.integration.celestial;

import com.brandon3055.draconicevolution.blocks.tileentity.TileCelestialManipulator;
import com.brandon3055.draconicevolution.client.render.tile.RenderTileCelestialManipulator;
import com.smd.gctcore.common.integration.celestial.TileAdvancedCelestial;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

public final class RenderAdvancedCelestial extends RenderTileCelestialManipulator {
    private static final int[] COLORS = {0xFF8AFF96, 0xFFFFE475, 0xFFFF945E, 0xFFA4E8FF};
    private static final double TURN = Math.PI * 2;

    private static int seasonColor(int index) {
        return COLORS[index / 3];
    }

    @Override
    public void render(TileCelestialManipulator tile, double x, double y, double z,
                       float partialTicks, int destroyStage, float alpha) {
        super.render(tile, x, y, z, partialTicks, destroyStage, alpha);
        TileAdvancedCelestial machine = (TileAdvancedCelestial) tile;
        int target = machine.getSeasonTarget();
        if (target < 0 || target >= TileAdvancedCelestial.SEASON_COUNT) return;

        float age = MathHelper.clamp(machine.getWorld().getTotalWorldTime() - machine.getSeasonStart() + partialTicks,
                0, TileAdvancedCelestial.SEASON_DURATION);
        float strength = Math.min(1F, Math.min(age / 20F, (TileAdvancedCelestial.SEASON_DURATION - age) / 25F));
        double radius = .5 + 1.65 * strength;
        double spin = .057 * Math.min(age, 104F);

        GlStateManager.pushMatrix();
        GlStateManager.translate(x + .5, y + 1.5 + strength * 1.4, z + .5);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.depthMask(false);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);

        for (int mark = 0; mark < TileAdvancedCelestial.SEASON_COUNT; mark++) {
            double angle = mark * TURN / TileAdvancedCelestial.SEASON_COUNT + spin;
            double height = Math.sin(angle * 2 + age * .04) * .27;
            float glow = strength * (mark == target ? 1F : .44F);
            int color = seasonColor(mark);
            double size = mark == target ? .37 : .19;
            // A vertical diamond at each of the twelve calendar marks.
            point(buffer, angle, radius, height + size, color, glow);
            point(buffer, angle, radius + size * .62, height, color, glow);
            point(buffer, angle, radius, height - size, color, glow);
            point(buffer, angle, radius - size * .62, height, color, glow);
            for (int segment = 0; segment < 5; segment++) {
                double from = angle + segment * TURN / 60;
                double to = from + TURN / 60;
                point(buffer, from, radius - .28, -.34, color, glow * .65F);
                point(buffer, to, radius - .28, -.34, color, glow * .65F);
                point(buffer, to, radius - .19, -.34, color, glow * .65F);
                point(buffer, from, radius - .19, -.34, color, glow * .65F);
            }
        }

        if (age > 94 && age < 130) {
            float pulse = (age - 94) / 36F;
            double wave = 1.6 + pulse * 3.4;
            int color = seasonColor(target);
            for (int i = 0; i < 48; i++) {
                double from = i * TURN / 48, to = (i + 1) * TURN / 48;
                float glow = (1 - pulse) * .65F;
                point(buffer, from, wave, -1.5, color, glow);
                point(buffer, to, wave, -1.5, color, glow);
                point(buffer, to, wave + .17, -1.5, color, 0);
                point(buffer, from, wave + .17, -1.5, color, 0);
            }
        }
        tessellator.draw();
        GlStateManager.depthMask(true);
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private static void point(BufferBuilder buffer, double angle, double radius, double y, int rgb, float alpha) {
        buffer.pos(Math.cos(angle) * radius, y, Math.sin(angle) * radius)
                .color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, (int) (alpha * 255)).endVertex();
    }
}

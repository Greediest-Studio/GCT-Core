package com.smd.gctcore.common.mixin.hei;

import com.smd.gctcore.common.integration.jei.HeiTooltipState;
import mezz.jei.api.gui.IGuiProperties;
import mezz.jei.config.Config;
import mezz.jei.gui.overlay.IngredientListOverlay;
import mezz.jei.input.GuiTextFieldFilter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = IngredientListOverlay.class, remap = false)
public abstract class MixinIngredientListOverlay {

    @Shadow(remap = false)
    @Final
    private GuiTextFieldFilter searchField;

    @Shadow(remap = false)
    private IGuiProperties guiProperties;

    @Shadow(remap = false)
    public abstract boolean isSearchDisplayed();

    @Inject(method = "drawScreen(Lnet/minecraft/client/Minecraft;IIF)V", at = @At("TAIL"), remap = false)
    private void gctcore$drawTooltipBuildingNotice(Minecraft minecraft, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (HeiTooltipState.activeBuilder == null || this.guiProperties == null || !this.isSearchDisplayed()) {
            return;
        }
        String filterText = Config.getFilterText();
        if (filterText == null || filterText.indexOf('#') < 0) {
            return;
        }
        String text = I18n.format("gui.gctcore.hei.tooltip_building");
        FontRenderer font = minecraft.fontRenderer;
        int w = font.getStringWidth(text) + 10;
        int x = Math.max(2, this.searchField.x + (this.searchField.width - w) / 2);
        if (minecraft.currentScreen != null && x + w > minecraft.currentScreen.width - 2) {
            x = Math.max(2, minecraft.currentScreen.width - 2 - w);
        }
        int y = this.searchField.y - 16;
        if (y < 2) {
            y = this.searchField.y + this.searchField.height + 2;
        }
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        Gui.drawRect(x - 1, y - 1, x + w + 1, y + 15, 0xFFD9A441);
        Gui.drawRect(x, y, x + w, y + 14, 0xD8181818);
        font.drawStringWithShadow(text, x + 5, y + 3, 0xFFFFE082);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }
}

package com.smd.gctcore.client.integration.celestial;

import com.brandon3055.brandonscore.client.gui.modulargui_old.MGuiElementBase;
import com.brandon3055.brandonscore.client.gui.modulargui_old.modularelements.MGuiBorderedRect;
import com.brandon3055.brandonscore.client.gui.modulargui_old.modularelements.MGuiButton;
import com.brandon3055.brandonscore.client.gui.modulargui_old.modularelements.MGuiButtonSolid;
import com.brandon3055.brandonscore.client.gui.modulargui_old.modularelements.MGuiLabel;
import com.brandon3055.brandonscore.utils.InfoHelper;
import com.brandon3055.draconicevolution.client.gui.GuiCelestialManipulator;
import com.smd.gctcore.Tags;
import com.smd.gctcore.common.integration.celestial.TileAdvancedCelestial;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

public final class GuiAdvancedCelestial extends GuiCelestialManipulator {
    private static final String SEASON_TAB = "GCT_SEASON_TAB";
    private static final String SEASON_BUTTON = "GCT_SEASON";
    private static final String REDSTONE_SEASON = "GCT_REDSTONE_SEASON";
    private static final String LANG = "gui.gctcore.celestial.";
    private static final ResourceLocation SEASON_ICONS = new ResourceLocation(Tags.MOD_ID, "textures/gui/celestial_seasons.png");
    private static final int ICON_SIZE = 12;
    private final TileAdvancedCelestial tile;
    private final List<MGuiButton> seasonButtons = new ArrayList<>();
    private final List<MGuiButton> redstoneButtons = new ArrayList<>();
    private MGuiBorderedRect redstoneBackground;
    private MGuiButton seasonTab;
    private boolean seasons;

    public GuiAdvancedCelestial(EntityPlayer player, TileAdvancedCelestial tile) {
        super(player, tile);
        this.tile = tile;
        this.seasons = tile.isSeasonTabSelected();
    }

    @Override
    public void initGui() {
        super.initGui();
        seasonButtons.clear();
        redstoneButtons.clear();
        manager.getElements().removeIf(element -> element instanceof MGuiLabel && element.yPos == guiTop - 12);
        manager.add(new MGuiLabel(
                this, guiLeft, guiTop - 12, xSize, 12, I18n.format("tile.gctcore.advanced_celestial_manipulator.name"))
                .setTextColour(InfoHelper.GUI_TITLE));
        seasonTab = new MGuiButtonSolid(this, SEASON_TAB, guiLeft + (xSize - 50) / 2, guiTop + 1, 50, 12,
                I18n.format(LANG + "tab")) {
            @Override
            public int getTextColour(boolean hovered, boolean disabled) {
                return disabled ? 0x90600000 : hovered ? 0x9080FFFF : 0x9060FF60;
            }

            @Override
            public int getBorderColour(boolean hovered, boolean disabled) {
                return disabled || hovered ? 0x9000FF00 : 0x9000FFFF;
            }
        }.setColours(0x90000000, 0x90111111, 0x90222222);
        manager.add(seasonTab);
        redstoneBackground = new MGuiBorderedRect(this, guiLeft + xSize, guiTop + 42, 66, 55)
                .setBorderColour(0xFF505050);
        manager.add(redstoneBackground);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 4; col++) {
                int index = col * 3 + row;
                String label = I18n.format(LANG + "season." + index);
                MGuiButton direct = new MGuiButtonSolid(this, SEASON_BUTTON, guiLeft + 4 + col * 43,
                        guiTop + 24 + row * 21, 42, 14, I18n.format(LANG + "short." + index));
                direct.setButtonId(index).setToolTip(new String[]{label});
                seasonButtons.add(direct);
                manager.add(direct);
                MGuiButton redstone = new MGuiButtonSolid(this, REDSTONE_SEASON, guiLeft + xSize + 1 + col * 16,
                        guiTop + 44 + row * 17, 16, 16, "") {
                    @Override
                    public void renderBackgroundLayer(Minecraft minecraft, int mouseX, int mouseY, float partialTicks) {
                        super.renderBackgroundLayer(minecraft, mouseX, mouseY, partialTicks);
                        minecraft.getTextureManager().bindTexture(SEASON_ICONS);
                        GlStateManager.color(1, 1, 1, 1);
                        GlStateManager.enableBlend();
                        Gui.drawModalRectWithCustomSizedTexture(xPos + 2, yPos + 2, index / 3 * ICON_SIZE,
                                index % 3 * ICON_SIZE, ICON_SIZE, ICON_SIZE, 4 * ICON_SIZE, 3 * ICON_SIZE);
                        GlStateManager.disableBlend();
                    }

                    @Override
                    public int getBorderColour(boolean hovered, boolean disabled) {
                        return disabled ? 0xFFF00000 : hovered ? 0xFF909090 : 0xFF505050;
                    }
                };
                redstone.setButtonId(index).setToolTip(new String[]{label});
                redstoneButtons.add(redstone);
                manager.add(redstone);
            }
        }
        refreshSeasonControls();
        manager.initElements();
    }

    @Override
    public void onMGuiEvent(String event, MGuiElementBase element) {
        if (!(element instanceof MGuiButton)) {
            super.onMGuiEvent(event, element);
            return;
        }
        MGuiButton button = (MGuiButton) element;
        switch (button.buttonName) {
            case SEASON_TAB:
                seasons = true;
                tile.selectSeasonTab(true);
                refreshSeasonControls();
                return;
            case SEASON_BUTTON:
                tile.requestSeason(button.buttonId);
                return;
            case REDSTONE_SEASON:
                int mode = TileAdvancedCelestial.FIRST_SEASON_MODE + button.buttonId;
                tile.sendPacketToServer(output -> output.writeInt(mode), 1);
                return;
            case "WEATHER_MODE":
            case "SUN_MODE":
                if (seasons) tile.selectSeasonTab(false);
                seasons = false;
                refreshSeasonControls();
                break;
            default:
                break;
        }
        super.onMGuiEvent(event, element);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        refreshSeasonControls();
    }

    private void refreshSeasonControls() {
        seasonTab.disabled = seasons;
        for (MGuiButton button : seasonButtons) button.setEnabled(seasons);
        for (MGuiElementBase element : manager.getElements()) {
            if (element == seasonTab || seasonButtons.contains(element)) continue;
            if (element.xPos >= guiLeft && element.xPos < guiLeft + xSize
                    && element.yPos >= guiTop + 20 && element.yPos < guiTop + 97) {
                element.setEnabled(!seasons);
            }
            if (seasons && element instanceof MGuiButton && element.yPos == guiTop + 1) {
                ((MGuiButton) element).disabled = false;
            }
        }
        boolean open = super.getGuiExtraAreas().get(0).width > 18;
        redstoneBackground.setEnabled(open);
        for (MGuiButton button : redstoneButtons) {
            button.setEnabled(open);
            button.disabled = tile.rsMode.value == TileAdvancedCelestial.FIRST_SEASON_MODE + button.buttonId;
        }
    }

    @Override
    public List<Rectangle> getGuiExtraAreas() {
        List<Rectangle> areas = super.getGuiExtraAreas();
        if (redstoneBackground != null && redstoneBackground.isEnabled()) {
            areas.add(new Rectangle(redstoneBackground.xPos, redstoneBackground.yPos, 66, 55));
        }
        return areas;
    }
}

package com.smd.gctcore.common.integration.smeltery;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import com.smd.gctcore.common.network.GctNetworkHandler;
import slimeknights.tconstruct.library.client.GuiUtil;

import java.awt.Rectangle;
import java.io.IOException;
import java.util.Collections;

public class GuiAlloyBlocker extends GuiContainer {
    private static final ResourceLocation CHEST = new ResourceLocation("textures/gui/container/generic_54.png");
    private final TileAlloyBlocker blocker;
    private final InventoryPlayer playerInventory;
    private GuiButton toggle;

    public GuiAlloyBlocker(InventoryPlayer inventory, TileAlloyBlocker blocker) {
        super(new ContainerAlloyBlocker(inventory, blocker));
        this.blocker = blocker;
        this.playerInventory = inventory;
        ySize = 168;
    }

    @Override
    public void initGui() {
        super.initGui();
        toggle = addButton(new GuiButton(0, guiLeft + 144, guiTop + 4, 24, 12, ""));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if(button == toggle) {
            sendClick(-1, "");
        }
    }

    public Rectangle filterBounds(int slot) {
        return new Rectangle(guiLeft + 8 + 18 * (slot % 9), guiTop + 18 + 18 * (slot / 9), 16, 16);
    }

    public void markFluid(int slot, Fluid fluid) {
        sendClick(slot, fluid.getName());
    }

    private void sendClick(int slot, String fluid) {
        GctNetworkHandler.CHANNEL.sendToServer(new AlloyBlockerClickPacket(inventorySlots.windowId, slot, fluid));
    }

    private int slotAt(int x, int y) {
        for(int slot = 0; slot < TileAlloyBlocker.SLOT_COUNT; slot++) {
            if(filterBounds(slot).contains(x, y)) {
                return slot;
            }
        }
        return -1;
    }

    @Override
    protected void mouseClicked(int x, int y, int button) throws IOException {
        int slot = slotAt(x, y);
        if(slot >= 0) {
            if(button == 0 || button == 1) {
                sendClick(slot, "");
            }
            return;
        }
        super.mouseClicked(x, y, button);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        toggle.displayString = I18n.format(blocker.isEnabled() ? "gui.gctcore.alloy_blocker.on" : "gui.gctcore.alloy_blocker.off");
        super.drawScreen(mouseX, mouseY, partialTicks);
        renderHoveredToolTip(mouseX, mouseY);

        int slot = slotAt(mouseX, mouseY);
        if(slot >= 0) {
            Fluid fluid = blocker.getFilter(slot);
            if(fluid != null) {
                drawHoveringText(Collections.singletonList(new FluidStack(fluid, 1).getLocalizedName()), mouseX, mouseY);
            }
        }
        else if(toggle.isMouseOver()) {
            drawHoveringText(Collections.singletonList(I18n.format("gui.gctcore.alloy_blocker.toggle")), mouseX, mouseY);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRenderer.drawString(I18n.format("tile.gctcore.alloy_blocker.name"), 8, 6, 0x404040);
        fontRenderer.drawString(playerInventory.getDisplayName().getUnformattedText(), 8, 73, 0x404040);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1F, 1F, 1F, 1F);
        mc.getTextureManager().bindTexture(CHEST);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, 71);
        drawTexturedModalRect(guiLeft, guiTop + 71, 0, 125, xSize, 97);

        RenderHelper.disableStandardItemLighting();
        GlStateManager.enableBlend();
        for(int slot = 0; slot < TileAlloyBlocker.SLOT_COUNT; slot++) {
            Fluid fluid = blocker.getFilter(slot);
            if(fluid != null) {
                Rectangle bounds = filterBounds(slot);
                GuiUtil.renderTiledFluid(bounds.x, bounds.y, bounds.width, bounds.height, zLevel, new FluidStack(fluid, 1));
            }
        }
        GlStateManager.color(1F, 1F, 1F, 1F);
        GlStateManager.disableBlend();
    }
}

package com.smd.gctcore.common.integration.smeltery;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import slimeknights.mantle.common.IInventoryGui;
import slimeknights.tconstruct.smeltery.tileentity.TileSmelteryComponent;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Set;

public class TileAlloyBlocker extends TileSmelteryComponent implements IInventoryGui {
    public static final int SLOT_COUNT = 27;
    private final Fluid[] filters = new Fluid[SLOT_COUNT];
    private boolean enabled = true;

    @Nullable
    public Fluid getFilter(int slot) {
        return filters[slot];
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void toggleEnabled() {
        enabled = !enabled;
        sync();
    }

    public void toggleFilter(int slot, @Nullable Fluid fluid) {
        if(slot < 0 || slot >= SLOT_COUNT) {
            return;
        }
        Fluid replacement = filters[slot] == fluid ? null : fluid;
        if(filters[slot] != replacement) {
            filters[slot] = replacement;
            sync();
        }
    }

    public void collectBlockedOutputs(Set<String> outputs) {
        if(enabled) {
            for(Fluid fluid : filters) {
                if(fluid != null) {
                    outputs.add(fluid.getName());
                }
            }
        }
    }

    private void sync() {
        markDirty();
        IBlockState state = world.getBlockState(pos);
        world.notifyBlockUpdate(pos, state, state, 2);
    }

    @Override
    public NBTTagCompound writeCustomNBT(NBTTagCompound tag) {
        tag = super.writeCustomNBT(tag);
        tag.setBoolean("AlloyBlockingEnabled", enabled);
        NBTTagList entries = new NBTTagList();
        for(int slot = 0; slot < filters.length; slot++) {
            if(filters[slot] != null) {
                NBTTagCompound entry = new NBTTagCompound();
                entry.setByte("Slot", (byte) slot);
                entry.setString("Fluid", filters[slot].getName());
                entries.appendTag(entry);
            }
        }
        tag.setTag("AlloyFilters", entries);
        return tag;
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        super.readCustomNBT(tag);
        enabled = !tag.hasKey("AlloyBlockingEnabled") || tag.getBoolean("AlloyBlockingEnabled");
        Arrays.fill(filters, null);
        NBTTagList entries = tag.getTagList("AlloyFilters", Constants.NBT.TAG_COMPOUND);
        for(int i = 0; i < entries.tagCount(); i++) {
            NBTTagCompound entry = entries.getCompoundTagAt(i);
            int slot = entry.getByte("Slot");
            if(slot >= 0 && slot < filters.length) {
                filters[slot] = FluidRegistry.getFluid(entry.getString("Fluid"));
            }
        }
    }

    @Override
    public Container createContainer(InventoryPlayer inventory, World world, BlockPos pos) {
        return new ContainerAlloyBlocker(inventory, this);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public GuiContainer createGui(InventoryPlayer inventory, World world, BlockPos pos) {
        return new GuiAlloyBlocker(inventory, this);
    }
}

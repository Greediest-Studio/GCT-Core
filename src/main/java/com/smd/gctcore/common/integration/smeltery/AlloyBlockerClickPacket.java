package com.smd.gctcore.common.integration.smeltery;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public final class AlloyBlockerClickPacket implements IMessage {
    private int window;
    private int slot;
    private String ghostFluid;

    public AlloyBlockerClickPacket() {}

    AlloyBlockerClickPacket(int window, int slot, String ghostFluid) {
        this.window = window;
        this.slot = slot;
        this.ghostFluid = ghostFluid;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        window = buffer.readInt();
        slot = buffer.readByte();
        ghostFluid = ByteBufUtils.readUTF8String(buffer);
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(window);
        buffer.writeByte(slot);
        ByteBufUtils.writeUTF8String(buffer, ghostFluid);
    }

    private void apply(EntityPlayerMP player) {
        if (!(player.openContainer instanceof ContainerAlloyBlocker)) return;
        ContainerAlloyBlocker container = (ContainerAlloyBlocker) player.openContainer;
        if (container.windowId != window || !container.canInteractWith(player)) return;

        TileAlloyBlocker blocker = container.getBlocker();
        if (slot == -1 && ghostFluid.isEmpty()) {
            blocker.toggleEnabled();
        } else if (slot >= 0 && slot < TileAlloyBlocker.SLOT_COUNT) {
            if (!ghostFluid.isEmpty()) {
                Fluid fluid = FluidRegistry.getFluid(ghostFluid);
                if (fluid != null) blocker.toggleFilter(slot, fluid);
            } else {
                ItemStack carried = player.inventory.getItemStack();
                FluidStack contained = FluidUtil.getFluidContained(carried);
                if (carried.isEmpty() || contained != null) {
                    blocker.toggleFilter(slot, contained == null ? null : contained.getFluid());
                }
            }
        }
    }

    public static final class Handler implements IMessageHandler<AlloyBlockerClickPacket, IMessage> {
        @Override
        public IMessage onMessage(AlloyBlockerClickPacket message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> message.apply(player));
            return null;
        }
    }
}

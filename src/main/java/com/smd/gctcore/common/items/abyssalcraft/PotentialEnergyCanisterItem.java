package com.smd.gctcore.common.items.abyssalcraft;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import baubles.api.cap.BaublesCapabilities;
import baubles.api.cap.IBaublesItemHandler;
import com.shinoow.abyssalcraft.api.energy.IEnergyContainerItem;
import com.smd.gctcore.Tags;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidActionResult;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public final class PotentialEnergyCanisterItem extends Item implements IBauble {
    public enum Tier {
        BASIC("basic", 1000, 0x676767),
        ABYSSAL_WASTELAND("abyssal_wasteland", 2000, 0x233322),
        DREADLANDS("dreadlands", 5000, 0x4D000C),
        OMOTHOL("omothol", 10000, 0x6A6A62),
        DARK_REALM("dark_realm", 20000, 0x343337),
        DEEP_DARK_REALM("deep_dark_realm", 50000, 0x111014),
        TWISTED_RUINS("twisted_ruins", 100000, 0x255E72);

        private final String id;
        private final int capacity;
        private final int color;

        Tier(String id, int capacity, int color) {
            this.id = id;
            this.capacity = capacity;
            this.color = color;
        }
    }

    private static final String POTENTIAL_ENERGY_FLUID = "pe";
    private static final int CHARGE_INTERVAL = 20;
    private static final int ENERGY_PER_MB = 65;

    private final Tier tier;

    public PotentialEnergyCanisterItem(Tier tier) {
        this.tier = tier;
        String name = "potential_energy_canister_" + tier.id;
        setRegistryName(Tags.MOD_ID, name);
        setTranslationKey(Tags.MOD_ID + "." + name);
        setCreativeTab(CreativeTabs.TOOLS);
        setMaxStackSize(1);
        addPropertyOverride(new ResourceLocation(Tags.MOD_ID, "filled"),
                (stack, world, holder) -> getContents(stack) == null ? 0 : 1);
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable NBTTagCompound nbt) {
        return new FluidHandlerItemStack(stack, tier.capacity);
    }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side,
                                           float hitX, float hitY, float hitZ, EnumHand hand) {
        if (!world.isRemote && world.isBlockModifiable(player, pos)
                && player.canPlayerEdit(pos, side, player.getHeldItem(hand))
                && FluidUtil.interactWithFluidHandler(player, hand, world, pos, side)) {
            return EnumActionResult.SUCCESS;
        }
        return EnumActionResult.PASS;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote) {
            FluidStack fluid = getContents(stack);
            boolean pouring = player.isSneaking();
            RayTraceResult hit = rayTrace(world, player, !pouring);
            if (hit != null && hit.typeOfHit == RayTraceResult.Type.BLOCK && hit.sideHit != null) {
                BlockPos pos = hit.getBlockPos();
                BlockPos target = pouring ? pos.offset(hit.sideHit) : pos;
                if (world.isBlockModifiable(player, target) && player.canPlayerEdit(target, hit.sideHit, stack)) {
                    FluidActionResult result = FluidActionResult.FAILURE;
                    if (!pouring && (fluid == null || tier.capacity - fluid.amount >= Fluid.BUCKET_VOLUME)) {
                        result = FluidUtil.tryPickUpFluid(stack, player, world, pos, hit.sideHit);
                    } else if (pouring && fluid != null && fluid.amount >= Fluid.BUCKET_VOLUME) {
                        fluid.amount = Fluid.BUCKET_VOLUME;
                        result = FluidUtil.tryPlaceFluid(player, world, target, stack, fluid);
                    }
                    if (result.isSuccess()) {
                        return ActionResult.newResult(EnumActionResult.SUCCESS, result.getResult());
                    }
                }
            }
        }
        return ActionResult.newResult(EnumActionResult.PASS, stack);
    }

    @Override
    public BaubleType getBaubleType(ItemStack stack) {
        return BaubleType.TRINKET;
    }

    @Override
    public boolean willAutoSync(ItemStack stack, EntityLivingBase wearer) {
        return true;
    }

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase wearer) {
        if (wearer instanceof EntityPlayer) {
            tickCanister(stack, (EntityPlayer) wearer);
        }
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity holder, int slot, boolean selected) {
        if (holder instanceof EntityPlayer) {
            tickCanister(stack, (EntityPlayer) holder);
        }
    }

    private void tickCanister(ItemStack stack, EntityPlayer player) {
        if (player.world.isRemote || player.ticksExisted % CHARGE_INTERVAL != 0 || !stack.hasTagCompound()) {
            return;
        }

        IFluidHandlerItem tank = FluidUtil.getFluidHandler(stack);
        if (tank == null) {
            return;
        }
        FluidStack fuel = tank.drain(CHARGE_INTERVAL, false);
        if (fuel == null || !isPotentialEnergy(fuel)) {
            return;
        }
        int energyLimit = fuel.amount * ENERGY_PER_MB;
        float maxEnergyAdded = 0;
        // InventoryPlayer includes the hotbar, armor and offhand.
        for (int slot = 0; slot < player.inventory.getSizeInventory(); slot++) {
            maxEnergyAdded = Math.max(maxEnergyAdded, charge(player.inventory.getStackInSlot(slot), energyLimit));
        }
        IBaublesItemHandler baubles = player.getCapability(BaublesCapabilities.CAPABILITY_BAUBLES, null);
        if (baubles != null) {
            for (int slot = 0; slot < baubles.getSlots(); slot++) {
                float energyAdded = charge(baubles.getStackInSlot(slot), energyLimit);
                if (energyAdded > 0) {
                    maxEnergyAdded = Math.max(maxEnergyAdded, energyAdded);
                    baubles.setChanged(slot, true);
                }
            }
        }
        if (maxEnergyAdded > 0) {
            fuel.amount = Math.min(fuel.amount, (int) Math.ceil(maxEnergyAdded / (double) ENERGY_PER_MB));
            tank.drain(fuel, true);
            player.inventory.markDirty();
        }
    }

    private static float charge(ItemStack stack, int energyLimit) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IEnergyContainerItem)) {
            return 0;
        }
        IEnergyContainerItem container = (IEnergyContainerItem) stack.getItem();
        if (!container.canAcceptPE(stack)) {
            return 0;
        }
        float stored = container.getContainedEnergy(stack);
        float amount = Math.min(energyLimit, container.getMaxEnergy(stack) - stored);
        if (!(amount > 0)) {
            return 0;
        }
        container.addEnergy(stack, amount);
        return Math.min(amount, container.getContainedEnergy(stack) - stored);
    }

    private static boolean isPotentialEnergy(FluidStack fluid) {
        return POTENTIAL_ENERGY_FLUID.equals(fluid.getFluid().getName());
    }

    @Nullable
    private static FluidStack getContents(ItemStack stack) {
        IFluidHandlerItem tank = FluidUtil.getFluidHandler(stack);
        return tank == null ? null : tank.drain(Integer.MAX_VALUE, false);
    }

    @SideOnly(Side.CLIENT)
    public int getTint(ItemStack stack, int layer) {
        if (layer == 1) {
            return tier.color;
        }
        if (layer == 2) {
            FluidStack fluid = getContents(stack);
            if (fluid != null && !isPotentialEnergy(fluid)) {
                return fluid.getFluid().getColor(fluid);
            }
        }
        return -1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        FluidStack fluid = getContents(stack);
        String name = fluid == null ? I18n.format("tooltip.gctcore.potential_energy_canister.empty")
                : fluid.getLocalizedName();
        tooltip.add(I18n.format("tooltip.gctcore.potential_energy_canister.fluid",
                name, fluid == null ? 0 : fluid.amount, tier.capacity));
        tooltip.add(I18n.format("tooltip.gctcore.potential_energy_canister.charge"));
    }
}

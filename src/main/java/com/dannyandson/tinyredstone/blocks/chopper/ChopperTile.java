package com.dannyandson.tinyredstone.blocks.chopper;

import com.dannyandson.tinyredstone.blocks.MadeFrom;
import com.dannyandson.tinyredstone.setup.Registration;
import net.minecraft.block.Block;
import net.minecraft.block.BlockGlass;
import net.minecraft.block.BlockStainedGlass;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nonnull;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Block Chopper: one input slot; the output (8 tiny blocks or 2 covers in the input's texture) is computed. */
public class ChopperTile extends TileEntity {

    public static final String[] TYPES = {"Tiny Block", "Dark Cover", "Light Cover"};
    /** upstream data/tinyredstone/tiny_block_overrides/more_tiny_blocks.json "disabled" entries */
    private static final Set<String> DENY = new HashSet<>(Arrays.asList(
            "minecraft:noteblock", "minecraft:slime", "minecraft:redstone_lamp", "minecraft:lit_redstone_lamp",
            "minecraft:piston", "minecraft:sticky_piston"));

    public final ItemStackHandler input = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }
    };
    private String itemType = TYPES[0];

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String type) {
        if (Arrays.asList(TYPES).contains(type)) {
            itemType = type;
            markDirty();
        }
    }

    public ItemStack getOutput() {
        return craft(input.getStackInSlot(0), itemType);
    }

    @SuppressWarnings("deprecation")
    public static ItemStack craft(ItemStack in, String type) {
        if (in.isEmpty() || !(in.getItem() instanceof ItemBlock)) return ItemStack.EMPTY;
        Block block = ((ItemBlock) in.getItem()).getBlock();
        int meta = in.getItem().getMetadata(in.getMetadata());
        IBlockState state;
        try {
            state = block.getStateFromMeta(meta);
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
        ResourceLocation id = block.getRegistryName();
        if (id == null || DENY.contains(id.toString())) return ItemStack.EMPTY;
        if (!state.isFullCube() || !state.isFullBlock() && !(block instanceof BlockGlass || block instanceof BlockStainedGlass)) return ItemStack.EMPTY;
        if (state.canProvidePower() || block.hasTileEntity(state)) return ItemStack.EMPTY;

        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("made_from", MadeFrom.tag(id, block.damageDropped(state)));
        ItemStack out;
        if (TYPES[1].equals(type)) {
            out = new ItemStack(Registration.PANEL_COVER_DARK, 2);
            out.setTagCompound(tag);
        } else if (TYPES[2].equals(type)) {
            out = new ItemStack(Registration.PANEL_COVER_LIGHT, 2);
            out.setTagCompound(tag);
        } else if (block instanceof BlockGlass || block instanceof BlockStainedGlass) {
            out = new ItemStack(Registration.TINY_TRANSPARENT_BLOCK, 8);
            if (block != Blocks.GLASS) out.setTagCompound(tag);
        } else {
            out = new ItemStack(Registration.TINY_SOLID_BLOCK, 8);
            if (!(block == Blocks.WOOL && meta == 0)) out.setTagCompound(tag);
        }
        return out;
    }

    /** automation: slot 0 = input (insert), slot 1 = output (extract one batch per input item) */
    private final IItemHandler automation = new IItemHandler() {
        @Override
        public int getSlots() {
            return 2;
        }

        @Nonnull
        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == 0 ? input.getStackInSlot(0) : getOutput();
        }

        @Nonnull
        @Override
        public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            if (slot != 0 || craft(stack, itemType).isEmpty()) return stack;
            return input.insertItem(0, stack, simulate);
        }

        @Nonnull
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != 1) return ItemStack.EMPTY;
            ItemStack out = getOutput();
            if (out.isEmpty() || amount < out.getCount()) return ItemStack.EMPTY;
            if (!simulate) input.extractItem(0, 1, false);
            return out;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }
    };

    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, EnumFacing facing) {
        return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(capability, facing);
    }

    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, EnumFacing facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
            return CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(automation);
        return super.getCapability(capability, facing);
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        input.deserializeNBT(compound.getCompoundTag("input"));
        if (compound.hasKey("output_type")) setItemType(compound.getString("output_type"));
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setTag("input", input.serializeNBT());
        compound.setString("output_type", itemType);
        return compound;
    }
}

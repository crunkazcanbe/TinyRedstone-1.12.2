package com.dannyandson.tinyredstone.blocks.chopper;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ChopperContainer extends Container {

    public final ChopperTile tile;
    private final InventoryBasic result = new InventoryBasic("result", false, 1);
    private final Slot inputSlot, outputSlot;

    public ChopperContainer(InventoryPlayer playerInv, ChopperTile tile) {
        this.tile = tile;
        inputSlot = addSlotToContainer(new SlotItemHandler(tile.input, 0, 30, 44));
        outputSlot = addSlotToContainer(new Slot(result, 0, 12 + 7 * 18, 44) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public ItemStack onTake(EntityPlayer player, ItemStack stack) {
                tile.input.extractItem(0, 1, false);
                updateResult();
                return super.onTake(player, stack);
            }
        });
        int leftCol = 12, ySize = 184;
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, leftCol + col * 18, ySize - (4 - row) * 18 - 10));
        for (int col = 0; col < 9; col++)
            addSlotToContainer(new Slot(playerInv, col, leftCol + col * 18, ySize - 24));
        updateResult();
    }

    public void updateResult() {
        result.setInventorySlotContents(0, tile.getOutput());
    }

    @Override
    public void detectAndSendChanges() {
        // recompute every tick on the server (input may change by automation or the type button)
        ItemStack out = tile.getOutput();
        if (!ItemStack.areItemStacksEqual(out, result.getStackInSlot(0)))
            result.setInventorySlotContents(0, out);
        super.detectAndSendChanges();
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return player.getDistanceSq(tile.getPos().add(0.5, 0.5, 0.5)) <= 64 && tile.getWorld().getTileEntity(tile.getPos()) == tile;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return ItemStack.EMPTY;
        if (index == 1) {
            // shift-click output: craft batches while the input lasts (overflow drops at the player)
            for (int i = 0; i < 64 && !tile.getOutput().isEmpty(); i++) {
                ItemStack out = tile.getOutput().copy();
                tile.input.extractItem(0, 1, false);
                player.inventory.addItemStackToInventory(out);
                if (!out.isEmpty()) {
                    player.dropItem(out, false);
                    break;
                }
            }
            updateResult();
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();
        if (index == 0) {
            if (!mergeItemStack(stack, 2, inventorySlots.size(), true)) return ItemStack.EMPTY;
        } else if (!mergeItemStack(stack, 0, 1, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        updateResult();
        return copy;
    }
}

package com.dannyandson.tinyredstone.blocks.chopper;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class ChopperGuiHandler implements IGuiHandler {
    public static final int CHOPPER = 0;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        return id == CHOPPER && te instanceof ChopperTile ? new ChopperContainer(player.inventory, (ChopperTile) te) : null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        return id == CHOPPER && te instanceof ChopperTile ? new ChopperScreen(new ChopperContainer(player.inventory, (ChopperTile) te)) : null;
    }
}

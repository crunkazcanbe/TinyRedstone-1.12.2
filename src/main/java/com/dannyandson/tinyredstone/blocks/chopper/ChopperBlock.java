package com.dannyandson.tinyredstone.blocks.chopper;

import com.dannyandson.tinyredstone.TinyRedstone;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.client.resources.I18n;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class ChopperBlock extends Block implements ITileEntityProvider {

    public ChopperBlock() {
        super(Material.WOOD);
        setHardness(1.5f);
        setSoundType(SoundType.WOOD);
    }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new ChopperTile();
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!world.isRemote)
            player.openGui(TinyRedstone.INSTANCE, ChopperGuiHandler.CHOPPER, world, pos.getX(), pos.getY(), pos.getZ());
        return true;
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof ChopperTile) {
            ItemStack in = ((ChopperTile) te).input.getStackInSlot(0);
            if (!in.isEmpty())
                InventoryHelper.spawnItemStack(world, pos.getX(), pos.getY(), pos.getZ(), in);
        }
        super.breakBlock(world, pos, state);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(TextFormatting.GRAY + I18n.format("message.block.tinyredstone.block_chopper"));
    }
}

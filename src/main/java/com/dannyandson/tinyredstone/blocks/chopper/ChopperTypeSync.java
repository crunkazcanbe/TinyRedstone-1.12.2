package com.dannyandson.tinyredstone.blocks.chopper;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** client -> server: Block Chopper output type button */
public class ChopperTypeSync implements IMessage {
    private BlockPos pos;
    private String type;

    public ChopperTypeSync() {
    }

    public ChopperTypeSync(BlockPos pos, String type) {
        this.pos = pos;
        this.type = type;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        pos = BlockPos.fromLong(buf.readLong());
        type = ByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeLong(pos.toLong());
        ByteBufUtils.writeUTF8String(buf, type);
    }

    public static class Handler implements IMessageHandler<ChopperTypeSync, IMessage> {
        @Override
        public IMessage onMessage(ChopperTypeSync msg, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                if (player.getDistanceSq(msg.pos) > 64 || !player.world.isBlockLoaded(msg.pos)) return;
                TileEntity te = player.world.getTileEntity(msg.pos);
                if (te instanceof ChopperTile) ((ChopperTile) te).setItemType(msg.type);
            });
            return null;
        }
    }
}

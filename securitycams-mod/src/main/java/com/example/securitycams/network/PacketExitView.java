package com.example.securitycams.network;

import com.example.securitycams.server.ViewManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Client -> server: stop watching, return the player to where he was. */
public class PacketExitView implements IMessage {
    public PacketExitView() {
    }

    @Override
    public void fromBytes(ByteBuf buf) {
    }

    @Override
    public void toBytes(ByteBuf buf) {
    }

    public static class Handler implements IMessageHandler<PacketExitView, IMessage> {
        @Override
        public IMessage onMessage(PacketExitView message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    ViewManager.stop(player, false);
                }
            });
            return null;
        }
    }
}

package com.example.securitycams.network;

import com.example.securitycams.server.ViewManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Client -> server: start watching (or switch to) camera id. */
public class PacketViewCamera implements IMessage {
    public int id;

    public PacketViewCamera() {
    }

    public PacketViewCamera(int id) {
        this.id = id;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        id = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(id);
    }

    public static class Handler implements IMessageHandler<PacketViewCamera, IMessage> {
        @Override
        public IMessage onMessage(final PacketViewCamera message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    ViewManager.view(player, message.id);
                }
            });
            return null;
        }
    }
}

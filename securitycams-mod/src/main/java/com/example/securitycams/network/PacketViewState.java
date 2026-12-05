package com.example.securitycams.network;

import com.example.securitycams.SecurityCams;
import com.example.securitycams.data.CameraInfo;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.util.ArrayList;
import java.util.List;

/** Server -> client: the player is now watching camera currentId (or -1 = stop watching). */
public class PacketViewState implements IMessage {
    public int currentId = -1;
    public List<CameraInfo> cameras = new ArrayList<CameraInfo>();

    public PacketViewState() {
    }

    public PacketViewState(int currentId, List<CameraInfo> cameras) {
        this.currentId = currentId;
        this.cameras = cameras;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        currentId = buf.readInt();
        cameras = CameraInfo.readList(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(currentId);
        CameraInfo.writeList(buf, cameras);
    }

    public static class Handler implements IMessageHandler<PacketViewState, IMessage> {
        @Override
        public IMessage onMessage(PacketViewState message, MessageContext ctx) {
            SecurityCams.proxy.viewState(message.currentId, message.cameras);
            return null;
        }
    }
}

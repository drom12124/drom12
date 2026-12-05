package com.example.securitycams.network;

import com.example.securitycams.SecurityCams;
import com.example.securitycams.data.CameraInfo;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.util.ArrayList;
import java.util.List;

/** Server -> client: open the tablet with the list of cameras. */
public class PacketCameraList implements IMessage {
    public List<CameraInfo> cameras = new ArrayList<CameraInfo>();

    public PacketCameraList() {
    }

    public PacketCameraList(List<CameraInfo> cameras) {
        this.cameras = cameras;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        cameras = CameraInfo.readList(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        CameraInfo.writeList(buf, cameras);
    }

    public static class Handler implements IMessageHandler<PacketCameraList, IMessage> {
        @Override
        public IMessage onMessage(PacketCameraList message, MessageContext ctx) {
            SecurityCams.proxy.openTablet(message.cameras);
            return null;
        }
    }
}

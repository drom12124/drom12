package com.example.securitycams.network;

import com.example.securitycams.SecurityCams;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class NetworkHandler {
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(SecurityCams.MODID);

    public static void init() {
        int id = 0;
        CHANNEL.registerMessage(PacketCameraList.Handler.class, PacketCameraList.class, id++, Side.CLIENT);
        CHANNEL.registerMessage(PacketViewState.Handler.class, PacketViewState.class, id++, Side.CLIENT);
        CHANNEL.registerMessage(PacketViewCamera.Handler.class, PacketViewCamera.class, id++, Side.SERVER);
        CHANNEL.registerMessage(PacketExitView.Handler.class, PacketExitView.class, id++, Side.SERVER);
    }

    public static void sendTo(IMessage message, EntityPlayerMP player) {
        CHANNEL.sendTo(message, player);
    }

    public static void sendToServer(IMessage message) {
        CHANNEL.sendToServer(message);
    }
}

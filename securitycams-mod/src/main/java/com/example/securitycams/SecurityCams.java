package com.example.securitycams;

import com.example.securitycams.network.NetworkHandler;
import com.example.securitycams.proxy.CommonProxy;
import com.example.securitycams.server.ServerEvents;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = SecurityCams.MODID, name = SecurityCams.NAME, version = SecurityCams.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public class SecurityCams {
    public static final String MODID = "securitycams";
    public static final String NAME = "Security Cameras";
    public static final String VERSION = "1.0.0";

    @SidedProxy(clientSide = "com.example.securitycams.proxy.ClientProxy", serverSide = "com.example.securitycams.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        NetworkHandler.init();
        MinecraftForge.EVENT_BUS.register(new ServerEvents());
    }
}

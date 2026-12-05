package com.example.securitycams.proxy;

import com.example.securitycams.client.ClientState;
import com.example.securitycams.client.GuiCameraView;
import com.example.securitycams.client.GuiTablet;
import com.example.securitycams.data.CameraInfo;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

public class ClientProxy extends CommonProxy {

    @Override
    public void openTablet(final List<CameraInfo> cameras) {
        final Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(new Runnable() {
            @Override
            public void run() {
                mc.displayGuiScreen(new GuiTablet(cameras));
            }
        });
    }

    @Override
    public void viewState(final int currentId, final List<CameraInfo> cameras) {
        final Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(new Runnable() {
            @Override
            public void run() {
                if (currentId < 0) {
                    boolean was = ClientState.active;
                    ClientState.leave(mc);
                    if (was && mc.currentScreen instanceof GuiCameraView) {
                        mc.displayGuiScreen(null);
                    }
                    return;
                }
                if (!ClientState.active) {
                    ClientState.prevView = mc.gameSettings.thirdPersonView;
                    mc.gameSettings.thirdPersonView = 0;
                    ClientState.active = true;
                }
                ClientState.currentId = currentId;
                ClientState.cameras = new ArrayList<CameraInfo>(cameras);
                if (mc.currentScreen instanceof GuiCameraView) {
                    ((GuiCameraView) mc.currentScreen).refresh();
                } else {
                    mc.displayGuiScreen(new GuiCameraView());
                }
            }
        });
    }
}

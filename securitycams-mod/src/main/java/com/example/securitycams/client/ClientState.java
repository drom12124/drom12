package com.example.securitycams.client;

import com.example.securitycams.data.CameraInfo;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

/** Client-side state of the camera view. */
public class ClientState {
    public static boolean active = false;
    public static int currentId = -1;
    public static int prevView = 0;
    public static List<CameraInfo> cameras = new ArrayList<CameraInfo>();

    public static CameraInfo current() {
        for (CameraInfo c : cameras) {
            if (c.id == currentId) {
                return c;
            }
        }
        return null;
    }

    public static int indexOfCurrent() {
        for (int i = 0; i < cameras.size(); i++) {
            if (cameras.get(i).id == currentId) {
                return i;
            }
        }
        return 0;
    }

    public static void leave(Minecraft mc) {
        if (active) {
            mc.gameSettings.thirdPersonView = prevView;
        }
        active = false;
        currentId = -1;
    }
}

package com.example.securitycams.proxy;

import com.example.securitycams.data.CameraInfo;

import java.util.List;

public class CommonProxy {
    /** Client only: open the tablet GUI. */
    public void openTablet(List<CameraInfo> cameras) {
    }

    /** Client only: enter / update / leave the camera view. currentId &lt; 0 = leave. */
    public void viewState(int currentId, List<CameraInfo> cameras) {
    }
}

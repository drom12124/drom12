package com.example.securitycams.client;

import com.example.securitycams.SecurityCams;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** While watching a camera hide the vanilla HUD and the player's hand. */
@Mod.EventBusSubscriber(modid = SecurityCams.MODID, value = Side.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (ClientState.active) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent event) {
        if (ClientState.active) {
            event.setCanceled(true);
        }
    }
}

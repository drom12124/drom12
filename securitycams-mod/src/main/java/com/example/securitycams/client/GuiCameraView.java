package com.example.securitycams.client;

import com.example.securitycams.data.CameraInfo;
import com.example.securitycams.network.NetworkHandler;
import com.example.securitycams.network.PacketExitView;
import com.example.securitycams.network.PacketViewCamera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Random;

/**
 * The live camera view. The player entity sits at the camera lens (see server ViewManager),
 * so the normal world renderer draws the real-time image; this screen only adds the
 * tablet frame, texts and buttons on top.
 */
public class GuiCameraView extends GuiScreen {
    private static final int BEZEL = 10;
    private static final int MAX_CHIPS = 10;

    private final SimpleDateFormat timeFormat = new SimpleDateFormat("dd.MM.yyyy  HH:mm:ss");
    private final Random rand = new Random();
    private int readyTicks = 0;

    public void refresh() {
        readyTicks = 0;
        if (width > 0) {
            buildButtons();
        }
    }

    @Override
    public void initGui() {
        buildButtons();
    }

    private void buildButtons() {
        buttonList.clear();
        List<CameraInfo> cams = ClientState.cameras;
        int n = cams.size();
        int idx = ClientState.indexOfCurrent();
        int visible = Math.min(n, MAX_CHIPS);
        int start = 0;
        if (n > visible) {
            start = Math.max(0, Math.min(idx - visible / 2, n - visible));
        }
        int chipW = 24, h = 18, gap = 4, navW = 22, exitW = 64;
        int total = navW + gap + visible * (chipW + gap) + navW + gap + 8 + exitW;
        int x = (width - total) / 2;
        int y = height - BEZEL - 28;
        GuiFlatButton prev = new GuiFlatButton(0, x, y, navW, h, "<", false);
        prev.enabled = n > 1;
        buttonList.add(prev);
        x += navW + gap;
        for (int i = 0; i < visible; i++) {
            CameraInfo c = cams.get(start + i);
            GuiFlatButton b = new GuiFlatButton(100 + start + i, x, y, chipW, h, String.valueOf(c.id), false);
            b.selected = c.id == ClientState.currentId;
            buttonList.add(b);
            x += chipW + gap;
        }
        GuiFlatButton next = new GuiFlatButton(1, x, y, navW, h, ">", false);
        next.enabled = n > 1;
        buttonList.add(next);
        x += navW + gap + 8;
        buttonList.add(new GuiFlatButton(2, x, y, exitW, h, I18n.format("securitycams.view.exit"), false));
    }

    private void switchBy(int d) {
        List<CameraInfo> cams = ClientState.cameras;
        int n = cams.size();
        if (n > 1) {
            int idx = (ClientState.indexOfCurrent() + d + n) % n;
            NetworkHandler.sendToServer(new PacketViewCamera(cams.get(idx).id));
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) {
            switchBy(-1);
        } else if (button.id == 1) {
            switchBy(1);
        } else if (button.id == 2) {
            mc.displayGuiScreen(null);
        } else if (button.id >= 100) {
            int idx = button.id - 100;
            if (idx >= 0 && idx < ClientState.cameras.size()) {
                CameraInfo c = ClientState.cameras.get(idx);
                if (c.id != ClientState.currentId) {
                    NetworkHandler.sendToServer(new PacketViewCamera(c.id));
                }
            }
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_LEFT || keyCode == Keyboard.KEY_A) {
            switchBy(-1);
        } else if (keyCode == Keyboard.KEY_RIGHT || keyCode == Keyboard.KEY_D) {
            switchBy(1);
        } else if (mc.gameSettings.keyBindInventory.isActiveAndMatches(keyCode)) {
            mc.displayGuiScreen(null);
        } else {
            super.keyTyped(typedChar, keyCode); // ESC closes
        }
    }

    @Override
    public void updateScreen() {
        CameraInfo info = ClientState.current();
        if (info != null && mc.player != null && mc.world != null
                && mc.player.getDistanceSq(info.pos) < 25.0D
                && mc.world.isBlockLoaded(info.pos, false)) {
            readyTicks++;
        } else {
            readyTicks = 0;
        }
    }

    private boolean isReady() {
        return readyTicks >= 12;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        boolean live = isReady();
        if (!live) {
            drawStatic();
        }
        drawFrame(live);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawStatic() {
        drawRect(0, 0, width, height, 0xFF080B0F);
        for (int i = 0; i < 140; i++) {
            int x = rand.nextInt(Math.max(1, width));
            int y = rand.nextInt(Math.max(1, height));
            int g = 25 + rand.nextInt(70);
            int len = 6 + rand.nextInt(40);
            drawRect(x, y, Math.min(width, x + len), y + 1 + rand.nextInt(2), 0xFF000000 | (g << 16) | (g << 8) | g);
        }
        drawCenteredString(fontRenderer, I18n.format("securitycams.view.connecting"), width / 2, height / 2 - 4, 0xFFBFD4EA);
    }

    private void drawFrame(boolean live) {
        int w = width, h = height, b = BEZEL;
        int bez = 0xFF0C0E11;
        drawRect(0, 0, w, b, bez);
        drawRect(0, h - b, w, h, bez);
        drawRect(0, b, b, h - b, bez);
        drawRect(w - b, b, w, h - b, bez);
        int line = 0xFF2A3038;
        drawRect(b - 1, b - 1, w - b + 1, b, line);
        drawRect(b - 1, h - b, w - b + 1, h - b + 1, line);
        drawRect(b - 1, b, b, h - b, line);
        drawRect(w - b, b, w - b + 1, h - b, line);

        drawGradientRect(b, b, w - b, b + 24, 0xAA000000, 0x00000000);
        drawGradientRect(b, h - b - 44, w - b, h - b, 0x00000000, 0xBB000000);

        CameraInfo info = ClientState.current();
        if (info != null) {
            String name = I18n.format("securitycams.camera_name", info.id);
            fontRenderer.drawStringWithShadow(name, b + 8, b + 7, 0xFFFFFFFF);
            String pos = info.pos.getX() + ", " + info.pos.getY() + ", " + info.pos.getZ();
            fontRenderer.drawStringWithShadow(pos, b + 8, h - b - 14, 0xFF9FB2C6);
        }
        int idx = ClientState.indexOfCurrent() + 1;
        String counter = idx + " / " + Math.max(1, ClientState.cameras.size());
        fontRenderer.drawStringWithShadow(counter, w / 2 - fontRenderer.getStringWidth(counter) / 2, b + 7, 0xFFBFD4EA);

        String time = timeFormat.format(new Date());
        int tw = fontRenderer.getStringWidth(time);
        fontRenderer.drawStringWithShadow(time, w - b - 8 - tw, b + 7, 0xFFE0E0E0);
        if (live && (Minecraft.getSystemTime() / 500L) % 2L == 0L) {
            int rx = w - b - 8 - tw - 40;
            drawRect(rx, b + 8, rx + 6, b + 14, 0xFFE02424);
            fontRenderer.drawStringWithShadow(I18n.format("securitycams.view.rec"), rx + 10, b + 7, 0xFFFFFFFF);
        }
    }

    @Override
    public void onGuiClosed() {
        if (ClientState.active) {
            ClientState.leave(mc);
            NetworkHandler.sendToServer(new PacketExitView());
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}

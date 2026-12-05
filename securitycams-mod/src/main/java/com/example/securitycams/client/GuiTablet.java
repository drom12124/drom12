package com.example.securitycams.client;

import com.example.securitycams.data.CameraInfo;
import com.example.securitycams.network.NetworkHandler;
import com.example.securitycams.network.PacketViewCamera;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

import java.io.IOException;
import java.util.List;

/** The tablet: list of all cameras, pick one to watch it. */
public class GuiTablet extends GuiScreen {
    private static final int W = 280;
    private static final int H = 196;
    private static final int PER_PAGE = 5;

    private final List<CameraInfo> cameras;
    private int page = 0;
    private int px, py;

    public GuiTablet(List<CameraInfo> cameras) {
        this.cameras = cameras;
    }

    private int pages() {
        return Math.max(1, (cameras.size() + PER_PAGE - 1) / PER_PAGE);
    }

    @Override
    public void initGui() {
        px = (width - W) / 2;
        py = (height - H) / 2;
        buttonList.clear();
        page = Math.max(0, Math.min(page, pages() - 1));
        int start = page * PER_PAGE;
        for (int i = 0; i < PER_PAGE && start + i < cameras.size(); i++) {
            CameraInfo c = cameras.get(start + i);
            GuiFlatButton b = new GuiFlatButton(100 + i, px + 18, py + 46 + i * 24, W - 36, 20, I18n.format("securitycams.camera_name", c.id), true);
            b.subtitle = c.pos.getX() + ", " + c.pos.getY() + ", " + c.pos.getZ();
            buttonList.add(b);
        }
        int by = py + H - 34;
        GuiFlatButton prev = new GuiFlatButton(0, px + 18, by, 24, 18, "<", false);
        GuiFlatButton next = new GuiFlatButton(1, px + 46, by, 24, 18, ">", false);
        prev.enabled = page > 0;
        next.enabled = page < pages() - 1;
        buttonList.add(prev);
        buttonList.add(next);
        buttonList.add(new GuiFlatButton(2, px + W - 18 - 70, by, 70, 18, I18n.format("securitycams.tablet.close"), false));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) {
            page--;
            initGui();
        } else if (button.id == 1) {
            page++;
            initGui();
        } else if (button.id == 2) {
            mc.displayGuiScreen(null);
        } else if (button.id >= 100) {
            int index = page * PER_PAGE + (button.id - 100);
            if (index >= 0 && index < cameras.size()) {
                NetworkHandler.sendToServer(new PacketViewCamera(cameras.get(index).id));
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        // body
        drawRect(px - 2, py - 2, px + W + 2, py + H + 2, 0xFF3A414B);
        drawRect(px, py, px + W, py + H, 0xFF0C0E11);
        // screen
        drawRect(px + 8, py + 8, px + W - 8, py + H - 8, 0xFF0F1B2D);
        drawGradientRect(px + 8, py + 8, px + W - 8, py + 38, 0xFF1B3A66, 0xFF0F1B2D);
        fontRenderer.drawStringWithShadow(I18n.format("securitycams.tablet.title"), px + 18, py + 18, 0xFFFFFFFF);
        String count = I18n.format("securitycams.tablet.count", cameras.size());
        fontRenderer.drawStringWithShadow(count, px + W - 18 - fontRenderer.getStringWidth(count), py + 18, 0xFF8FA3B8);
        if (cameras.isEmpty()) {
            drawCenteredString(fontRenderer, I18n.format("securitycams.tablet.empty1"), px + W / 2, py + 80, 0xFFFFFFFF);
            drawCenteredString(fontRenderer, I18n.format("securitycams.tablet.empty2"), px + W / 2, py + 94, 0xFF8FA3B8);
        } else {
            String pg = (page + 1) + " / " + pages();
            drawCenteredString(fontRenderer, pg, px + W / 2, py + H - 29, 0xFF8FA3B8);
        }
        // home indicator
        drawRect(px + W / 2 - 14, py + H - 6, px + W / 2 + 14, py + H - 5, 0xFF59606B);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}

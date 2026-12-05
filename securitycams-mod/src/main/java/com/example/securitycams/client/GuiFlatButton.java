package com.example.securitycams.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;

/** Flat, modern-looking button used in the tablet UI. */
public class GuiFlatButton extends GuiButton {
    public String subtitle = null;
    public boolean selected = false;
    private final boolean leftAligned;

    public GuiFlatButton(int id, int x, int y, int w, int h, String text, boolean leftAligned) {
        super(id, x, y, w, h, text);
        this.leftAligned = leftAligned;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!visible) {
            return;
        }
        hovered = mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
        int bg = !enabled ? 0xFF1A1E24 : selected ? 0xFF2F6FED : hovered ? 0xFF2B3542 : 0xFF1D252E;
        drawRect(x, y, x + width, y + height, bg);
        drawRect(x, y + height - 1, x + width, y + height, selected ? 0xFF5C94FF : 0xFF313B47);
        int tc = !enabled ? 0xFF6B7480 : 0xFFFFFFFF;
        FontRenderer fr = mc.fontRenderer;
        int ty = y + (height - 8) / 2;
        if (leftAligned) {
            fr.drawStringWithShadow(displayString, x + 8, ty, tc);
            if (subtitle != null) {
                fr.drawStringWithShadow(subtitle, x + width - 8 - fr.getStringWidth(subtitle), ty, 0xFF8FA3B8);
            }
        } else {
            drawCenteredString(fr, displayString, x + width / 2, ty, tc);
        }
    }
}

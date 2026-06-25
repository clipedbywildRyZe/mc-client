package de.mcclient.gui;

import de.mcclient.McClient;
import de.mcclient.config.ConfigManager;
import de.mcclient.config.ShaderConfig;
import de.mcclient.modules.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.*;

public class ClientScreen extends Screen {

    // Layout constants
    private static final int SIDEBAR_W = 160;
    private static final int HEADER_H = 36;
    private static final int WINDOW_W = 680;
    private static final int WINDOW_H = 420;

    // Colors - pink/blue dark theme
    private static final int BG          = 0xFF0D0D12;
    private static final int PANEL       = 0xFF13131A;
    private static final int CARD        = 0xFF1A1A24;
    private static final int CARD_HOV    = 0xFF22222F;
    private static final int CARD_ON     = 0xFF1E1428;
    private static final int BORDER      = 0xFF252530;
    private static final int BORDER_PNK  = 0xFF6B2FA0;
    private static final int ACCENT_PNK  = 0xFFC850FF;
    private static final int ACCENT_BLU  = 0xFF508CFF;
    private static final int TEXT_PRI    = 0xFFDDDDDD;
    private static final int TEXT_SEC    = 0xFF888899;
    private static final int TEXT_MUT    = 0xFF555566;
    private static final int TOGGLE_ON   = 0xFFA040D0;
    private static final int TOGGLE_OFF  = 0xFF333344;
    private static final int SLIDER_FILL = 0xFF7040C0;
    private static final int SHADER_BG   = 0xFF0F1520;
    private static final int SHADER_BOR  = 0xFF1C3060;

    // Nav categories
    private static final String[] NAV = {"Alle", "Combat", "Movement", "Render", "Utility", "Shader"};
    private String selectedNav = "Alle";
    private String selectedGroup = "Alle";

    // Hover/scroll
    private int scrollOffset = 0;
    private int hoveredModIdx = -1;

    // Shader config
    private final ShaderConfig shaderConfig = new ShaderConfig();

    // Group creation
    private boolean creatingGroup = false;
    private String newGroupName = "";

    // Window position
    private int wx, wy;

    public ClientScreen() {
        super(Text.literal("McClient"));
    }

    @Override
    protected void init() {
        wx = (width - WINDOW_W) / 2;
        wy = (height - WINDOW_H) / 2;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx, mx, my, delta);

        // Background overlay
        ctx.fill(0, 0, width, height, 0x88000000);

        // Main window background
        drawRoundRect(ctx, wx, wy, WINDOW_W, WINDOW_H, BG);

        // Subtle pink glow top-left
        ctx.fill(wx, wy, wx + 300, wy + 2, 0x44C850FF);
        ctx.fill(wx + WINDOW_W - 200, wy, wx + WINDOW_W, wy + 2, 0x44508CFF);

        // Header
        drawHeader(ctx, mx, my);

        // Sidebar
        drawSidebar(ctx, mx, my);

        // Content divider
        ctx.fill(wx + SIDEBAR_W, wy + HEADER_H, wx + SIDEBAR_W + 1, wy + WINDOW_H, BORDER);

        // Content area
        if (selectedNav.equals("Shader")) {
            drawShaderPanel(ctx, mx, my);
        } else {
            drawModulePanel(ctx, mx, my);
        }

        super.render(ctx, mx, my, delta);
    }

    private void drawHeader(DrawContext ctx, int mx, int my) {
        int hx = wx, hy = wy;

        // Header bar
        ctx.fill(hx, hy, hx + WINDOW_W, hy + HEADER_H, PANEL);
        ctx.fill(hx, hy + HEADER_H - 1, hx + WINDOW_W, hy + HEADER_H, BORDER);

        // Logo gradient text
        textRenderer.draw("Mc", hx + 14, hy + 11, ACCENT_PNK, false,
                ctx.getMatrices().peek().getPositionMatrix(), ctx.getVertexConsumers(), net.minecraft.client.font.TextRenderer.TextLayerType.NORMAL, 0, 15728880);
        textRenderer.draw("Client", hx + 14 + textRenderer.getWidth("Mc"), hy + 11, ACCENT_BLU, false,
                ctx.getMatrices().peek().getPositionMatrix(), ctx.getVertexConsumers(), net.minecraft.client.font.TextRenderer.TextLayerType.NORMAL, 0, 15728880);

        // Version badge
        String ver = "v1.0";
        int bw = textRenderer.getWidth(ver) + 10;
        ctx.fill(hx + 80, hy + 9, hx + 80 + bw, hy + 25, 0x33C850FF);
        ctx.drawBorder(hx + 80, hy + 9, bw, 16, 0x55C850FF);
        ctx.drawTextWithShadow(textRenderer, ver, hx + 85, hy + 13, ACCENT_PNK);

        // Keybind hint
        String hint = "RShift";
        ctx.drawTextWithShadow(textRenderer, hint, hx + WINDOW_W - textRenderer.getWidth(hint) - 40, hy + 13, TEXT_MUT);

        // Close button
        int cx = hx + WINDOW_W - 22, cy = hy + 10;
        boolean hov = mx >= cx && mx <= cx + 14 && my >= cy && my <= cy + 14;
        ctx.fill(cx, cy, cx + 14, cy + 14, hov ? 0x88FF4444 : 0x44FF4444);
        ctx.drawCenteredTextWithShadow(textRenderer, "✕", cx + 7, cy + 3, hov ? 0xFFFF6666 : TEXT_SEC);
    }

    private void drawSidebar(DrawContext ctx, int mx, int my) {
        int sx = wx, sy = wy + HEADER_H;
        ctx.fill(sx, sy, sx + SIDEBAR_W, sy + WINDOW_H - HEADER_H, PANEL);

        int y = sy + 10;

        // Module categories label
        drawSmallLabel(ctx, sx + 10, y, "MODULE");
        y += 14;

        for (String nav : NAV) {
            boolean active = nav.equals(selectedNav);
            boolean hov = mx >= sx + 6 && mx <= sx + SIDEBAR_W - 6 && my >= y && my <= y + 20;

            if (active) {
                ctx.fill(sx + 6, y, sx + SIDEBAR_W - 6, y + 20, 0x22C850FF);
                ctx.fill(sx + 6, y, sx + 7, y + 20, ACCENT_PNK);
            } else if (hov) {
                ctx.fill(sx + 6, y, sx + SIDEBAR_W - 6, y + 20, 0x11FFFFFF);
            }

            int dotColor = active ? ACCENT_PNK : TEXT_MUT;
            ctx.fill(sx + 13, y + 8, sx + 17, y + 12, dotColor);
            ctx.drawTextWithShadow(textRenderer, nav, sx + 22, y + 6, active ? ACCENT_PNK : (hov ? TEXT_PRI : TEXT_SEC));
            y += 22;
        }

        y += 6;
        ctx.fill(sx + 10, y, sx + SIDEBAR_W - 10, y + 1, BORDER);
        y += 8;

        // Groups label + create button
        drawSmallLabel(ctx, sx + 10, y, "GRUPPEN");
        y += 14;

        ConfigManager cm = McClient.getInstance().getConfigManager();
        for (String group : cm.getGroups().keySet()) {
            boolean active = group.equals(selectedGroup);
            boolean hov = mx >= sx + 6 && mx <= sx + SIDEBAR_W - 6 && my >= y && my <= y + 20;

            if (active) {
                ctx.fill(sx + 6, y, sx + SIDEBAR_W - 6, y + 20, 0x22508CFF);
                ctx.fill(sx + 6, y, sx + 7, y + 20, ACCENT_BLU);
            } else if (hov) {
                ctx.fill(sx + 6, y, sx + SIDEBAR_W - 6, y + 20, 0x11FFFFFF);
            }

            ctx.fill(sx + 13, y + 8, sx + 17, y + 12, active ? ACCENT_BLU : TEXT_MUT);
            ctx.drawTextWithShadow(textRenderer, group, sx + 22, y + 6, active ? ACCENT_BLU : (hov ? TEXT_PRI : TEXT_SEC));
            y += 22;
        }

        // New group button
        boolean hovNew = mx >= sx + 6 && mx <= sx + SIDEBAR_W - 6 && my >= y && my <= y + 20;
        ctx.fill(sx + 6, y, sx + SIDEBAR_W - 6, y + 20, hovNew ? 0x11FFFFFF : 0);
        ctx.drawTextWithShadow(textRenderer, "+ Gruppe erstellen", sx + 13, y + 6, hovNew ? TEXT_PRI : TEXT_MUT);
    }

    private void drawModulePanel(DrawContext ctx, int mx, int my) {
        int px = wx + SIDEBAR_W + 12;
        int py = wy + HEADER_H + 10;
        int pw = WINDOW_W - SIDEBAR_W - 24;

        // Group chips row
        int chipX = px;
        String[] chipGroups = {"Alle"};
        List<String> allChips = new ArrayList<>();
        allChips.add("Alle");
        allChips.addAll(McClient.getInstance().getConfigManager().getGroups().keySet());

        for (String chip : allChips) {
            boolean active = chip.equals(selectedGroup);
            int cw = textRenderer.getWidth(chip) + 14;
            ctx.fill(chipX, py, chipX + cw, py + 18, active ? 0x33508CFF : 0x11FFFFFF);
            ctx.drawBorder(chipX, py, cw, 18, active ? 0x88508CFF : BORDER);
            ctx.drawTextWithShadow(textRenderer, chip, chipX + 7, py + 5, active ? ACCENT_BLU : TEXT_SEC);
            chipX += cw + 6;
        }
        py += 26;

        // Section title
        ctx.drawTextWithShadow(textRenderer, "Module", px, py, TEXT_PRI);
        py += 14;

        // Get filtered modules
        List<Module> mods = getFilteredModules();
        int cols = 2;
        int cardW = (pw - 8) / cols;
        int cardH = 44;
        int gap = 8;

        hoveredModIdx = -1;
        for (int i = 0; i < mods.size(); i++) {
            Module mod = mods.get(i);
            int col = i % cols;
            int row = i / cols;
            int cx2 = px + col * (cardW + gap);
            int cy2 = py + row * (cardH + gap) - scrollOffset;

            if (cy2 + cardH < wy + HEADER_H || cy2 > wy + WINDOW_H) continue;

            boolean hov = mx >= cx2 && mx <= cx2 + cardW && my >= cy2 && my <= cy2 + cardH;
            if (hov) hoveredModIdx = i;

            boolean on = mod.isEnabled();
            int bgColor = on ? CARD_ON : (hov ? CARD_HOV : CARD);
            int borderColor = on ? BORDER_PNK : (hov ? 0xFF3A3A50 : BORDER);

            ctx.fill(cx2, cy2, cx2 + cardW, cy2 + cardH, bgColor);
            ctx.drawBorder(cx2, cy2, cardW, cardH, borderColor);

            if (on) {
                ctx.fill(cx2, cy2, cx2 + 3, cy2 + cardH, ACCENT_PNK);
            }

            // Module name
            ctx.drawTextWithShadow(textRenderer, mod.getName(), cx2 + 10, cy2 + 8, on ? TEXT_PRI : TEXT_SEC);

            // Description
            String desc = mod.getDescription();
            if (textRenderer.getWidth(desc) > cardW - 50) {
                desc = textRenderer.trimToWidth(desc, cardW - 52) + "...";
            }
            ctx.drawTextWithShadow(textRenderer, desc, cx2 + 10, cy2 + 20, TEXT_MUT);

            // Toggle pill
            drawToggle(ctx, cx2 + cardW - 36, cy2 + 14, on);
        }
    }

    private void drawShaderPanel(DrawContext ctx, int mx, int my) {
        int px = wx + SIDEBAR_W + 16;
        int py = wy + HEADER_H + 14;
        int pw = WINDOW_W - SIDEBAR_W - 32;

        ctx.drawTextWithShadow(textRenderer, "Mellow Shader Einstellungen", px, py, TEXT_PRI);
        py += 20;

        // Enable toggle
        boolean shEn = shaderConfig.isEnabled();
        ctx.drawTextWithShadow(textRenderer, "Shader aktiv", px, py + 4, TEXT_SEC);
        drawToggle(ctx, px + pw - 34, py, shEn);
        py += 28;

        ctx.fill(px, py, px + pw, py + 1, BORDER);
        py += 10;

        // Shader sliders
        String[][] sliders = {
            {"Helligkeit", String.valueOf((int) shaderConfig.getBrightness())},
            {"Schatten",   String.valueOf((int) shaderConfig.getShadow())},
            {"Bloom",      String.valueOf((int) shaderConfig.getBloom())},
            {"Sättigung",  String.valueOf((int) shaderConfig.getSaturation())},
            {"Kontrast",   String.valueOf((int) shaderConfig.getContrast())},
        };

        for (String[] sl : sliders) {
            float val = getShaderVal(sl[0]);
            drawSliderRow(ctx, mx, my, px, py, pw, sl[0], val);
            py += 34;
        }

        // Info box
        py += 4;
        ctx.fill(px, py, px + pw, py + 36, SHADER_BG);
        ctx.drawBorder(px, py, pw, 36, SHADER_BOR);
        ctx.drawTextWithShadow(textRenderer, "Mellow Shader wird via Iris/Sodium unterstützt.", px + 10, py + 8, TEXT_SEC);
        ctx.drawTextWithShadow(textRenderer, "Stelle sicher, dass Iris Shaders installiert ist.", px + 10, py + 20, TEXT_MUT);
    }

    private void drawSliderRow(DrawContext ctx, int mx, int my, int x, int y, int w, String label, float value) {
        int labelW = 80;
        int valW = 28;
        int trackX = x + labelW + 8;
        int trackW = w - labelW - valW - 16;
        int trackY = y + 11;

        ctx.drawTextWithShadow(textRenderer, label, x, y + 7, TEXT_SEC);

        // Track background
        ctx.fill(trackX, trackY, trackX + trackW, trackY + 4, 0xFF222233);
        // Fill
        int fillW = (int) (trackW * (value / 100f));
        ctx.fill(trackX, trackY, trackX + fillW, trackY + 4, SLIDER_FILL);
        // Thumb
        int thumbX = trackX + fillW - 3;
        ctx.fill(thumbX, trackY - 3, thumbX + 6, trackY + 7, ACCENT_PNK);

        // Value
        ctx.drawTextWithShadow(textRenderer, (int) value + "%", trackX + trackW + 6, y + 7, TEXT_SEC);
    }

    private void drawToggle(DrawContext ctx, int x, int y, boolean on) {
        int tw = 28, th = 14;
        ctx.fill(x, y, x + tw, y + th, on ? TOGGLE_ON : TOGGLE_OFF);
        ctx.drawBorder(x, y, tw, th, on ? ACCENT_PNK : BORDER);
        int knobX = on ? x + tw - 12 : x + 2;
        ctx.fill(knobX, y + 2, knobX + 10, y + 12, 0xFFFFFFFF);
    }

    private void drawSmallLabel(DrawContext ctx, int x, int y, String text) {
        ctx.drawTextWithShadow(textRenderer, text, x, y, TEXT_MUT);
    }

    private void drawRoundRect(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + h, color);
    }

    private float getShaderVal(String label) {
        return switch (label) {
            case "Helligkeit" -> shaderConfig.getBrightness();
            case "Schatten"   -> shaderConfig.getShadow();
            case "Bloom"      -> shaderConfig.getBloom();
            case "Sättigung"  -> shaderConfig.getSaturation();
            case "Kontrast"   -> shaderConfig.getContrast();
            default -> 50f;
        };
    }

    private List<Module> getFilteredModules() {
        var all = McClient.getInstance().getModuleManager().getModules();
        List<Module> result = new ArrayList<>();
        ConfigManager cm = McClient.getInstance().getConfigManager();

        for (Module m : all) {
            if (!selectedNav.equals("Alle") && !m.getCategory().displayName.equals(selectedNav)) continue;
            if (!selectedGroup.equals("Alle")) {
                List<String> grp = cm.getGroups().get(selectedGroup);
                if (grp == null || !grp.contains(m.getName())) continue;
            }
            result.add(m);
        }
        return result;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        int imx = (int) mx, imy = (int) my;

        // Close button
        int cx = wx + WINDOW_W - 22, cy = wy + 10;
        if (imx >= cx && imx <= cx + 14 && imy >= cy && imy <= cy + 14) {
            close(); return true;
        }

        // Sidebar nav
        int sx = wx, sy = wy + HEADER_H + 24;
        for (int i = 0; i < NAV.length; i++) {
            int ny = sy + i * 22;
            if (imx >= sx + 6 && imx <= sx + SIDEBAR_W - 6 && imy >= ny && imy <= ny + 20) {
                selectedNav = NAV[i];
                scrollOffset = 0;
                return true;
            }
        }

        // Group chips
        int chipX = wx + SIDEBAR_W + 12;
        int chipY = wy + HEADER_H + 10;
        List<String> allChips = new ArrayList<>();
        allChips.add("Alle");
        allChips.addAll(McClient.getInstance().getConfigManager().getGroups().keySet());
        for (String chip : allChips) {
            int cw = textRenderer.getWidth(chip) + 14;
            if (imx >= chipX && imx <= chipX + cw && imy >= chipY && imy <= chipY + 18) {
                selectedGroup = chip;
                if (!chip.equals("Alle")) McClient.getInstance().getConfigManager().applyGroup(chip);
                return true;
            }
            chipX += cw + 6;
        }

        // Module card clicks
        if (!selectedNav.equals("Shader")) {
            List<Module> mods = getFilteredModules();
            int px = wx + SIDEBAR_W + 12;
            int py = wy + HEADER_H + 54;
            int pw = WINDOW_W - SIDEBAR_W - 24;
            int cols = 2;
            int cardW = (pw - 8) / cols;
            int cardH = 44;
            int gap = 8;

            for (int i = 0; i < mods.size(); i++) {
                int col = i % cols, row = i / cols;
                int cx2 = px + col * (cardW + gap);
                int cy2 = py + row * (cardH + gap) - scrollOffset;
                if (imx >= cx2 && imx <= cx2 + cardW && imy >= cy2 && imy <= cy2 + cardH) {
                    mods.get(i).toggle();
                    return true;
                }
            }
        }

        // Shader toggle
        if (selectedNav.equals("Shader")) {
            int px = wx + SIDEBAR_W + 16;
            int py = wy + HEADER_H + 34;
            int pw = WINDOW_W - SIDEBAR_W - 32;
            int tx = px + pw - 34;
            if (imx >= tx && imx <= tx + 28 && imy >= py && imy <= py + 14) {
                shaderConfig.setEnabled(!shaderConfig.isEnabled());
                return true;
            }
        }

        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double hScroll, double vScroll) {
        scrollOffset = Math.max(0, scrollOffset - (int)(vScroll * 16));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) { close(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
}

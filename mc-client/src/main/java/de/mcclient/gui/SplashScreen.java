package de.mcclient.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class SplashScreen extends Screen {

    private final Screen next;
    private float alpha = 0f;
    private int timer = 0;
    private static final int FADE_IN = 20;
    private static final int HOLD = 50;
    private static final int FADE_OUT = 20;
    private static final int TOTAL = FADE_IN + HOLD + FADE_OUT;

    public SplashScreen(Screen next) {
        super(Text.literal("McClient Splash"));
        this.next = next;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        timer++;

        if (timer <= FADE_IN) {
            alpha = timer / (float) FADE_IN;
        } else if (timer <= FADE_IN + HOLD) {
            alpha = 1f;
        } else {
            alpha = 1f - (timer - FADE_IN - HOLD) / (float) FADE_OUT;
        }

        if (timer >= TOTAL) {
            MinecraftClient.getInstance().setScreen(next);
            return;
        }

        int a = (int)(alpha * 255);

        // Dark base
        ctx.fill(0, 0, width, height, 0xFF0A0A10);

        // Pink glow left
        int pinkA = (int)(alpha * 80);
        ctx.fill(0, 0, width / 2, height, (pinkA << 24) | 0x6010A0);

        // Blue glow right
        int bluA = (int)(alpha * 70);
        ctx.fill(width / 2, 0, width, height, (bluA << 24) | 0x103060);

        // Center glow
        int glowA = (int)(alpha * 120);
        int gx = width / 2 - 150, gy = height / 2 - 100;
        ctx.fill(gx, gy, gx + 300, gy + 200, (glowA << 24) | 0x300850);

        // Logo text: "Mc" pink, "Client" blue
        int textA = (int)(alpha * 255);
        String mc = "Mc";
        String cl = "Client";
        int totalW = (textRenderer.getWidth(mc) + textRenderer.getWidth(cl)) * 3;
        int tx = (width - totalW) / 2;
        int ty = height / 2 - 20;

        // Scale trick using matrices
        ctx.getMatrices().push();
        ctx.getMatrices().scale(3f, 3f, 1f);
        ctx.drawTextWithShadow(textRenderer, mc, tx / 3, ty / 3,
                (textA << 24 | 0xC850FF) & 0xFFFFFF | (textA << 24));
        ctx.drawTextWithShadow(textRenderer, cl, (tx + textRenderer.getWidth(mc) * 3) / 3, ty / 3,
                (textA << 24 | 0x508CFF) & 0xFFFFFF | (textA << 24));
        ctx.getMatrices().pop();

        // Tagline
        String tag = "1.21.1 · Fabric · by McClient Team";
        int tagA = (int)(alpha * 180);
        ctx.drawCenteredTextWithShadow(textRenderer, tag, width / 2, height / 2 + 30,
                (tagA << 24) | 0x888899);

        // Loading bar
        int barW = 200, barH = 3;
        int bx = (width - barW) / 2, by = height / 2 + 55;
        ctx.fill(bx, by, bx + barW, by + barH, 0x33FFFFFF);
        int fill = (int)(barW * Math.min(1f, timer / (float)(FADE_IN + HOLD)));
        ctx.fill(bx, by, bx + fill, by + barH,
                (a << 24) | 0xC850FF);

        super.render(ctx, mx, my, delta);
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}

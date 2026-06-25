package de.mcclient.mixin;

import de.mcclient.gui.SplashScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {

    private static boolean splashShown = false;
    private float overlayAlpha = 0f;
    private int tick = 0;

    @Inject(method = "init", at = @At("HEAD"))
    private void onInit(CallbackInfo ci) {
        if (!splashShown) {
            splashShown = true;
            MinecraftClient.getInstance().setScreen(
                    new SplashScreen(MinecraftClient.getInstance().currentScreen)
            );
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(DrawContext ctx, int mx, int my, float delta, CallbackInfo ci) {
        tick++;
        overlayAlpha = Math.min(1f, tick / 30f) * 0.15f;

        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        // Subtle pink/blue gradient overlay on title screen
        int pinkA = (int)(overlayAlpha * 255);
        ctx.fill(0, 0, w / 2, h / 3, (pinkA << 24) | 0x6010A0);
        ctx.fill(w / 2, 0, w, h / 3, (pinkA << 24) | 0x103060);

        // McClient watermark bottom right
        int wmA = (int)(overlayAlpha * 5 * 255);
        wmA = Math.min(180, wmA);
        String wm = "McClient v1.0";
        ctx.drawTextWithShadow(
                MinecraftClient.getInstance().textRenderer,
                wm,
                w - MinecraftClient.getInstance().textRenderer.getWidth(wm) - 4,
                h - 12,
                (wmA << 24) | 0xC850FF
        );
    }
}

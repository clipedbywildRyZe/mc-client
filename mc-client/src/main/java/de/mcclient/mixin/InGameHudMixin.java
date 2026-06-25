package de.mcclient.mixin;

import de.mcclient.McClient;
import de.mcclient.modules.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(InGameHud.class)
public class InGameHudMixin {

    private static final int PINK  = 0xFFCC66FF;
    private static final int BLUE  = 0xFF66AAFF;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY  = 0xFF888888;
    private static final int GREEN = 0xFF55FF55;

    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(DrawContext ctx, float tickDelta, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        if (McClient.getInstance() == null) return;

        var mm = McClient.getInstance().getModuleManager();

        // ── Coordinates ─────────────────────────────────────────────────────
        if (isOn(mm, "Coordinates")) {
            int x = (int) mc.player.getX();
            int y = (int) mc.player.getY();
            int z = (int) mc.player.getZ();
            Direction facing = mc.player.getHorizontalFacing();
            String biome = mc.world.getBiome(mc.player.getBlockPos()).getKey()
                    .map(k -> k.getValue().getPath()).orElse("?");

            ctx.drawTextWithShadow(mc.textRenderer, "X: " + x, 4, 4, PINK);
            ctx.drawTextWithShadow(mc.textRenderer, "Y: " + y, 4, 14, PINK);
            ctx.drawTextWithShadow(mc.textRenderer, "Z: " + z, 4, 24, PINK);
            ctx.drawTextWithShadow(mc.textRenderer, facing.getName().toUpperCase(), 4, 34, BLUE);
            ctx.drawTextWithShadow(mc.textRenderer, biome, 4, 44, GRAY);
        }

        // ── FPS Counter ──────────────────────────────────────────────────────
        if (isOn(mm, "FpsCounter")) {
            String fps = MinecraftClient.getInstance().fpsDebugString
                    .split(" ")[0] + " FPS";
            ctx.drawTextWithShadow(mc.textRenderer, fps, 4, isOn(mm, "Coordinates") ? 56 : 4, BLUE);
        }

        // ── Compass ──────────────────────────────────────────────────────────
        if (isOn(mm, "CompassHud")) {
            float yaw = mc.player.getYaw() % 360;
            if (yaw < 0) yaw += 360;
            String[] dirs = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
            int idx = (int)((yaw + 22.5f) / 45f) % 8;
            String dir = dirs[idx];
            int sw = ctx.getScaledWindowWidth();
            ctx.drawCenteredTextWithShadow(mc.textRenderer, "◆ " + dir + " ◆", sw / 2, 4, BLUE);
        }

        // ── Armor HUD ────────────────────────────────────────────────────────
        if (isOn(mm, "ArmorHud")) {
            int sw = ctx.getScaledWindowWidth();
            int sh = ctx.getScaledWindowHeight();
            List<ItemStack> armor = List.of(
                    mc.player.getInventory().getArmorStack(3),
                    mc.player.getInventory().getArmorStack(2),
                    mc.player.getInventory().getArmorStack(1),
                    mc.player.getInventory().getArmorStack(0)
            );
            int ax = 4, ay = sh - 80;
            for (ItemStack stack : armor) {
                if (!stack.isEmpty()) {
                    ctx.drawItem(stack, ax, ay);
                    int dur = stack.getMaxDamage() - stack.getDamage();
                    int maxDur = stack.getMaxDamage();
                    int color = dur < maxDur / 4 ? 0xFFFF4444 : (dur < maxDur / 2 ? 0xFFFFAA00 : GREEN);
                    ctx.drawTextWithShadow(mc.textRenderer, dur + "", ax + 18, ay + 4, color);
                    ay += 18;
                }
            }
        }

        // ── Keystrokes ───────────────────────────────────────────────────────
        if (isOn(mm, "Keystrokes")) {
            int sw = ctx.getScaledWindowWidth();
            int sh = ctx.getScaledWindowHeight();
            int kx = sw - 62, ky = sh - 70;
            boolean w = mc.options.forwardKey.isPressed();
            boolean a = mc.options.leftKey.isPressed();
            boolean s = mc.options.backKey.isPressed();
            boolean d = mc.options.rightKey.isPressed();
            boolean space = mc.options.jumpKey.isPressed();
            boolean lmb = mc.options.attackKey.isPressed();
            boolean rmb = mc.options.useKey.isPressed();

            drawKey(ctx, mc, kx + 19, ky,      "W",     w);
            drawKey(ctx, mc, kx,      ky + 19, "A",     a);
            drawKey(ctx, mc, kx + 19, ky + 19, "S",     s);
            drawKey(ctx, mc, kx + 38, ky + 19, "D",     d);
            drawKey(ctx, mc, kx,      ky + 38, "LMB", lmb);
            drawKey(ctx, mc, kx + 38, ky + 38, "RMB", rmb);
        }
    }

    private void drawKey(DrawContext ctx, MinecraftClient mc, int x, int y, String label, boolean pressed) {
        int bg = pressed ? 0xAAC850FF : 0x88111122;
        int border = pressed ? 0xFFC850FF : 0xFF333344;
        int text = pressed ? WHITE : GRAY;
        ctx.fill(x, y, x + 18, y + 18, bg);
        ctx.drawBorder(x, y, 18, 18, border);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, label.length() > 1 ? label.substring(0, 1) : label, x + 9, y + 5, text);
    }

    private boolean isOn(de.mcclient.modules.ModuleManager mm, String name) {
        Module m = mm.getByName(name);
        return m != null && m.isEnabled();
    }
}

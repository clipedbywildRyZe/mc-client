package de.mcclient.event;

import net.minecraft.client.util.math.MatrixStack;

/** Fired every client tick */
public class TickEvent {}

/** Fired during HUD rendering */
public class RenderHudEvent {
    public final MatrixStack matrices;
    public final float tickDelta;
    public RenderHudEvent(MatrixStack matrices, float tickDelta) {
        this.matrices = matrices;
        this.tickDelta = tickDelta;
    }
}

/** Fired when the player moves */
public class PlayerMoveEvent {
    public double x, y, z;
    public PlayerMoveEvent(double x, double y, double z) {
        this.x = x; this.y = y; this.z = z;
    }
}

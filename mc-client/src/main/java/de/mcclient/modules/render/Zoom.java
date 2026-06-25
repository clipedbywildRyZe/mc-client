package de.mcclient.modules.render;

import de.mcclient.modules.Module;

public class Zoom extends Module {

    public static boolean isZooming = false;
    public static float zoomFov = 15.0f;

    public Zoom() {
        super("Zoom", "C zum Zoomen wie Optifine", Category.RENDER);
    }

    // FOV is applied in GameRendererMixin
}

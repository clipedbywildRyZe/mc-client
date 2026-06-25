package de.mcclient.modules.render;

import de.mcclient.modules.Module;

public class Fullbright extends Module {

    private static final float FULLBRIGHT_GAMMA = 100.0f;
    private float originalGamma = 1.0f;

    public Fullbright() {
        super("Fullbright", "Maximale Helligkeit – kein Torch nötig", Category.RENDER);
    }

    @Override
    public void onEnable() {
        if (mc.options != null) {
            originalGamma = (float) mc.options.getGamma().getValue();
            mc.options.getGamma().setValue((double) FULLBRIGHT_GAMMA);
        }
    }

    @Override
    public void onDisable() {
        if (mc.options != null) {
            mc.options.getGamma().setValue((double) originalGamma);
        }
    }
}

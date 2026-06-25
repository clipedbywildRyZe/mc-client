package de.mcclient.modules.render;

import de.mcclient.modules.Module;

public class CoordinatesHud extends Module {
    public CoordinatesHud() {
        super("Coordinates", "Zeigt XYZ, Richtung und Biom im HUD", Category.RENDER);
    }
    // Rendered in InGameHudMixin
}

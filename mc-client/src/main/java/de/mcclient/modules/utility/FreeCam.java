package de.mcclient.modules.utility;

import de.mcclient.modules.Module;

public class FreeCam extends Module {
    public FreeCam() {
        super("FreeCam", "Kamera frei bewegen ohne den Spieler zu bewegen", Category.UTILITY);
    }
    // Handled via ClientPlayerEntityMixin
}

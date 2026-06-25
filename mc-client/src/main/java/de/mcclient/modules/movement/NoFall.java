package de.mcclient.modules.movement;

import de.mcclient.modules.Module;

public class NoFall extends Module {

    public NoFall() {
        super("NoFall", "Verhindert Fallschaden durch Sneaken kurz vor dem Aufprall", Category.MOVEMENT);
    }

    // Handled via ClientPlayerEntityMixin
}

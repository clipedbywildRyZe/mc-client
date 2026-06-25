package de.mcclient.modules.utility;

import de.mcclient.modules.Module;

public class AutoRespawn extends Module {
    public AutoRespawn() {
        super("AutoRespawn", "Respawnt automatisch nach dem Tod", Category.UTILITY);
    }
    // Handled via ClientPlayerEntityMixin
}

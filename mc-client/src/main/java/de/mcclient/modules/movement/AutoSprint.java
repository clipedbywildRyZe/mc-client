package de.mcclient.modules.movement;

import de.mcclient.modules.Module;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class AutoSprint extends Module {

    public AutoSprint() {
        super("AutoSprint", "Sprintet automatisch vorwärts", Category.MOVEMENT);
    }

    @Override
    public void onEnable() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled()) return;
            if (client.player == null) return;
            if (client.player.forwardSpeed > 0) {
                client.player.setSprinting(true);
            }
        });
    }
}

package de.mcclient.modules;

import de.mcclient.modules.combat.KillAura;
import de.mcclient.modules.movement.AutoSprint;
import de.mcclient.modules.movement.NoFall;
import de.mcclient.modules.render.*;
import de.mcclient.modules.utility.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {

    private final List<Module> modules = new ArrayList<>();

    public void registerAll() {
        // Movement
        register(new AutoSprint());
        register(new NoFall());

        // Render
        register(new Fullbright());
        register(new Zoom());
        register(new CoordinatesHud());
        register(new Keystrokes());
        register(new ArmorHud());
        register(new FpsCounter());
        register(new CompassHud());

        // Utility
        register(new AutoTotem());
        register(new FreeCam());
        register(new NoHurtCam());
        register(new ChatNotifications());
        register(new AutoRespawn());

        // Combat
        register(new KillAura());
    }

    public void register(Module module) {
        modules.add(module);
    }

    public List<Module> getModules() {
        return modules;
    }

    public List<Module> getByCategory(Module.Category category) {
        return modules.stream()
                .filter(m -> m.getCategory() == category)
                .collect(Collectors.toList());
    }

    public Module getByName(String name) {
        return modules.stream()
                .filter(m -> m.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public void tickAll() {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onTick();
            }
        }
    }
}

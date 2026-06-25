package de.mcclient;

import de.mcclient.config.ConfigManager;
import de.mcclient.event.EventBus;
import de.mcclient.gui.KeybindHandler;
import de.mcclient.modules.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public class McClient implements ClientModInitializer {

    public static final String MOD_ID = "mcclient";
    public static final String MOD_NAME = "McClient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    private static McClient instance;

    private EventBus eventBus;
    private ModuleManager moduleManager;
    private ConfigManager configManager;

    @Override
    public void onInitializeClient() {
        instance = this;
        LOGGER.info("Initializing McClient...");

        this.eventBus = new EventBus();
        this.configManager = new ConfigManager();
        this.moduleManager = new ModuleManager();

        this.moduleManager.registerAll();
        this.configManager.load();
        KeybindHandler.register();

        LOGGER.info("McClient loaded successfully! {} modules registered.",
                moduleManager.getModules().size());
    }

    public static McClient getInstance() { return instance; }
    public EventBus getEventBus() { return eventBus; }
    public ModuleManager getModuleManager() { return moduleManager; }
    public ConfigManager getConfigManager() { return configManager; }
}

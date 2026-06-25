package de.mcclient.config;

import com.google.gson.*;
import de.mcclient.McClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.*;

public class ConfigManager {

    private static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir().resolve("mcclient");
    private static final Path CONFIG_FILE = CONFIG_DIR.resolve("config.json");

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // Groups: name -> list of module names
    private Map<String, List<String>> groups = new LinkedHashMap<>();
    // Active group
    private String activeGroup = "Alle";

    public ConfigManager() {
        // Default groups
        groups.put("Survival", new ArrayList<>(List.of("AutoSprint", "Fullbright", "Coordinates", "ArmorHud", "AutoTotem", "NoFall")));
        groups.put("Server", new ArrayList<>(List.of("AutoSprint", "Coordinates", "FpsCounter", "NoHurtCam", "Zoom")));
        groups.put("Vanilla", new ArrayList<>(List.of("Coordinates", "FpsCounter", "CompassHud")));
    }

    public void load() {
        try {
            Files.createDirectories(CONFIG_DIR);
            if (!Files.exists(CONFIG_FILE)) { save(); return; }

            JsonObject root = GSON.fromJson(Files.readString(CONFIG_FILE), JsonObject.class);

            // Load module states
            if (root.has("modules")) {
                JsonObject mods = root.getAsJsonObject("modules");
                McClient.getInstance().getModuleManager().getModules().forEach(m -> {
                    if (mods.has(m.getName())) {
                        JsonObject data = mods.getAsJsonObject(m.getName());
                        boolean en = data.has("enabled") && data.get("enabled").getAsBoolean();
                        if (en != m.isEnabled()) m.toggle();
                        if (data.has("keybind")) m.setKeybind(data.get("keybind").getAsString());
                    }
                });
            }

            // Load groups
            if (root.has("groups")) {
                groups.clear();
                root.getAsJsonObject("groups").entrySet().forEach(e -> {
                    List<String> list = new ArrayList<>();
                    e.getValue().getAsJsonArray().forEach(el -> list.add(el.getAsString()));
                    groups.put(e.getKey(), list);
                });
            }

            if (root.has("activeGroup")) activeGroup = root.get("activeGroup").getAsString();

        } catch (Exception e) {
            McClient.LOGGER.error("Config load failed", e);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_DIR);
            ConfigManager cm = McClient.getInstance().getConfigManager();

            JsonObject root = new JsonObject();
            JsonObject mods = new JsonObject();
            McClient.getInstance().getModuleManager().getModules().forEach(m -> {
                JsonObject data = new JsonObject();
                data.addProperty("enabled", m.isEnabled());
                data.addProperty("keybind", m.getKeybind());
                mods.add(m.getName(), data);
            });
            root.add("modules", mods);

            JsonObject grps = new JsonObject();
            cm.groups.forEach((name, list) -> {
                JsonArray arr = new JsonArray();
                list.forEach(arr::add);
                grps.add(name, arr);
            });
            root.add("groups", grps);
            root.addProperty("activeGroup", cm.activeGroup);

            Files.writeString(CONFIG_FILE, GSON.toJson(root));
        } catch (Exception e) {
            McClient.LOGGER.error("Config save failed", e);
        }
    }

    public Map<String, List<String>> getGroups() { return groups; }
    public String getActiveGroup() { return activeGroup; }
    public void setActiveGroup(String g) { this.activeGroup = g; }

    public void createGroup(String name) {
        groups.putIfAbsent(name, new ArrayList<>());
        save();
    }

    public void addModuleToGroup(String group, String moduleName) {
        groups.computeIfAbsent(group, k -> new ArrayList<>()).add(moduleName);
        save();
    }

    public void removeModuleFromGroup(String group, String moduleName) {
        if (groups.containsKey(group)) groups.get(group).remove(moduleName);
        save();
    }

    public void applyGroup(String groupName) {
        if (!groups.containsKey(groupName)) return;
        List<String> enabled = groups.get(groupName);
        McClient.getInstance().getModuleManager().getModules().forEach(m -> {
            boolean shouldEnable = enabled.contains(m.getName());
            if (m.isEnabled() != shouldEnable) m.toggle();
        });
        activeGroup = groupName;
        save();
    }
}

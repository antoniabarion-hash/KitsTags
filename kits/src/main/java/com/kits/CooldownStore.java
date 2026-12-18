package com.kits;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public final class CooldownStore {
    private final JavaPlugin plugin;
    private final File file;
    private final YamlConfiguration y;

    public CooldownStore(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.getDataFolder().mkdirs();
        this.file = new File(plugin.getDataFolder(), "data.yml");
        this.y = YamlConfiguration.loadConfiguration(file);
    }

    public long getLast(UUID id, String kit) { return y.getLong("last." + id + "." + kit, 0L); }

    public void setLast(UUID id, String kit, long time) {
        y.set("last." + id + "." + kit, time);
        try { y.save(file); }
        catch (IOException e) { plugin.getLogger().severe("Falha ao salvar data.yml: " + e.getMessage()); }
    }
}

package com.kits;

import com.tagg.api.TaggApi;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class KitsPlugin extends JavaPlugin {

    private KitGui gui;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        RegisteredServiceProvider<TaggApi> rsp = getServer().getServicesManager().getRegistration(TaggApi.class);
        if (rsp == null) {
            getLogger().severe("Plugin Tagg não encontrado! Desativando.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        long cooldownMs = (long) (getConfig().getDouble("cooldown-hours", 48) * 3600_000L);
        gui = new KitGui(this, rsp.getProvider(), new CooldownStore(this), Kits.create(), cooldownMs);
        getServer().getPluginManager().registerEvents(gui, this);
        getServer().getScheduler().runTaskTimer(this, gui::refreshAll, 20L, 20L);

        PluginCommand cmd = getCommand("kits");
        if (cmd != null) {
            cmd.setExecutor((sender, command, label, args) -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage(Component.text("Apenas jogadores.", NamedTextColor.RED));
                    return true;
                }
                gui.openMenu(p);
                return true;
            });
        }
    }
}

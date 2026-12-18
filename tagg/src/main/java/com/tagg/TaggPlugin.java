package com.tagg;

import com.tagg.api.TaggApi;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public final class TaggPlugin extends JavaPlugin {

    private TagManager manager;

    @Override
    public void onEnable() {
        manager = new TagManager(this);
        manager.load();

        getServer().getServicesManager().register(TaggApi.class, manager, this, ServicePriority.Normal);

        PluginCommand tagg = getCommand("tagg");
        PluginCommand benef = getCommand("beneficio");
        TaggCommand tc = new TaggCommand(manager);
        BeneficioCommand bc = new BeneficioCommand(manager);
        if (tagg != null) { tagg.setExecutor(tc); tagg.setTabCompleter(tc); }
        if (benef != null) { benef.setExecutor(bc); benef.setTabCompleter(bc); }
    }

    @Override
    public void onDisable() {
        if (manager != null) manager.save();
        getServer().getServicesManager().unregisterAll(this);
    }
}

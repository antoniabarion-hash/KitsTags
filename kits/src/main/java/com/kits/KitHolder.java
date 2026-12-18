package com.kits;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public final class KitHolder implements InventoryHolder {
    public final Kit kit; // null = menu principal
    public Inventory inventory;

    public KitHolder(Kit kit) { this.kit = kit; }

    @Override
    public @NotNull Inventory getInventory() { return inventory; }
}

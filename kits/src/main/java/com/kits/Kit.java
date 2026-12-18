package com.kits;

import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class Kit {
    public final String id;
    public final String displayName;
    public final TextColor nameColor;
    public final Material candle;
    public final String tag;
    public final Map<Integer, ItemStack> layout; // slot -> item (no baú duplo)

    public Kit(String id, String displayName, TextColor nameColor, Material candle, String tag,
               Map<Integer, ItemStack> layout) {
        this.id = id;
        this.displayName = displayName;
        this.nameColor = nameColor;
        this.candle = candle;
        this.tag = tag;
        this.layout = new TreeMap<>(layout);
    }

    public List<ItemStack> giveItems() {
        List<ItemStack> l = new ArrayList<>();
        for (ItemStack i : layout.values()) l.add(i.clone());
        return l;
    }
}

package com.kits;

import com.tagg.api.TaggApi;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class KitGui implements Listener {

    private static final int[] MENU_SLOTS = {11, 13, 15};
    private static final int[] CLAIM_SLOTS = {17, 26, 35, 44, 53};

    private final KitsPlugin plugin;
    private final TaggApi api;
    private final CooldownStore store;
    private final List<Kit> kits;
    private final long cooldownMs;

    public KitGui(KitsPlugin plugin, TaggApi api, CooldownStore store, List<Kit> kits, long cooldownMs) {
        this.plugin = plugin;
        this.api = api;
        this.store = store;
        this.kits = kits;
        this.cooldownMs = cooldownMs;
    }

    // ---------- util ----------
    private static Component txt(String s, NamedTextColor c, boolean bold) {
        Component comp = Component.text(s, c).decoration(TextDecoration.ITALIC, false);
        return bold ? comp.decoration(TextDecoration.BOLD, true) : comp.decoration(TextDecoration.BOLD, false);
    }

    private static ItemStack pane(Material m) {
        ItemStack i = new ItemStack(m);
        ItemMeta meta = i.getItemMeta();
        meta.setHideTooltip(true);
        i.setItemMeta(meta);
        return i;
    }

    private long remaining(Player p, Kit k) {
        long last = store.getLast(p.getUniqueId(), k.id);
        if (last <= 0) return 0;
        return Math.max(0, last + cooldownMs - System.currentTimeMillis());
    }

    // ---------- menu ----------
    public void openMenu(Player p) {
        KitHolder h = new KitHolder(null);
        Inventory inv = Bukkit.createInventory(h, 27, Component.text("Kits", NamedTextColor.DARK_GRAY, TextDecoration.BOLD));
        h.inventory = inv;
        for (int s = 0; s < 27; s++) inv.setItem(s, pane(Material.GRAY_STAINED_GLASS_PANE));
        refresh(p, h);
        p.openInventory(inv);
    }

    private ItemStack candleItem(Player p, Kit k) {
        ItemStack i = new ItemStack(k.candle);
        ItemMeta meta = i.getItemMeta();
        meta.displayName(Component.text("KIT " + k.displayName, k.nameColor)
                .decoration(TextDecoration.BOLD, true).decoration(TextDecoration.ITALIC, false));
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        long rem = remaining(p, k);
        if (!api.hasTag(p, k.tag)) {
            lore.add(txt("Bloqueado - requer a tag " + k.displayName, NamedTextColor.RED, false));
        } else if (rem > 0) {
            lore.add(txt("Próximo resgate em " + TimeUtil.format(rem), NamedTextColor.RED, false));
        } else {
            lore.add(txt("Disponível para resgate!", NamedTextColor.GREEN, false));
        }
        lore.add(txt("Clique para abrir", NamedTextColor.GRAY, false));
        meta.lore(lore);
        i.setItemMeta(meta);
        return i;
    }

    // ---------- kit ----------
    public void openKit(Player p, Kit k) {
        KitHolder h = new KitHolder(k);
        Inventory inv = Bukkit.createInventory(h, 54,
                Component.text("Kit " + k.displayName, k.nameColor, TextDecoration.BOLD));
        h.inventory = inv;
        for (int s = 0; s < 9; s++) inv.setItem(s, pane(Material.GRAY_STAINED_GLASS_PANE));
        for (Map.Entry<Integer, ItemStack> e : k.layout.entrySet()) inv.setItem(e.getKey(), e.getValue().clone());
        refresh(p, h);
        p.openInventory(inv);
    }

    private ItemStack claimPane(Player p, Kit k) {
        boolean has = api.hasTag(p, k.tag);
        long rem = remaining(p, k);
        Material m;
        Component name;
        List<Component> lore = new ArrayList<>();
        if (!has) {
            m = Material.RED_STAINED_GLASS_PANE;
            name = txt("BLOQUEADO", NamedTextColor.RED, true);
            lore.add(txt("Você precisa da tag " + k.displayName, NamedTextColor.GRAY, false));
        } else if (rem > 0) {
            m = Material.RED_STAINED_GLASS_PANE;
            name = txt(TimeUtil.format(rem), NamedTextColor.RED, true);
            lore.add(txt("Tempo para resgatar novamente", NamedTextColor.GRAY, false));
        } else {
            m = Material.GREEN_STAINED_GLASS_PANE;
            name = txt("RESGATAR", NamedTextColor.GREEN, true);
            lore.add(txt("Clique para resgatar o kit", NamedTextColor.GRAY, false));
        }
        ItemStack i = new ItemStack(m);
        ItemMeta meta = i.getItemMeta();
        meta.displayName(name);
        meta.lore(lore);
        i.setItemMeta(meta);
        return i;
    }

    // ---------- refresh ----------
    private void refresh(Player p, KitHolder h) {
        Inventory inv = h.inventory;
        if (h.kit == null) {
            for (int n = 0; n < kits.size() && n < MENU_SLOTS.length; n++) {
                inv.setItem(MENU_SLOTS[n], candleItem(p, kits.get(n)));
            }
        } else {
            ItemStack pane = claimPane(p, h.kit);
            for (int s : CLAIM_SLOTS) inv.setItem(s, pane.clone());
        }
    }

    public void refreshAll() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getOpenInventory().getTopInventory().getHolder() instanceof KitHolder h) refresh(p, h);
        }
    }

    // ---------- resgate ----------
    private void claim(Player p, Kit k) {
        if (!api.hasTag(p, k.tag)) {
            p.sendMessage(Component.text("Você precisa da tag " + k.displayName + " para resgatar esse kit.", NamedTextColor.RED));
            return;
        }
        long rem = remaining(p, k);
        if (rem > 0) {
            p.sendMessage(Component.text("Você poderá resgatar novamente em " + TimeUtil.format(rem) + ".", NamedTextColor.RED));
            return;
        }
        boolean dropped = false;
        for (ItemStack item : k.giveItems()) {
            Map<Integer, ItemStack> left = p.getInventory().addItem(item);
            for (ItemStack l : left.values()) {
                p.getWorld().dropItemNaturally(p.getLocation(), l);
                dropped = true;
            }
        }
        store.setLast(p.getUniqueId(), k.id, System.currentTimeMillis());
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
        p.sendMessage(Component.text("Você resgatou o kit ", NamedTextColor.GREEN)
                .append(Component.text(k.displayName, k.nameColor, TextDecoration.BOLD))
                .append(Component.text("!", NamedTextColor.GREEN)));
        if (dropped) p.sendMessage(Component.text("Seu inventário encheu: itens extras caíram no chão.", NamedTextColor.YELLOW));
        if (p.getOpenInventory().getTopInventory().getHolder() instanceof KitHolder h) refresh(p, h);
    }

    // ---------- eventos ----------
    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof KitHolder h)) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (e.getClickedInventory() == null || e.getClickedInventory() != e.getView().getTopInventory()) return;
        int slot = e.getSlot();

        if (h.kit == null) {
            for (int n = 0; n < kits.size() && n < MENU_SLOTS.length; n++) {
                if (slot == MENU_SLOTS[n]) {
                    p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 1f);
                    openKit(p, kits.get(n));
                    return;
                }
            }
        } else {
            for (int s : CLAIM_SLOTS) {
                if (slot == s) { claim(p, h.kit); return; }
            }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof KitHolder) e.setCancelled(true);
    }
}

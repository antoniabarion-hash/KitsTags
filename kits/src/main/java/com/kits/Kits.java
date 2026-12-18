package com.kits;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;
import java.util.function.Supplier;

/** Definição dos kits. Layout: linha 0 do baú = vidro cinza; itens nas linhas 1-5, colunas 0-7; coluna 8 = botão. */
public final class Kits {
    private Kits() { }

    public static List<Kit> create() {
        return List.of(lite(), vip(), midia());
    }

    // ---------- helpers ----------
    private static ItemStack it(Material m, int amount, Object... ench) {
        ItemStack i = new ItemStack(m, amount);
        if (ench.length > 0) {
            ItemMeta meta = i.getItemMeta();
            for (int k = 0; k < ench.length; k += 2) {
                meta.addEnchant((Enchantment) ench[k], (Integer) ench[k + 1], true);
            }
            i.setItemMeta(meta);
        }
        return i;
    }

    private static ItemStack[] armorSet(Material[] pieces, int prot, int unb) {
        ItemStack[] r = new ItemStack[4];
        for (int k = 0; k < 4; k++) {
            r[k] = it(pieces[k], 1, Enchantment.PROTECTION, prot, Enchantment.UNBREAKING, unb, Enchantment.MENDING, 1);
        }
        return r;
    }

    private static ItemStack[] concat(ItemStack[] a, ItemStack[] b) {
        ItemStack[] r = new ItemStack[a.length + b.length];
        System.arraycopy(a, 0, r, 0, a.length);
        for (int k = 0; k < b.length; k++) r[a.length + k] = b[k].clone();
        return r;
    }

    private static final class Layout {
        final Map<Integer, ItemStack> map = new LinkedHashMap<>();
        int row = 0;

        Layout row(ItemStack... items) {
            for (int c = 0; c < items.length && c < 8; c++) map.put(9 + row * 9 + c, items[c]);
            row++;
            return this;
        }

        void fillRest(Supplier<ItemStack> s) {
            for (int r = 0; r < 5; r++)
                for (int c = 0; c < 8; c++)
                    map.putIfAbsent(9 + r * 9 + c, s.get());
        }
    }

    // ---------- LITE (diamante) e VIP (netherite, +1 nível) ----------
    private static Layout standard(boolean vip) {
        int lvl = vip ? 4 : 3;
        Material[] armor = vip
                ? new Material[]{Material.NETHERITE_HELMET, Material.NETHERITE_CHESTPLATE, Material.NETHERITE_LEGGINGS, Material.NETHERITE_BOOTS}
                : new Material[]{Material.DIAMOND_HELMET, Material.DIAMOND_CHESTPLATE, Material.DIAMOND_LEGGINGS, Material.DIAMOND_BOOTS};
        ItemStack[] set = armorSet(armor, lvl, lvl);

        ItemStack sword = it(Material.NETHERITE_SWORD, 1, Enchantment.SHARPNESS, lvl, Enchantment.UNBREAKING, lvl);
        ItemStack pick = it(Material.NETHERITE_PICKAXE, 1, Enchantment.EFFICIENCY, lvl + 2,
                Enchantment.UNBREAKING, lvl, Enchantment.MENDING, 1);

        Layout l = new Layout();
        l.row(concat(set, set));
        l.row(sword, pick,
                it(Material.GOLDEN_APPLE, 64), it(Material.GOLDEN_APPLE, 64),
                it(Material.ENDER_PEARL, 16), it(Material.ENDER_PEARL, 16),
                it(Material.EXPERIENCE_BOTTLE, 64), it(Material.EXPERIENCE_BOTTLE, 64));
        l.row(it(Material.COOKED_BEEF, 64), it(Material.COOKED_BEEF, 64),
                it(Material.END_CRYSTAL, 64), it(Material.END_CRYSTAL, 64),
                it(Material.OBSIDIAN, 64), it(Material.OBSIDIAN, 64),
                it(Material.RESPAWN_ANCHOR, 64), it(Material.RESPAWN_ANCHOR, 64));
        l.row(it(Material.GLOWSTONE, 64), it(Material.GLOWSTONE, 64),
                it(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE, vip ? 8 : 4));
        if (vip) l.fillRest(() -> it(Material.TOTEM_OF_UNDYING, 1));
        return l;
    }

    private static Kit lite() {
        return new Kit("lite", "LITE", NamedTextColor.YELLOW, Material.YELLOW_CANDLE, "lite", standard(false).map);
    }

    private static Kit vip() {
        return new Kit("vip", "VIP", NamedTextColor.GREEN, Material.GREEN_CANDLE, "vip", standard(true).map);
    }

    // ---------- MIDIA (CPVP) ----------
    private static Kit midia() {
        ItemStack helmet = it(Material.NETHERITE_HELMET, 1, Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1);
        ItemStack chest = it(Material.NETHERITE_CHESTPLATE, 1, Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1);
        ItemStack legs = it(Material.NETHERITE_LEGGINGS, 1, Enchantment.BLAST_PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1);
        ItemStack boots = it(Material.NETHERITE_BOOTS, 1, Enchantment.BLAST_PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1);
        ItemStack sword = it(Material.NETHERITE_SWORD, 1, Enchantment.KNOCKBACK, 2, Enchantment.UNBREAKING, 3, Enchantment.FIRE_ASPECT, 2);

        Layout l = new Layout();
        l.row(helmet, chest, legs, boots, sword);
        l.row(it(Material.TOTEM_OF_UNDYING, 1), it(Material.TOTEM_OF_UNDYING, 1),
                it(Material.TOTEM_OF_UNDYING, 1), it(Material.TOTEM_OF_UNDYING, 1),
                it(Material.END_CRYSTAL, 64), it(Material.END_CRYSTAL, 64),
                it(Material.RESPAWN_ANCHOR, 64), it(Material.RESPAWN_ANCHOR, 64));
        // rosa (LIGHT_PURPLE) no nome, vela azul
        return new Kit("midia", "MIDIA", NamedTextColor.LIGHT_PURPLE, Material.BLUE_CANDLE, "midia", l.map);
    }
}

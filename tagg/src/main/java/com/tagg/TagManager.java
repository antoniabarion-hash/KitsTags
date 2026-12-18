package com.tagg;

import com.tagg.api.BenefitType;
import com.tagg.api.TaggApi;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.text.Normalizer;
import java.util.*;

public final class TagManager implements TaggApi {

    public static final Map<String, TextColor> PT_COLORS = new LinkedHashMap<>();
    static {
        PT_COLORS.put("preto", NamedTextColor.BLACK);
        PT_COLORS.put("azul_escuro", NamedTextColor.DARK_BLUE);
        PT_COLORS.put("verde_escuro", NamedTextColor.DARK_GREEN);
        PT_COLORS.put("ciano", NamedTextColor.DARK_AQUA);
        PT_COLORS.put("vermelho_escuro", NamedTextColor.DARK_RED);
        PT_COLORS.put("roxo", NamedTextColor.DARK_PURPLE);
        PT_COLORS.put("dourado", NamedTextColor.GOLD);
        PT_COLORS.put("laranja", NamedTextColor.GOLD);
        PT_COLORS.put("cinza", NamedTextColor.GRAY);
        PT_COLORS.put("cinza_escuro", NamedTextColor.DARK_GRAY);
        PT_COLORS.put("azul", NamedTextColor.BLUE);
        PT_COLORS.put("verde", NamedTextColor.GREEN);
        PT_COLORS.put("azul_claro", NamedTextColor.AQUA);
        PT_COLORS.put("vermelho", NamedTextColor.RED);
        PT_COLORS.put("rosa", NamedTextColor.LIGHT_PURPLE);
        PT_COLORS.put("amarelo", NamedTextColor.YELLOW);
        PT_COLORS.put("branco", NamedTextColor.WHITE);
    }

    private final JavaPlugin plugin;
    private final File file;
    private final Map<String, TagData> tags = new LinkedHashMap<>();
    private final Map<UUID, Set<String>> owned = new HashMap<>();

    public TagManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "tags.yml");
    }

    // ---------- cor ----------
    public static TextColor parseColor(String input) {
        if (input == null) return null;
        String s = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim().replace('-', '_');
        String hex = s.startsWith("#") ? s.substring(1) : s;
        if (hex.length() == 6 && hex.matches("[0-9a-f]{6}")) {
            return TextColor.color(Integer.parseInt(hex, 16));
        }
        TextColor c = PT_COLORS.get(s);
        if (c != null) return c;
        return NamedTextColor.NAMES.value(s);
    }

    // ---------- persistência ----------
    public void load() {
        tags.clear();
        owned.clear();
        if (!file.exists()) {
            tags.put("lite", new TagData("LITE", NamedTextColor.YELLOW));
            tags.put("vip", new TagData("VIP", NamedTextColor.GREEN));
            tags.put("midia", new TagData("MIDIA", NamedTextColor.LIGHT_PURPLE));
            save();
            return;
        }
        YamlConfiguration y = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection ts = y.getConfigurationSection("tags");
        if (ts != null) {
            for (String key : ts.getKeys(false)) {
                ConfigurationSection s = ts.getConfigurationSection(key);
                if (s == null) continue;
                TextColor c = parseColor(s.getString("color", "white"));
                TagData d = new TagData(s.getString("name", key.toUpperCase(Locale.ROOT)),
                        c == null ? NamedTextColor.WHITE : c);
                for (BenefitType t : BenefitType.values()) {
                    d.benefits.put(t, s.getDouble("benefits." + t.key(), 0.0));
                }
                tags.put(key.toLowerCase(Locale.ROOT), d);
            }
        }
        ConfigurationSection ps = y.getConfigurationSection("players");
        if (ps != null) {
            for (String k : ps.getKeys(false)) {
                try {
                    UUID id = UUID.fromString(k);
                    Set<String> set = new LinkedHashSet<>();
                    for (String t : ps.getStringList(k)) set.add(t.toLowerCase(Locale.ROOT));
                    owned.put(id, set);
                } catch (IllegalArgumentException ignored) { }
            }
        }
    }

    public void save() {
        YamlConfiguration y = new YamlConfiguration();
        for (Map.Entry<String, TagData> e : tags.entrySet()) {
            String p = "tags." + e.getKey();
            TagData d = e.getValue();
            y.set(p + ".name", d.name);
            y.set(p + ".color", d.color.asHexString());
            for (BenefitType t : BenefitType.values()) {
                y.set(p + ".benefits." + t.key(), d.benefits.getOrDefault(t, 0.0));
            }
        }
        for (Map.Entry<UUID, Set<String>> e : owned.entrySet()) {
            if (!e.getValue().isEmpty()) y.set("players." + e.getKey(), new ArrayList<>(e.getValue()));
        }
        try {
            plugin.getDataFolder().mkdirs();
            y.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("Falha ao salvar tags.yml: " + ex.getMessage());
        }
    }

    // ---------- operações ----------
    public Collection<TagData> all() { return tags.values(); }

    public List<String> names() {
        List<String> l = new ArrayList<>();
        for (TagData d : tags.values()) l.add(d.name);
        return l;
    }

    public TagData get(String name) {
        return name == null ? null : tags.get(name.toLowerCase(Locale.ROOT));
    }

    public boolean create(String name, TextColor color) {
        String k = name.toLowerCase(Locale.ROOT);
        if (tags.containsKey(k)) return false;
        tags.put(k, new TagData(name, color));
        save();
        return true;
    }

    public boolean delete(String name) {
        String k = name.toLowerCase(Locale.ROOT);
        if (tags.remove(k) == null) return false;
        for (Set<String> s : owned.values()) s.remove(k);
        save();
        return true;
    }

    public boolean give(UUID id, String tag) {
        boolean added = owned.computeIfAbsent(id, x -> new LinkedHashSet<>()).add(tag.toLowerCase(Locale.ROOT));
        if (added) save();
        return added;
    }

    public boolean take(UUID id, String tag) {
        Set<String> s = owned.get(id);
        boolean removed = s != null && s.remove(tag.toLowerCase(Locale.ROOT));
        if (removed) save();
        return removed;
    }

    public boolean setBenefit(String tag, BenefitType type, double percent) {
        TagData d = get(tag);
        if (d == null) return false;
        d.benefits.put(type, percent);
        save();
        return true;
    }

    // ---------- TaggApi ----------
    @Override
    public boolean tagExists(String tag) { return get(tag) != null; }

    @Override
    public boolean hasTag(Player player, String tag) {
        if (get(tag) == null) return false;
        String k = tag.toLowerCase(Locale.ROOT);
        Set<String> s = owned.get(player.getUniqueId());
        if (s != null && s.contains(k)) return true;
        return player.hasPermission("tagg.tag." + k);
    }

    @Override
    public Component tagComponent(String tag) {
        TagData d = get(tag);
        if (d == null) return Component.text(tag);
        return Component.text(d.name, d.color);
    }

    @Override
    public double getDiscount(Player player, BenefitType type) {
        double best = 0;
        for (Map.Entry<String, TagData> e : tags.entrySet()) {
            double v = e.getValue().benefits.getOrDefault(type, 0.0);
            if (v > best && hasTag(player, e.getKey())) best = v;
        }
        return best;
    }
}

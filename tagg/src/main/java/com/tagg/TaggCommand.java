package com.tagg;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.*;

public final class TaggCommand implements TabExecutor {

    private static final List<String> SUBS = List.of("criar", "excluir", "dar", "tirar", "lista");
    private final TagManager m;

    public TaggCommand(TagManager m) { this.m = m; }

    static void ok(CommandSender s, String t) { s.sendMessage(Component.text(t, NamedTextColor.GREEN)); }
    static void err(CommandSender s, String t) { s.sendMessage(Component.text(t, NamedTextColor.RED)); }

    private void usage(CommandSender s) {
        err(s, "Uso:");
        err(s, "/tagg criar <tag> <cor>");
        err(s, "/tagg excluir <tag>");
        err(s, "/tagg dar <jogador> <tag>");
        err(s, "/tagg tirar <jogador> <tag>");
        err(s, "/tagg lista");
    }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] a) {
        if (!s.hasPermission("tagg.admin")) { err(s, "Apenas administradores podem usar isso."); return true; }
        if (a.length == 0) { usage(s); return true; }

        switch (a[0].toLowerCase(Locale.ROOT)) {
            case "criar" -> {
                if (a.length < 3) { err(s, "Uso: /tagg criar <tag> <cor>"); return true; }
                String name = a[1];
                if (!name.matches("[A-Za-z0-9_]{1,16}")) {
                    err(s, "Nome inválido. Use 1-16 letras, números ou _."); return true;
                }
                TextColor c = TagManager.parseColor(a[2]);
                if (c == null) { err(s, "Cor inválida. Use um nome (ex: vermelho, azul_claro) ou hex (#FF8800)."); return true; }
                if (!m.create(name, c)) { err(s, "Essa tag já existe."); return true; }
                s.sendMessage(Component.text("Tag criada: ", NamedTextColor.GREEN).append(Component.text(name, c)));
            }
            case "excluir" -> {
                if (a.length < 2) { err(s, "Uso: /tagg excluir <tag>"); return true; }
                if (!m.delete(a[1])) { err(s, "Tag não encontrada."); return true; }
                ok(s, "Tag '" + a[1] + "' excluída.");
            }
            case "dar", "tirar" -> {
                if (a.length < 3) { err(s, "Uso: /tagg " + a[0] + " <jogador> <tag>"); return true; }
                TagData d = m.get(a[2]);
                if (d == null) { err(s, "Tag não encontrada."); return true; }
                OfflinePlayer op = Bukkit.getPlayerExact(a[1]);
                if (op == null) op = Bukkit.getOfflinePlayerIfCached(a[1]);
                if (op == null) { err(s, "Jogador não encontrado."); return true; }
                if (a[0].equalsIgnoreCase("dar")) {
                    if (m.give(op.getUniqueId(), a[2])) ok(s, "Tag " + d.name + " dada a " + a[1] + ".");
                    else err(s, a[1] + " já tem essa tag.");
                } else {
                    if (m.take(op.getUniqueId(), a[2])) ok(s, "Tag " + d.name + " removida de " + a[1] + ".");
                    else err(s, a[1] + " não tem essa tag.");
                }
            }
            case "lista" -> {
                if (m.all().isEmpty()) { err(s, "Nenhuma tag criada."); return true; }
                s.sendMessage(Component.text("Tags:", NamedTextColor.GOLD));
                for (TagData d : m.all()) {
                    s.sendMessage(Component.text(" - ", NamedTextColor.GRAY)
                            .append(Component.text(d.name, d.color))
                            .append(Component.text("  loja: " + fmt(d.benefits.get(com.tagg.api.BenefitType.LOJA))
                                    + "%  shards: " + fmt(d.benefits.get(com.tagg.api.BenefitType.SHARDS)) + "%",
                                    NamedTextColor.GRAY)));
                }
            }
            default -> usage(s);
        }
        return true;
    }

    static String fmt(double d) {
        return d == Math.floor(d) ? String.valueOf((long) d) : String.valueOf(d);
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command cmd, String label, String[] a) {
        if (!s.hasPermission("tagg.admin")) return List.of();
        if (a.length == 1) return filter(SUBS, a[0]);
        String sub = a[0].toLowerCase(Locale.ROOT);
        if (a.length == 2) {
            return switch (sub) {
                case "criar" -> List.of("<nome_da_tag>");
                case "excluir" -> filter(m.names(), a[1]);
                case "dar", "tirar" -> filter(onlineNames(), a[1]);
                default -> List.of();
            };
        }
        if (a.length == 3) {
            return switch (sub) {
                case "criar" -> {
                    List<String> l = new ArrayList<>(TagManager.PT_COLORS.keySet());
                    l.add("#FFAA00");
                    yield filter(l, a[2]);
                }
                case "dar", "tirar" -> filter(m.names(), a[2]);
                default -> List.of();
            };
        }
        return List.of();
    }

    private static List<String> onlineNames() {
        List<String> l = new ArrayList<>();
        for (Player p : Bukkit.getOnlinePlayers()) l.add(p.getName());
        return l;
    }

    static List<String> filter(List<String> src, String prefix) {
        String p = prefix.toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (String x : src) if (x.toLowerCase(Locale.ROOT).startsWith(p)) out.add(x);
        return out;
    }
}

package com.tagg;

import com.tagg.api.BenefitType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

import java.util.List;

public final class BeneficioCommand implements TabExecutor {

    private final TagManager m;

    public BeneficioCommand(TagManager m) { this.m = m; }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] a) {
        if (!s.hasPermission("tagg.admin")) { TaggCommand.err(s, "Apenas administradores podem usar isso."); return true; }
        if (a.length < 3) { TaggCommand.err(s, "Uso: /beneficio <tag> <porcentagem> <shards|loja>"); return true; }

        TagData d = m.get(a[0]);
        if (d == null) { TaggCommand.err(s, "Essa tag não existe. Crie antes com /tagg criar."); return true; }

        double pct;
        try {
            pct = Double.parseDouble(a[1].replace("%", "").replace(',', '.'));
        } catch (NumberFormatException e) {
            TaggCommand.err(s, "Porcentagem inválida."); return true;
        }
        if (pct < 0 || pct > 100) { TaggCommand.err(s, "A porcentagem deve ser entre 0 e 100."); return true; }

        BenefitType type = BenefitType.parse(a[2]);
        if (type == null) { TaggCommand.err(s, "Tipo inválido. Use shards ou loja."); return true; }

        m.setBenefit(a[0], type, pct);
        s.sendMessage(Component.text("Tag ", NamedTextColor.GREEN)
                .append(Component.text(d.name, d.color))
                .append(Component.text(" agora dá " + TaggCommand.fmt(pct) + "% de desconto em " + type.key() + ".",
                        NamedTextColor.GREEN)));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command cmd, String label, String[] a) {
        if (!s.hasPermission("tagg.admin")) return List.of();
        return switch (a.length) {
            case 1 -> TaggCommand.filter(m.names(), a[0]);
            case 2 -> TaggCommand.filter(List.of("5", "10", "15", "20", "25", "30", "50", "0"), a[1]);
            case 3 -> TaggCommand.filter(List.of("shards", "loja"), a[2]);
            default -> List.of();
        };
    }
}

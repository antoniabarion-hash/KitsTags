package com.tagg.api;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

/**
 * API para outros plugins (loja, shards, kits...).
 * Obtenha com: Bukkit.getServicesManager().load(TaggApi.class)
 */
public interface TaggApi {

    boolean tagExists(String tag);

    /** True se o jogador recebeu a tag (/tagg dar) OU tem a permissão tagg.tag.<tag>. */
    boolean hasTag(Player player, String tag);

    /** Nome da tag já colorido. */
    Component tagComponent(String tag);

    /** Maior desconto (0-100) entre todas as tags do jogador para o tipo. */
    double getDiscount(Player player, BenefitType type);

    /** Preço já com o desconto aplicado. */
    default double applyDiscount(Player player, BenefitType type, double price) {
        double d = Math.max(0, Math.min(100, getDiscount(player, type)));
        return price * (1.0 - d / 100.0);
    }
}

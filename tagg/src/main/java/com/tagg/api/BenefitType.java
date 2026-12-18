package com.tagg.api;

import java.util.Locale;

public enum BenefitType {
    SHARDS("shards"),
    LOJA("loja");

    private final String key;

    BenefitType(String key) { this.key = key; }

    public String key() { return key; }

    public static BenefitType parse(String s) {
        if (s == null) return null;
        switch (s.toLowerCase(Locale.ROOT)) {
            case "shards": case "shard": return SHARDS;
            case "loja": case "shop": case "store": return LOJA;
            default: return null;
        }
    }
}

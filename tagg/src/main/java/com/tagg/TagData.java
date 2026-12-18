package com.tagg;

import com.tagg.api.BenefitType;
import net.kyori.adventure.text.format.TextColor;

import java.util.EnumMap;
import java.util.Map;

public final class TagData {
    public final String name;
    public TextColor color;
    public final Map<BenefitType, Double> benefits = new EnumMap<>(BenefitType.class);

    public TagData(String name, TextColor color) {
        this.name = name;
        this.color = color;
        for (BenefitType t : BenefitType.values()) benefits.put(t, 0.0);
    }
}

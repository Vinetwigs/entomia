package net.vinetwigs.entomia;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue APHID_CHANCE = BUILDER
            .comment("Chance, per random tick of a crowded crop with no flowers nearby, that aphids appear")
            .defineInRange("aphidChance", 0.03, 0.0, 1.0);

    public static final ModConfigSpec.IntValue DUNG_INTERVAL = BUILDER
            .comment("On average, ticks between the droppings of one grazing animal")
            .defineInRange("dungInterval", 6000, 20, 1_000_000);

    static final ModConfigSpec SPEC = BUILDER.build();
}

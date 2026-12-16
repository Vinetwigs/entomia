package net.vinetwigs.entomia;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/** Butterfly species. Biomes and host plants are data tags, so datapacks can change them. */
public enum Species {
    CABBAGE_WHITE, SWALLOWTAIL, PEACOCK, MONARCH, MORPHO, ORANGE_TIP, APOLLO, CAMBERWELL_BEAUTY;

    public final String id = name().toLowerCase(Locale.ROOT);
    public final TagKey<Block> hosts = TagKey.create(Registries.BLOCK, location("hosts/" + id));
    public final TagKey<Biome> biomes = TagKey.create(Registries.BIOME, location(id));

    private static ResourceLocation location(String path) {
        return ResourceLocation.fromNamespaceAndPath(Entomia.MODID, path);
    }

    public static Species byOrdinal(int ordinal) {
        return values()[Math.floorMod(ordinal, values().length)];
    }

    public static Species pick(LevelReader level, BlockPos pos, RandomSource random) {
        var biome = level.getBiome(pos);
        List<Species> here = Arrays.stream(values()).filter(s -> biome.is(s.biomes)).toList();
        return here.isEmpty() ? CABBAGE_WHITE : here.get(random.nextInt(here.size()));
    }
}

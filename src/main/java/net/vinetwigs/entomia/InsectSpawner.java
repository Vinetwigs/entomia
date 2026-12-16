package net.vinetwigs.entomia;

import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Own spawning, on the surface around players. Vanilla picks a random height (mostly underground)
 * and would make insects share the small ambient cap with bats.
 */
@EventBusSubscriber(modid = Entomia.MODID)
public class InsectSpawner {
    private static final int INTERVAL = 100;
    private static final int RANGE = 48;

    @FunctionalInterface
    interface Rule {
        /** Where to spawn near this surface position, or null. */
        @Nullable
        BlockPos find(ServerLevel level, BlockPos surface);
    }

    record Entry(Supplier<? extends EntityType<? extends Mob>> type, TagKey<Biome> biomes, int cap, Rule rule) {
    }

    private static final List<Entry> ENTRIES = List.of(
            entry(Entomia.LADYBUG, "ladybug", 6, (level, pos) -> level.isDay() && canStand(Entomia.LADYBUG.get(), level, pos)
                    ? pos : null),
            entry(Entomia.BUTTERFLY, "butterfly", 8, (level, pos) -> level.isDay() && canStand(Entomia.BUTTERFLY.get(), level, pos)
                    ? pos : null),
            entry(Entomia.MOTH, "moth", 6, (level, pos) -> level.isNight() && Moth.canSpawnAtNight(Entomia.MOTH.get(), level, MobSpawnType.NATURAL, pos, level.random)
                    ? pos : null),
            entry(Entomia.FIREFLY, "firefly", 10, (level, pos) -> level.isNight()
                    && Firefly.canSpawnNearWater(Entomia.FIREFLY.get(), level, MobSpawnType.NATURAL, pos, level.random)
                    ? pos : null),
            entry(Entomia.CRICKET, "cricket", 5, (level, pos) -> level.isNight() && level.getBlockState(pos.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON)
                    ? pos : null),
            entry(Entomia.CICADA, "cicada", 4, (level, pos) -> level.isDay() ? findTrunk(level, pos) : null));

    private static Entry entry(Supplier<? extends EntityType<? extends Mob>> type, String name, int cap, Rule rule) {
        var tag = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(Entomia.MODID, "spawns/" + name));
        return new Entry(type, tag, cap, rule);
    }

    private static boolean canStand(EntityType<? extends Mob> type, ServerLevel level, BlockPos pos) {
        return FlyingInsect.canSpawn(type, level, MobSpawnType.NATURAL, pos, level.random);
    }

    /** A free spot against a log, a few blocks around the column. */
    @Nullable
    private static BlockPos findTrunk(ServerLevel level, BlockPos surface) {
        for (BlockPos pos : BlockPos.betweenClosed(surface.offset(-3, -5, -3), surface.offset(3, -1, 3))) {
            if (level.getBlockState(pos).isAir() && Cicada.trunkSide(level, pos) != null) return pos.immutable();
        }
        return null;
    }

    @SubscribeEvent
    static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % INTERVAL != 0
                || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) return;
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) continue;
            for (Entry entry : ENTRIES) attempt(level, player.blockPosition(), entry);
        }
    }

    static void attempt(ServerLevel level, BlockPos center, Entry entry) {
        EntityType<? extends Mob> type = entry.type().get();
        var area = new AABB(center).inflate(RANGE + 16);
        if (level.getEntities(type, area, mob -> true).size() >= entry.cap()) return;
        // A few tries: most random columns are water, sand, or the wrong biome.
        for (int i = 0; i < 8; i++) {
            BlockPos column = center.offset(level.random.nextInt(RANGE * 2 + 1) - RANGE, 0, level.random.nextInt(RANGE * 2 + 1) - RANGE);
            if (column.closerThan(center, 12) || !level.isLoaded(column)) continue;
            BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
            if (!level.getBiome(pos).is(entry.biomes())) continue;
            BlockPos spot = entry.rule().find(level, pos);
            if (spot == null) continue;
            int group = 1 + level.random.nextInt(3);
            for (int member = 0; member < group; member++) type.spawn(level, spot, MobSpawnType.NATURAL);
            return;
        }
    }
}

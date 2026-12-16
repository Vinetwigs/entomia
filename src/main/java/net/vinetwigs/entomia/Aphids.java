package net.vinetwigs.entomia;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Infested crop positions: vanilla crops cannot take an extra block state. */
public class Aphids extends SavedData {
    private final LongSet positions = new LongOpenHashSet();

    public static Aphids get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Aphids::new, Aphids::load), "entomia_aphids");
    }

    private static Aphids load(CompoundTag tag, HolderLookup.Provider registries) {
        Aphids aphids = new Aphids();
        for (long pos : tag.getLongArray("positions")) aphids.positions.add(pos);
        return aphids;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLongArray("positions", positions.toLongArray());
        return tag;
    }

    public boolean has(BlockPos pos) {
        return positions.contains(pos.asLong());
    }

    public void add(BlockPos pos) {
        if (positions.add(pos.asLong())) setDirty();
    }

    public void remove(BlockPos pos) {
        if (positions.remove(pos.asLong())) setDirty();
    }

    public long[] all() {
        return positions.toLongArray();
    }
}

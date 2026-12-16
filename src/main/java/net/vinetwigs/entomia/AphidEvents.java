package net.vinetwigs.entomia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid = Entomia.MODID)
public class AphidEvents {
    @SubscribeEvent
    static void onCropGrow(CropGrowEvent.Pre event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getState().getBlock() instanceof CropBlock crop)) return;
        BlockPos pos = event.getPos();
        Aphids aphids = Aphids.get(level);
        if (aphids.has(pos)) {
            if (level.random.nextFloat() < 0.75F) event.setResult(CropGrowEvent.Pre.Result.DO_NOT_GROW);
            // An untreated infestation sets the plant back.
            int age = crop.getAge(event.getState());
            if (age > 0 && level.random.nextFloat() < 0.1F) {
                level.setBlock(pos, crop.getStateForAge(age - 1), Block.UPDATE_CLIENTS);
                event.setResult(CropGrowEvent.Pre.Result.DO_NOT_GROW);
            }
            BlockPos next = pos.relative(Direction.Plane.HORIZONTAL.getRandomDirection(level.random));
            if (level.random.nextFloat() < 0.25F && level.getBlockState(next).getBlock() instanceof CropBlock
                    && !hasFlowers(level, next)) {
                aphids.add(next);
            }
        } else if (level.random.nextDouble() < Config.APHID_CHANCE.get() && isCrowded(level, pos, crop) && !hasFlowers(level, pos)) {
            aphids.add(pos);
        }
    }

    /** Monoculture: at least 4 of the 8 neighbours are the same crop. */
    private static boolean isCrowded(ServerLevel level, BlockPos pos, Block crop) {
        int same = 0;
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 0, 1))) {
            if (!near.equals(pos) && level.getBlockState(near).is(crop)) same++;
        }
        return same >= 4;
    }

    private static boolean hasFlowers(ServerLevel level, BlockPos pos) {
        return BlockPos.betweenClosedStream(pos.offset(-4, -1, -4), pos.offset(4, 1, 4))
                .anyMatch(near -> level.getBlockState(near).is(BlockTags.FLOWERS));
    }

    // Harvesting an infested crop yields about half.
    @SubscribeEvent
    static void onDrops(BlockDropsEvent event) {
        if (!(event.getState().getBlock() instanceof CropBlock)) return;
        Aphids aphids = Aphids.get(event.getLevel());
        if (!aphids.has(event.getPos())) return;
        aphids.remove(event.getPos());
        if (event.getBreaker() instanceof ServerPlayer player) Discoveries.award(player, "aphids", "harvested");
        event.getDrops().forEach(drop -> drop.getItem().setCount(Math.max(1, drop.getItem().getCount() / 2)));
        if (event.getDrops().size() > 1) event.getDrops().remove(event.getDrops().size() - 1);
    }

    // Draws the aphids and forgets crops that were trampled, washed away, etc.
    @SubscribeEvent
    static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 20 != 0) return;
        Aphids aphids = Aphids.get(level);
        for (long packed : aphids.all()) {
            BlockPos pos = BlockPos.of(packed);
            if (!level.isLoaded(pos)) continue;
            if (!(level.getBlockState(pos).getBlock() instanceof CropBlock)) {
                aphids.remove(pos);
            } else {
                // Same spots every time, so the colony sits still instead of jumping around.
                RandomSource spots = RandomSource.create(packed);
                for (int i = 0; i < 4; i++) {
                    level.sendParticles(Entomia.APHID.get(), pos.getX() + 0.2 + spots.nextDouble() * 0.6,
                            pos.getY() + 0.1 + spots.nextDouble() * 0.4, pos.getZ() + 0.2 + spots.nextDouble() * 0.6,
                            1, 0, 0, 0, 0);
                }
            }
        }
    }
}

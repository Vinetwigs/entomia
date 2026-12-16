package net.vinetwigs.entomia;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/** Night flyer, drawn to lamps; a moth trap holds on to it. */
public class Moth extends FlyingInsect {
    public Moth(EntityType<? extends Moth> type, Level level) {
        super(type, level);
    }

    public static boolean canSpawnAtNight(EntityType<? extends Mob> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return level.getSkyDarken() >= 4 && canSpawn(type, level, reason, pos, random);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new LampGoal());
        goalSelector.addGoal(2, new LowFlightGoal());
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (tickCount % 10 != 0) return;
        for (BlockPos pos : BlockPos.betweenClosed(blockPosition().offset(-1, -1, -1), blockPosition().offset(1, 1, 1))) {
            BlockState state = level().getBlockState(pos);
            if (state.getBlock() instanceof MothTrapBlock && state.getValue(MothTrapBlock.MOTHS) < MothTrapBlock.CAPACITY) {
                level().setBlockAndUpdate(pos, state.setValue(MothTrapBlock.MOTHS, state.getValue(MothTrapBlock.MOTHS) + 1));
                playSound(SoundEvents.BEEHIVE_ENTER, 0.3F, 1.6F);
                discard();
                return;
            }
        }
    }

    private class LampGoal extends MoveToBlockGoal {
        LampGoal() {
            super(Moth.this, 1.0, 10, 4);
        }

        @Override
        protected int nextStartTick(PathfinderMob mob) {
            return reducedTickDelay(40 + mob.getRandom().nextInt(40));
        }

        @Override
        public boolean canUse() {
            return level().isNight() && super.canUse();
        }

        @Override
        protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof MothTrapBlock) return state.getValue(MothTrapBlock.MOTHS) < MothTrapBlock.CAPACITY;
            return state.getLightEmission(level, pos) >= 12;
        }

        @Override
        public double acceptedDistance() {
            return 1.5;
        }
    }
}

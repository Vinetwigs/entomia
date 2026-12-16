package net.vinetwigs.entomia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Cuts a ball out of a dung pat, rolls it away and buries it, enriching the soil there. */
public class DungBeetle extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> CARRYING = SynchedEntityData.defineId(DungBeetle.class, EntityDataSerializers.BOOLEAN);

    public DungBeetle(EntityType<? extends DungBeetle> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 3).add(Attributes.MOVEMENT_SPEED, 0.18);
    }

    public boolean isCarrying() {
        return entityData.get(CARRYING);
    }

    public void setCarrying(boolean carrying) {
        entityData.set(CARRYING, carrying);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CARRYING, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Carrying", isCarrying());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setCarrying(tag.getBoolean("Carrying"));
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        goalSelector.addGoal(2, new RollAwayGoal());
        goalSelector.addGoal(3, new FindDungGoal());
        goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0));
    }

    /** Gives nearby crops a push, like a sprinkle of bone meal. */
    public void bury(ServerLevel level) {
        setCarrying(false);
        playSound(SoundEvents.ROOTED_DIRT_BREAK, 0.6F, 1.2F);
        for (BlockPos pos : BlockPos.betweenClosed(blockPosition().offset(-2, -1, -2), blockPosition().offset(2, 1, 2))) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof CropBlock crop && !crop.isMaxAge(state) && random.nextFloat() < 0.4F) {
                level.setBlock(pos, crop.getStateForAge(crop.getAge(state) + 1), 2);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 3, 0.3, 0.2, 0.3, 0);
            }
        }
    }

    private class FindDungGoal extends MoveToBlockGoal {
        FindDungGoal() {
            super(DungBeetle.this, 1.0, 12, 2);
        }

        @Override
        protected int nextStartTick(PathfinderMob mob) {
            return reducedTickDelay(60);
        }

        @Override
        public boolean canUse() {
            return !isCarrying() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !isCarrying() && super.canContinueToUse();
        }

        @Override
        protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            return level.getBlockState(pos).is(Entomia.DUNG_PAT.get());
        }

        @Override
        public double acceptedDistance() {
            return 1.7;
        }

        @Override
        public BlockPos getMoveToTarget() {
            return blockPos;
        }

        @Override
        public void tick() {
            super.tick();
            if (isReachedTarget() && level().getBlockState(blockPos).is(Entomia.DUNG_PAT.get())) {
                level().destroyBlock(blockPos, false);
                setCarrying(true);
            }
        }
    }

    private class RollAwayGoal extends Goal {
        private int ticks;

        @Override
        public boolean canUse() {
            return isCarrying();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            ticks = 0;
            Vec3 target = LandRandomPos.getPos(DungBeetle.this, 8, 2);
            if (target != null) getNavigation().moveTo(target.x, target.y, target.z, 1.0);
        }

        @Override
        public void tick() {
            if (++ticks > 20 && (getNavigation().isDone() || ticks > 200)) bury((ServerLevel) level());
        }
    }
}

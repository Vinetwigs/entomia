package net.vinetwigs.entomia;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class Butterfly extends FlyingInsect {
    private static final EntityDataAccessor<Integer> SPECIES = SynchedEntityData.defineId(Butterfly.class, EntityDataSerializers.INT);
    private static final int VISITS_TO_LAY = 3;
    private static final int LOCAL_LIMIT = 6;
    private int visits;

    public Butterfly(EntityType<? extends Butterfly> type, Level level) {
        super(type, level);
    }

    public Species species() {
        return Species.byOrdinal(entityData.get(SPECIES));
    }

    public void setSpecies(Species species) {
        entityData.set(SPECIES, species.ordinal());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SPECIES, 0);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data) {
        setSpecies(Species.pick(level, blockPosition(), getRandom()));
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Species", species().ordinal());
        tag.putInt("Visits", visits);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setSpecies(Species.byOrdinal(tag.getInt("Species")));
        visits = tag.getInt("Visits");
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new VisitGoal());
        goalSelector.addGoal(2, new LowFlightGoal());
    }

    /** Nectar stop: pollinates immature crops, and after a few visits eggs can be laid. */
    public void visit(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof CropBlock crop && !crop.isMaxAge(state) && random.nextFloat() < 0.3F) {
            level.setBlock(pos, crop.getStateForAge(crop.getAge(state) + 1), 2);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0);
        }
        if (++visits >= VISITS_TO_LAY && layEgg(level)) visits = 0;
    }

    public boolean layEgg(ServerLevel level) {
        var area = getBoundingBox().inflate(16);
        if (level.getEntitiesOfClass(Butterfly.class, area).size() + level.getEntitiesOfClass(Caterpillar.class, area).size() > LOCAL_LIMIT) {
            return false;
        }
        for (BlockPos host : BlockPos.betweenClosed(blockPosition().offset(-4, -2, -4), blockPosition().offset(4, 2, 4))) {
            BlockState state = level.getBlockState(host);
            if (!state.is(species().hosts)) continue;
            // Leaves are solid: the caterpillar sits on top of them.
            BlockPos at = host.immutable();
            if (!state.getCollisionShape(level, at).isEmpty()) {
                at = at.above();
                if (!level.getBlockState(at).getCollisionShape(level, at).isEmpty()) continue;
            }
            // One per block, or they render inside each other.
            if (!level.getEntitiesOfClass(Caterpillar.class, new AABB(at)).isEmpty()) continue;
            Caterpillar caterpillar = Entomia.CATERPILLAR.get().create(level);
            if (caterpillar == null) return false;
            caterpillar.setSpecies(species());
            caterpillar.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360, 0);
            caterpillar.setPersistenceRequired();
            level.addFreshEntity(caterpillar);
            return true;
        }
        return false;
    }

    private class VisitGoal extends MoveToBlockGoal {
        private boolean done;

        VisitGoal() {
            super(Butterfly.this, 1.0, 8, 2);
        }

        @Override
        protected int nextStartTick(PathfinderMob mob) {
            return reducedTickDelay(100 + mob.getRandom().nextInt(100));
        }

        @Override
        protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            BlockState state = level.getBlockState(pos);
            // Random skip so that it does not always return to the closest plant.
            return (state.is(BlockTags.FLOWERS) || state.getBlock() instanceof CropBlock || state.is(species().hosts))
                    && random.nextInt(4) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return !done && tryTicks < 200;
        }

        @Override
        public void start() {
            done = false;
            super.start();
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
            if (!done && isReachedTarget() && level() instanceof ServerLevel server) {
                done = true;
                visit(server, blockPos);
            }
        }
    }
}

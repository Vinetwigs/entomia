package net.vinetwigs.entomia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Feeds on its host plant, then turns into a chrysalis, then into a butterfly. Never walks off the plant. */
public class Caterpillar extends PathfinderMob {
    public static final int STAGE_TICKS = 2400;
    private static final EntityDataAccessor<Integer> SPECIES = SynchedEntityData.defineId(Caterpillar.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PUPA = SynchedEntityData.defineId(Caterpillar.class, EntityDataSerializers.BOOLEAN);
    private int stageTicks;

    public Caterpillar(EntityType<? extends Caterpillar> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 2).add(Attributes.MOVEMENT_SPEED, 0.05);
    }

    public Species species() {
        return Species.byOrdinal(entityData.get(SPECIES));
    }

    public void setSpecies(Species species) {
        entityData.set(SPECIES, species.ordinal());
    }

    public boolean isPupa() {
        return entityData.get(PUPA);
    }

    public void setStageTicks(int ticks) {
        stageTicks = ticks;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SPECIES, 0);
        builder.define(PUPA, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Species", species().ordinal());
        tag.putBoolean("Pupa", isPupa());
        tag.putInt("StageTicks", stageTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setSpecies(Species.byOrdinal(tag.getInt("Species")));
        entityData.set(PUPA, tag.getBoolean("Pupa"));
        stageTicks = tag.getInt("StageTicks");
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel level = (ServerLevel) level();
        if (++stageTicks >= STAGE_TICKS) {
            stageTicks = 0;
            if (!isPupa()) {
                entityData.set(PUPA, true);
            } else {
                emerge(level);
            }
        } else if (!isPupa() && stageTicks % 400 == 0) {
            feed(level);
        }
    }

    private void feed(ServerLevel level) {
        // A quarter block up: on farmland the feet are inside the soil block.
        BlockPos pos = BlockPos.containing(getX(), getY() + 0.25, getZ());
        if (!level.getBlockState(pos).is(species().hosts)) pos = pos.below();
        BlockState state = level.getBlockState(pos);
        if (!state.is(species().hosts)) return;
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), getX(), getY() + 0.2, getZ(), 5, 0.1, 0.05, 0.1, 0);
        if (state.getBlock() instanceof CropBlock crop && crop.getAge(state) > 0 && random.nextBoolean()) {
            level.setBlock(pos, crop.getStateForAge(crop.getAge(state) - 1), 2);
        }
    }

    private void emerge(ServerLevel level) {
        Butterfly butterfly = Entomia.BUTTERFLY.get().create(level);
        if (butterfly == null) return;
        butterfly.setSpecies(species());
        butterfly.moveTo(getX(), getY() + 0.1, getZ(), getYRot(), 0);
        level.addFreshEntity(butterfly);
        discard();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}

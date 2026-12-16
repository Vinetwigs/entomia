package net.vinetwigs.entomia;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;

/** Clings to a trunk and sings on warm days; hushes when someone comes close. */
public class Cicada extends PathfinderMob {
    private int nextSong = 40;
    @Nullable
    private BlockPos trunk;

    public Cicada(EntityType<? extends Cicada> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 2);
    }

    /** The side of the block at pos that touches a log, or null. */
    @Nullable
    public static Direction trunkSide(LevelReader level, BlockPos pos) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(pos.relative(side)).is(BlockTags.LOGS)) return side;
        }
        return null;
    }

    /** Presses against the trunk, head up. Dies with it. */
    private void cling() {
        if (trunk != null && !level().getBlockState(trunk).is(BlockTags.LOGS)) {
            kill();
            return;
        }
        if (trunk == null) {
            Direction found = trunkSide(level(), blockPosition());
            if (found == null) {
                setNoGravity(false);
                return;
            }
            trunk = blockPosition().relative(found);
        }
        Direction side = Direction.getNearest(trunk.getX() + 0.5 - getX(), 0, trunk.getZ() + 0.5 - getZ());
        setNoGravity(true);
        setDeltaMovement(0, 0, 0);
        // Just short of the log: any overlap counts as suffocating.
        setPos(trunk.getX() + 0.5 - side.getStepX() * 0.62, getY(), trunk.getZ() + 0.5 - side.getStepZ() * 0.62);
        setYRot(side.toYRot());
        yBodyRot = yHeadRot = side.toYRot();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (trunk != null) tag.putLong("Trunk", trunk.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        trunk = tag.contains("Trunk") ? BlockPos.of(tag.getLong("Trunk")) : null;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        cling();
        if (--nextSong > 0) return;
        nextSong = 90 + random.nextInt(60);
        if (level().isDay() && !level().isRaining() && level().getNearestPlayer(this, 4) == null) {
            level().playSound(null, this, Entomia.CICADA_SONG.get(), SoundSource.AMBIENT, 1.0F, 1.0F);
        }
    }
}

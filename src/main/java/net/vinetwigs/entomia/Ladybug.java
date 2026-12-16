package net.vinetwigs.entomia;

import net.minecraft.core.BlockPos;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;

public class Ladybug extends FlyingInsect {
    private static final EntityDataAccessor<Boolean> YELLOW = SynchedEntityData.defineId(Ladybug.class, EntityDataSerializers.BOOLEAN);
    private static final float YELLOW_CHANCE = 0.03F;
    private static final int MEALS_TO_BREED = 4;
    private static final int LOCAL_LIMIT = 6;
    private int meals;

    public Ladybug(EntityType<? extends Ladybug> type, Level level) {
        super(type, level);
    }

    public boolean isYellow() {
        return entityData.get(YELLOW);
    }

    public void setYellow(boolean yellow) {
        entityData.set(YELLOW, yellow);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(YELLOW, false);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data) {
        setYellow(getRandom().nextFloat() < YELLOW_CHANCE);
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    /** A well fed ladybug leaves offspring, up to a local limit. */
    public void eatAphids(ServerLevel level, BlockPos pos) {
        Aphids.get(level).remove(pos);
        if (++meals < MEALS_TO_BREED) return;
        meals = 0;
        if (level.getEntitiesOfClass(Ladybug.class, getBoundingBox().inflate(16)).size() >= LOCAL_LIMIT) return;
        // Born where the parent stands: its block position is the farmland itself, which suffocates.
        Ladybug child = Entomia.LADYBUG.get().create(level);
        if (child == null) return;
        child.moveTo(getX(), getY(), getZ(), getYRot(), 0);
        // The yellow form runs in the family.
        child.setYellow(random.nextFloat() < (isYellow() ? 0.25F : YELLOW_CHANCE));
        if (isPersistenceRequired()) child.setPersistenceRequired();
        level.addFreshEntity(child);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Meals", meals);
        tag.putBoolean("Yellow", isYellow());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        meals = tag.getInt("Meals");
        setYellow(tag.getBoolean("Yellow"));
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Spider.class, 5, 1.2, 1.5));
        goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        goalSelector.addGoal(2, new EatAphidsGoal());
        goalSelector.addGoal(3, new MoveToBlockGoal(this, 1.0, 6, 2) {
            @Override
            protected boolean isValidTarget(LevelReader level, BlockPos pos) {
                return level.getBlockState(pos).is(BlockTags.FLOWERS);
            }

            @Override
            public BlockPos getMoveToTarget() {
                return blockPos;
            }
        });
        goalSelector.addGoal(4, new LowFlightGoal());
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(Items.GLASS_BOTTLE)) return super.mobInteract(player, hand);
        if (!level().isClientSide) {
            ItemStack jar = new ItemStack(Entomia.LADYBUG_JAR.get());
            jar.set(DataComponents.CUSTOM_NAME, getCustomName());
            if (isYellow()) jar.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(1));
            playSound(SoundEvents.BOTTLE_FILL);
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, jar));
            discard();
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    private class EatAphidsGoal extends MoveToBlockGoal {
        EatAphidsGoal() {
            super(Ladybug.this, 1.2, 8, 2);
        }

        // Paths stop one block short, so eating reaches from the neighbouring block.
        @Override
        public double acceptedDistance() {
            return 1.7;
        }

        @Override
        protected int nextStartTick(PathfinderMob mob) {
            return reducedTickDelay(40);
        }

        @Override
        protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            return level instanceof ServerLevel server && Aphids.get(server).has(pos);
        }

        @Override
        public BlockPos getMoveToTarget() {
            return blockPos;
        }

        @Override
        public void tick() {
            super.tick();
            if (isReachedTarget() && level() instanceof ServerLevel server && Aphids.get(server).has(blockPos)) {
                eatAphids(server, blockPos);
            }
        }
    }
}

package net.vinetwigs.entomia;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.phys.Vec3;

/** A sign of a healthy spot: wet, and free of artificial light. Gone by day. */
public class Firefly extends FlyingInsect {
    public Firefly(EntityType<? extends Firefly> type, Level level) {
        super(type, level);
        // Stays airborne instead of dropping when idle.
        moveControl = new FlyingMoveControl(this, 20, true);
        setNoGravity(true);
    }

    public static boolean canSpawnNearWater(EntityType<? extends Mob> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return Moth.canSpawnAtNight(type, level, reason, pos, random) && level.getBrightness(LightLayer.BLOCK, pos) <= 3
                && BlockPos.betweenClosedStream(pos.offset(-6, -2, -6), pos.offset(6, 0, 6))
                        .anyMatch(near -> level.getFluidState(near).is(FluidTags.WATER));
    }

    /** Each one flashes on its own rhythm. */
    public boolean isGlowing() {
        return (tickCount + getId() * 37) % 50 < 20;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new DriftGoal());
    }

    /** Picks a new spot almost as soon as it reaches one, a bit above the ground. */
    private class DriftGoal extends LowFlightGoal {
        DriftGoal() {
            setInterval(5);
        }

        @Override
        protected Vec3 getPosition() {
            Vec3 ground = super.getPosition();
            return ground == null ? null : ground.add(0, 0.5 + random.nextFloat() * 1.5, 0);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (level().isDay() && !isPersistenceRequired() && random.nextInt(100) == 0) discard();
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(Items.GLASS_BOTTLE)) return super.mobInteract(player, hand);
        if (!level().isClientSide) {
            playSound(SoundEvents.BOTTLE_FILL);
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Entomia.FIREFLY_BOTTLE.get())));
            discard();
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }
}

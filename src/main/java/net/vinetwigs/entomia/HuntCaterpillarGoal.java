package net.vinetwigs.entomia;

import java.util.EnumSet;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

/** Chickens peck caterpillars: the natural answer to a chewed field. */
public class HuntCaterpillarGoal extends Goal {
    private final PathfinderMob hunter;
    private Caterpillar prey;

    public HuntCaterpillarGoal(PathfinderMob hunter) {
        this.hunter = hunter;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (hunter.getRandom().nextInt(reducedTickDelay(100)) != 0) return false;
        prey = hunter.level().getEntitiesOfClass(Caterpillar.class, hunter.getBoundingBox().inflate(8, 2, 8))
                .stream().findFirst().orElse(null);
        return prey != null;
    }

    @Override
    public boolean canContinueToUse() {
        return prey.isAlive() && !hunter.getNavigation().isDone();
    }

    @Override
    public void start() {
        hunter.getNavigation().moveTo(prey, 1.0);
    }

    @Override
    public void tick() {
        if (hunter.distanceToSqr(prey) < 1.5) {
            hunter.playSound(SoundEvents.GENERIC_EAT, 0.5F, 1.4F);
            prey.discard();
        }
    }
}

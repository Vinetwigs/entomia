package net.vinetwigs.entomia;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ServerLevelData;

/** Sings at night, faster when it is warm, and falls silent shortly before rain. */
public class Cricket extends PathfinderMob {
    private static final int RAIN_WARNING = 2400;
    private int nextSong = 40;

    public Cricket(EntityType<? extends Cricket> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 2).add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.6));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0));
    }

    public boolean sensesRain() {
        ServerLevelData data = (ServerLevelData) level().getLevelData();
        // While clear weather is forced, the rain timer does not count down.
        return data.isRaining() || data.getClearWeatherTime() == 0 && data.getRainTime() < RAIN_WARNING;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (--nextSong > 0) return;
        // Warmer biome, quicker chirping.
        float warmth = Math.min(1.5F, Math.max(0, level().getBiome(blockPosition()).value().getBaseTemperature()));
        nextSong = (int) (140 - warmth * 50) + random.nextInt(40);
        if (level().isNight() && !sensesRain()) {
            level().playSound(null, this, Entomia.CRICKET_SONG.get(), SoundSource.AMBIENT, 0.7F, 0.95F + warmth * 0.08F);
        }
    }
}

package net.vinetwigs.entomia;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Advancements that vanilla triggers cannot express: things the player witnesses. */
@EventBusSubscriber(modid = Entomia.MODID)
public class Discoveries {
    static void award(ServerPlayer player, String advancement, String criterion) {
        var holder = player.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(Entomia.MODID, advancement));
        if (holder != null) player.getAdvancements().award(holder, criterion);
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0 || player.isSpectator()) return;
        var near = player.getBoundingBox().inflate(5);
        for (Butterfly butterfly : player.level().getEntitiesOfClass(Butterfly.class, near)) {
            award(player, "butterfly", "seen");
            award(player, "all_butterflies", butterfly.species().id);
        }
        // Night, crickets around, and they know what is coming.
        if (player.level().isNight() && !player.level().isRaining()
                && player.level().getEntitiesOfClass(Cricket.class, near.inflate(7)).stream().anyMatch(Cricket::sensesRain)) {
            award(player, "weather_cricket", "heard");
        }
    }
}

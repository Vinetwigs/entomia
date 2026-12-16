package net.vinetwigs.entomia;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Earthworms (hoeing, bait) and the dung left by grazing animals. */
@EventBusSubscriber(modid = Entomia.MODID)
public class SoilEvents {
    @SubscribeEvent
    static void onTill(BlockEvent.BlockToolModificationEvent event) {
        if (event.isSimulated() || event.getItemAbility() != ItemAbilities.HOE_TILL
                || !(event.getLevel() instanceof ServerLevel level) || !event.getState().is(BlockTags.DIRT)) return;
        BlockPos pos = event.getPos();
        if (!level.getBlockState(pos.above()).isAir()) return;
        // Worms come up in wet soil.
        boolean wet = BlockPos.betweenClosedStream(pos.offset(-4, 0, -4), pos.offset(4, 1, 4))
                .anyMatch(near -> level.getFluidState(near).is(FluidTags.WATER));
        float chance = level.isRainingAt(pos.above()) ? 0.35F : wet ? 0.2F : 0.05F;
        if (level.random.nextFloat() < chance) Block.popResource(level, pos.above(), new ItemStack(Entomia.EARTHWORM.get()));
    }

    @SubscribeEvent
    static void onFished(ItemFishedEvent event) {
        Player player = event.getEntity();
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack bait = player.getItemInHand(hand);
            if (!bait.is(Entomia.EARTHWORM.get()) && !bait.is(Entomia.MOTH_ITEM.get())) continue;
            var hook = event.getHookEntity();
            event.getDrops().stream().filter(drop -> drop.is(ItemTags.FISHES)).findFirst().ifPresent(fish -> {
                bait.consume(1, player);
                if (hook.getRandom().nextBoolean()) {
                    var towards = player.position().subtract(hook.position());
                    hook.level().addFreshEntity(new ItemEntity(hook.level(), hook.getX(), hook.getY(), hook.getZ(), fish.copy(),
                            towards.x * 0.1, towards.y * 0.1 + Math.sqrt(towards.length()) * 0.08, towards.z * 0.1));
                }
            });
            return;
        }
    }

    @SubscribeEvent
    static void onAnimalTick(EntityTickEvent.Post event) {
        var animal = event.getEntity();
        if (!(animal instanceof Cow || animal instanceof Sheep || animal instanceof Pig || animal instanceof AbstractHorse)
                || !(animal.level() instanceof ServerLevel level) || !animal.onGround()
                || level.random.nextInt(Config.DUNG_INTERVAL.get()) != 0
                || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        dropDung(level, animal.blockPosition());
    }

    /** Places a pat, unless the pasture is already littered, and may draw beetles to it. */
    static void dropDung(ServerLevel level, BlockPos pos) {
        if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.below()).is(BlockTags.DIRT)) return;
        long nearby = BlockPos.betweenClosedStream(pos.offset(-8, -2, -8), pos.offset(8, 2, 8))
                .filter(near -> level.getBlockState(near).is(Entomia.DUNG_PAT.get())).count();
        if (nearby >= 4) return;
        level.setBlockAndUpdate(pos, Entomia.DUNG_PAT.get().defaultBlockState());

        // Beetles smell it from afar.
        var area = new net.minecraft.world.phys.AABB(pos).inflate(16);
        if (level.random.nextInt(3) == 0 && level.getEntitiesOfClass(DungBeetle.class, area).size() < 3) {
            BlockPos from = pos.offset(level.random.nextInt(9) - 4, 0, level.random.nextInt(9) - 4);
            if (level.getBlockState(from).isAir() && level.getBlockState(from.below()).is(BlockTags.DIRT)) {
                Entomia.DUNG_BEETLE.get().spawn(level, from, MobSpawnType.EVENT);
            }
        }
    }
}

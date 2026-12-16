package net.vinetwigs.entomia;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Entomia.MODID)
@PrefixGameTestTemplate(false)
public class EntomiaGameTests {
    private static final BlockPos CROP = new BlockPos(3, 2, 2);

    private static void plant(GameTestHelper helper) {
        for (int x = 1; x <= 3; x++) helper.setBlock(new BlockPos(x, 1, 2), Blocks.FARMLAND);
        helper.setBlock(CROP, Blocks.WHEAT);
        Aphids.get(helper.getLevel()).add(helper.absolutePos(CROP));
    }

    @GameTest(template = "empty")
    public static void aphidsSlowCrops(GameTestHelper helper) {
        plant(helper);
        BlockPos pos = helper.absolutePos(CROP);
        int grown = 0;
        for (int i = 0; i < 200; i++) {
            if (CommonHooks.canCropGrow(helper.getLevel(), pos, helper.getBlockState(CROP), true)) grown++;
        }
        helper.assertTrue(grown > 0 && grown < 100, "infested crop grew " + grown + "/200 times");
        Aphids.get(helper.getLevel()).remove(pos);
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void ladybugEatsAphids(GameTestHelper helper) {
        plant(helper);
        helper.spawn(Entomia.LADYBUG.get(), new BlockPos(1, 2, 2));
        helper.succeedWhen(() -> helper.assertTrue(!Aphids.get(helper.getLevel()).has(helper.absolutePos(CROP)), "aphids still there"));
    }

    @GameTest(template = "empty")
    public static void infestedHarvestIsForgotten(GameTestHelper helper) {
        plant(helper);
        helper.getLevel().destroyBlock(helper.absolutePos(CROP), true, helper.makeMockPlayer(GameType.SURVIVAL));
        helper.assertTrue(!Aphids.get(helper.getLevel()).has(helper.absolutePos(CROP)), "aphids survived the harvest");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void offspringOnFarmlandSurvives(GameTestHelper helper) {
        plant(helper);
        Ladybug parent = helper.spawn(Entomia.LADYBUG.get(), new BlockPos(1, 2, 2));
        helper.runAfterDelay(20, () -> {
            for (int i = 0; i < 4; i++) parent.eatAphids(helper.getLevel(), helper.absolutePos(CROP));
        });
        helper.runAfterDelay(80, () -> {
            var bugs = helper.getLevel().getEntitiesOfClass(Ladybug.class,
                    new net.minecraft.world.phys.AABB(helper.absolutePos(CROP)).inflate(12));
            helper.assertTrue(bugs.size() >= 2 && bugs.stream().allMatch(b -> b.getHealth() == b.getMaxHealth()),
                    "offspring missing or hurt: " + bugs.size());
            helper.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void chrysalisBecomesSameSpecies(GameTestHelper helper) {
        Caterpillar caterpillar = helper.spawn(Entomia.CATERPILLAR.get(), new BlockPos(2, 2, 2));
        caterpillar.setSpecies(Species.MONARCH);
        caterpillar.setStageTicks(Caterpillar.STAGE_TICKS - 5);
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(caterpillar.isPupa(), "no chrysalis");
            caterpillar.setStageTicks(Caterpillar.STAGE_TICKS - 5);
        });
        helper.succeedWhen(() -> helper.assertTrue(helper.getLevel()
                .getEntitiesOfClass(Butterfly.class, caterpillar.getBoundingBox().inflate(8)).stream()
                .anyMatch(b -> b.species() == Species.MONARCH), "no monarch"));
    }

    @GameTest(template = "empty")
    public static void butterflyLaysOnHostPlant(GameTestHelper helper) {
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.FARMLAND);
        helper.setBlock(new BlockPos(2, 2, 2), Blocks.CARROTS);
        Butterfly butterfly = helper.spawn(Entomia.BUTTERFLY.get(), new BlockPos(2, 3, 2));
        butterfly.setSpecies(Species.SWALLOWTAIL);
        helper.assertTrue(butterfly.layEgg(helper.getLevel()), "no egg laid");
        helper.assertEntityPresent(Entomia.CATERPILLAR.get());
        helper.assertTrue(!butterfly.layEgg(helper.getLevel()), "second egg on the same block");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 600)
    public static void beetleBuriesDung(GameTestHelper helper) {
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) helper.setBlock(new BlockPos(x, 1, z), Blocks.DIRT);
        }
        BlockPos dung = new BlockPos(3, 2, 2);
        // Placed directly: dropDung may call in a second beetle that steals the pat.
        helper.setBlock(dung, Entomia.DUNG_PAT.get());
        helper.assertBlockPresent(Entomia.DUNG_PAT.get(), dung);
        DungBeetle beetle = helper.spawn(Entomia.DUNG_BEETLE.get(), new BlockPos(1, 2, 2));
        boolean[] carried = {false};
        helper.onEachTick(() -> carried[0] |= beetle.isCarrying());
        helper.succeedWhen(() -> {
            helper.assertBlockNotPresent(Entomia.DUNG_PAT.get(), dung);
            helper.assertTrue(carried[0] && !beetle.isCarrying(), "ball not buried yet");
        });
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void trapCatchesMoth(GameTestHelper helper) {
        BlockPos trap = new BlockPos(2, 2, 2);
        // A floor, or the moth drops out of reach before the trap looks around.
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
        }
        helper.setBlock(trap, Entomia.MOTH_TRAP.get());
        helper.spawn(Entomia.MOTH.get(), new BlockPos(3, 2, 2));
        helper.succeedWhen(() -> helper.assertBlockProperty(trap, MothTrapBlock.MOTHS, 1));
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void spawnerPutsInsectsOnTheSurface(GameTestHelper helper) {
        var origin = helper.absolutePos(new BlockPos(2, 2, 2));
        var level = helper.getLevel();
        // The test world is flat grass, so any loaded column around the test will do.
        var anywhere = new InsectSpawner.Entry(Entomia.LADYBUG, net.minecraft.tags.BiomeTags.IS_OVERWORLD, 100,
                (where, pos) -> pos);
        helper.succeedWhen(() -> {
            InsectSpawner.attempt(level, origin, anywhere);
            var bugs = level.getEntitiesOfClass(Ladybug.class, new net.minecraft.world.phys.AABB(origin).inflate(60, 80, 60),
                    bug -> !bug.blockPosition().closerThan(origin, 11));
            helper.assertTrue(!bugs.isEmpty(), "nothing spawned");
        });
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void cicadaClingsToTrunk(GameTestHelper helper) {
        for (int y = 1; y <= 3; y++) helper.setBlock(new BlockPos(2, y, 2), Blocks.OAK_LOG);
        Cicada cicada = helper.spawn(Entomia.CICADA.get(), new BlockPos(3, 2, 2));
        helper.runAfterDelay(40, () -> {
            double fromTrunk = cicada.getX() - helper.absolutePos(new BlockPos(3, 2, 2)).getX();
            helper.assertTrue(cicada.isNoGravity() && fromTrunk < 0.2, "not on the trunk: " + fromTrunk);
            helper.assertTrue(cicada.getHealth() == cicada.getMaxHealth(), "hurt by the trunk");
            helper.setBlock(new BlockPos(2, 2, 2), Blocks.AIR);
        });
        helper.runAfterDelay(50, () -> {
            helper.assertTrue(!cicada.isAlive(), "survived its trunk");
            helper.succeed();
        });
    }

    // A malformed advancement is dropped with only a log line, so check they all loaded.
    @GameTest(template = "empty")
    public static void advancementsLoad(GameTestHelper helper) {
        var advancements = helper.getLevel().getServer().getAdvancements();
        for (String name : new String[] {"root", "aphids", "ladybug", "yellow_ladybug", "butterfly", "all_butterflies", "earthworm", "dung", "moth_trap", "moth", "firefly", "weather_cricket"}) {
            var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Entomia.MODID, name);
            helper.assertTrue(advancements.get(id) != null, "missing advancement " + name);
        }
        helper.succeed();
    }
}

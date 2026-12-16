package net.vinetwigs.entomia;

import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Entomia.MODID)
public class Entomia {
    public static final String MODID = "entomia";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Ladybug>> LADYBUG = ENTITIES.register("ladybug",
            () -> EntityType.Builder.of(Ladybug::new, MobCategory.AMBIENT).sized(0.3F, 0.2F).eyeHeight(0.1F).build("ladybug"));
    public static final DeferredHolder<EntityType<?>, EntityType<Butterfly>> BUTTERFLY = ENTITIES.register("butterfly",
            () -> EntityType.Builder.of(Butterfly::new, MobCategory.AMBIENT).sized(0.4F, 0.2F).eyeHeight(0.1F).build("butterfly"));
    public static final DeferredHolder<EntityType<?>, EntityType<Caterpillar>> CATERPILLAR = ENTITIES.register("caterpillar",
            () -> EntityType.Builder.of(Caterpillar::new, MobCategory.MISC).sized(0.3F, 0.2F).eyeHeight(0.1F).build("caterpillar"));
    public static final DeferredItem<Item> BUTTERFLY_SPAWN_EGG = ITEMS.register("butterfly_spawn_egg",
            () -> new DeferredSpawnEggItem(BUTTERFLY, 0xE8791F, 0x231D22, new Item.Properties()));
    public static final DeferredBlock<DungPatBlock> DUNG_PAT = BLOCKS.register("dung_pat",
            () -> new DungPatBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instabreak().sound(SoundType.MUD)
                    .noCollission().randomTicks().pushReaction(PushReaction.DESTROY)));
    public static final DeferredItem<BlockItem> DUNG = ITEMS.registerSimpleBlockItem("dung", DUNG_PAT);
    public static final DeferredItem<Item> EARTHWORM = ITEMS.registerSimpleItem("earthworm", new Item.Properties());
    public static final DeferredHolder<EntityType<?>, EntityType<DungBeetle>> DUNG_BEETLE = ENTITIES.register("dung_beetle",
            () -> EntityType.Builder.of(DungBeetle::new, MobCategory.AMBIENT).sized(0.35F, 0.2F).eyeHeight(0.1F).build("dung_beetle"));
    public static final DeferredItem<Item> DUNG_BEETLE_SPAWN_EGG = ITEMS.register("dung_beetle_spawn_egg",
            () -> new DeferredSpawnEggItem(DUNG_BEETLE, 0x252A3D, 0x6B4A2C, new Item.Properties()));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> APHID = PARTICLES.register("aphid",
            () -> new SimpleParticleType(false));
    public static final DeferredItem<Item> LADYBUG_JAR = ITEMS.register("ladybug_jar",
            () -> new LadybugJarItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> LADYBUG_SPAWN_EGG = ITEMS.register("ladybug_spawn_egg",
            () -> new DeferredSpawnEggItem(LADYBUG, 0xB8332A, 0x211C22, new Item.Properties()));

    public Entomia(IEventBus bus, ModContainer container) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        PARTICLES.register(bus);
        bus.addListener((EntityAttributeCreationEvent event) -> {
            event.put(LADYBUG.get(), FlyingInsect.createAttributes().build());
            event.put(BUTTERFLY.get(), FlyingInsect.createAttributes().build());
            event.put(CATERPILLAR.get(), Caterpillar.createAttributes().build());
            event.put(DUNG_BEETLE.get(), DungBeetle.createAttributes().build());
        });
        bus.addListener((RegisterSpawnPlacementsEvent event) -> {
            event.register(LADYBUG.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    FlyingInsect::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
            event.register(BUTTERFLY.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    FlyingInsect::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        });
        bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
                event.accept(LADYBUG_SPAWN_EGG);
                event.accept(BUTTERFLY_SPAWN_EGG);
                event.accept(DUNG_BEETLE_SPAWN_EGG);
            }
            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) event.accept(LADYBUG_JAR);
            if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
                event.accept(EARTHWORM);
                event.accept(DUNG);
            }
        });
        NeoForge.EVENT_BUS.addListener((EntityJoinLevelEvent event) -> {
            if (event.getEntity() instanceof Spider spider) {
                spider.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(spider, Ladybug.class, 100, true, false, null));
            }
            if (event.getEntity() instanceof Chicken chicken) {
                chicken.goalSelector.addGoal(3, new HuntCaterpillarGoal(chicken));
            }
        });
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}

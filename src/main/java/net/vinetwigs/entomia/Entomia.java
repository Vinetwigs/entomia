package net.vinetwigs.entomia;

import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Entomia.MODID)
public class Entomia {
    public static final String MODID = "entomia";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Ladybug>> LADYBUG = ENTITIES.register("ladybug",
            () -> EntityType.Builder.of(Ladybug::new, MobCategory.MISC).sized(0.3F, 0.2F).eyeHeight(0.1F).build("ladybug"));
    public static final DeferredHolder<EntityType<?>, EntityType<Butterfly>> BUTTERFLY = ENTITIES.register("butterfly",
            () -> EntityType.Builder.of(Butterfly::new, MobCategory.MISC).sized(0.4F, 0.2F).eyeHeight(0.1F).build("butterfly"));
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
            () -> EntityType.Builder.of(DungBeetle::new, MobCategory.MISC).sized(0.35F, 0.2F).eyeHeight(0.1F).build("dung_beetle"));
    public static final DeferredItem<Item> DUNG_BEETLE_SPAWN_EGG = ITEMS.register("dung_beetle_spawn_egg",
            () -> new DeferredSpawnEggItem(DUNG_BEETLE, 0x252A3D, 0x6B4A2C, new Item.Properties()));
    public static final DeferredHolder<EntityType<?>, EntityType<Moth>> MOTH = ENTITIES.register("moth",
            () -> EntityType.Builder.of(Moth::new, MobCategory.MISC).sized(0.35F, 0.2F).eyeHeight(0.1F).build("moth"));
    public static final DeferredItem<Item> MOTH_SPAWN_EGG = ITEMS.register("moth_spawn_egg",
            () -> new DeferredSpawnEggItem(MOTH, 0xD9CFB8, 0x7D6D58, new Item.Properties()));
    public static final DeferredHolder<EntityType<?>, EntityType<Firefly>> FIREFLY = ENTITIES.register("firefly",
            () -> EntityType.Builder.of(Firefly::new, MobCategory.MISC).sized(0.2F, 0.2F).eyeHeight(0.1F).build("firefly"));
    public static final DeferredItem<Item> FIREFLY_SPAWN_EGG = ITEMS.register("firefly_spawn_egg",
            () -> new DeferredSpawnEggItem(FIREFLY, 0x231D22, 0xE8FF7A, new Item.Properties()));
    public static final DeferredBlock<MothTrapBlock> MOTH_TRAP = BLOCKS.register("moth_trap",
            () -> new MothTrapBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.8F).sound(SoundType.LANTERN)
                    .lightLevel(state -> 12).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> FIREFLY_JAR = BLOCKS.register("firefly_jar",
            () -> new Block(BlockBehaviour.Properties.of().instabreak().sound(SoundType.GLASS).lightLevel(state -> 10).noOcclusion()
                    .pushReaction(PushReaction.DESTROY)) {
                @Override
                protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
                    return Block.box(5, 0, 5, 11, 11, 11);
                }
            });
    public static final DeferredItem<BlockItem> MOTH_TRAP_ITEM = ITEMS.registerSimpleBlockItem("moth_trap", MOTH_TRAP);
    public static final DeferredItem<BlockItem> FIREFLY_BOTTLE = ITEMS.registerSimpleBlockItem("firefly_bottle", FIREFLY_JAR);
    public static final DeferredItem<Item> MOTH_ITEM = ITEMS.registerSimpleItem("moth", new Item.Properties());
    public static final DeferredHolder<EntityType<?>, EntityType<Cricket>> CRICKET = ENTITIES.register("cricket",
            () -> EntityType.Builder.of(Cricket::new, MobCategory.MISC).sized(0.25F, 0.2F).eyeHeight(0.1F).build("cricket"));
    public static final DeferredItem<Item> CRICKET_SPAWN_EGG = ITEMS.register("cricket_spawn_egg",
            () -> new DeferredSpawnEggItem(CRICKET, 0x3A2C1C, 0x8A6A3C, new Item.Properties()));
    public static final DeferredHolder<SoundEvent, SoundEvent> CRICKET_SONG = SOUNDS.register("cricket",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MODID, "cricket")));
    public static final DeferredHolder<EntityType<?>, EntityType<Cicada>> CICADA = ENTITIES.register("cicada",
            () -> EntityType.Builder.of(Cicada::new, MobCategory.MISC).sized(0.2F, 0.35F).eyeHeight(0.1F).build("cicada"));
    public static final DeferredItem<Item> CICADA_SPAWN_EGG = ITEMS.register("cicada_spawn_egg",
            () -> new DeferredSpawnEggItem(CICADA, 0x4D5A33, 0xD8E2DF, new Item.Properties()));
    public static final DeferredHolder<SoundEvent, SoundEvent> CICADA_SONG = SOUNDS.register("cicada",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MODID, "cicada")));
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
        SOUNDS.register(bus);
        bus.addListener((EntityAttributeCreationEvent event) -> {
            event.put(LADYBUG.get(), FlyingInsect.createAttributes().build());
            event.put(BUTTERFLY.get(), FlyingInsect.createAttributes().build());
            event.put(CATERPILLAR.get(), Caterpillar.createAttributes().build());
            event.put(DUNG_BEETLE.get(), DungBeetle.createAttributes().build());
            event.put(CRICKET.get(), Cricket.createAttributes().build());
            event.put(CICADA.get(), Cicada.createAttributes().build());
            event.put(MOTH.get(), FlyingInsect.createAttributes().build());
            event.put(FIREFLY.get(), FlyingInsect.createAttributes().build());
        });
        bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
                event.accept(LADYBUG_SPAWN_EGG);
                event.accept(BUTTERFLY_SPAWN_EGG);
                event.accept(DUNG_BEETLE_SPAWN_EGG);
                event.accept(MOTH_SPAWN_EGG);
                event.accept(FIREFLY_SPAWN_EGG);
                event.accept(CRICKET_SPAWN_EGG);
                event.accept(CICADA_SPAWN_EGG);
            }
            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) event.accept(LADYBUG_JAR);
            if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
                event.accept(EARTHWORM);
                event.accept(DUNG);
                event.accept(MOTH_ITEM);
            }
            if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
                event.accept(MOTH_TRAP_ITEM);
                event.accept(FIREFLY_BOTTLE);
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

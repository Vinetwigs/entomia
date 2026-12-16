package net.vinetwigs.entomia.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.vinetwigs.entomia.Butterfly;
import net.vinetwigs.entomia.Caterpillar;
import net.vinetwigs.entomia.DungBeetle;
import net.vinetwigs.entomia.Cricket;
import net.vinetwigs.entomia.Cicada;
import net.vinetwigs.entomia.Entomia;
import net.vinetwigs.entomia.Firefly;
import net.vinetwigs.entomia.Moth;
import net.vinetwigs.entomia.Ladybug;

@EventBusSubscriber(modid = Entomia.MODID, value = Dist.CLIENT)
public class EntomiaClient {
    private static final ModelLayerLocation LADYBUG = new ModelLayerLocation(id("ladybug"), "main");

    private static final ModelLayerLocation BUTTERFLY = new ModelLayerLocation(id("butterfly"), "main");
    private static final ModelLayerLocation CATERPILLAR = new ModelLayerLocation(id("caterpillar"), "main");

    private static final ModelLayerLocation DUNG_BEETLE = new ModelLayerLocation(id("dung_beetle"), "main");

    private static final ModelLayerLocation MOTH = new ModelLayerLocation(id("moth"), "main");

    private static final ModelLayerLocation FIREFLY = new ModelLayerLocation(id("firefly"), "main");

    private static final ModelLayerLocation CRICKET = new ModelLayerLocation(id("cricket"), "main");

    private static final ModelLayerLocation CICADA = new ModelLayerLocation(id("cicada"), "main");

    @SubscribeEvent
    static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LADYBUG, LadybugModel::createBodyLayer);
        event.registerLayerDefinition(CICADA, CicadaModel::createBodyLayer);
        event.registerLayerDefinition(CRICKET, CricketModel::createBodyLayer);
        event.registerLayerDefinition(FIREFLY, FireflyModel::createBodyLayer);
        event.registerLayerDefinition(MOTH, MothModel::createBodyLayer);
        event.registerLayerDefinition(BUTTERFLY, ButterflyModel::createBodyLayer);
        event.registerLayerDefinition(CATERPILLAR, CaterpillarModel::createBodyLayer);
        event.registerLayerDefinition(DUNG_BEETLE, DungBeetleModel::createBodyLayer);
    }

    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Entomia.LADYBUG.get(), LadybugRenderer::new);
        event.registerEntityRenderer(Entomia.CICADA.get(), CicadaRenderer::new);
        event.registerEntityRenderer(Entomia.CRICKET.get(), CricketRenderer::new);
        event.registerEntityRenderer(Entomia.FIREFLY.get(), FireflyRenderer::new);
        event.registerEntityRenderer(Entomia.MOTH.get(), MothRenderer::new);
        event.registerEntityRenderer(Entomia.BUTTERFLY.get(), ButterflyRenderer::new);
        event.registerEntityRenderer(Entomia.CATERPILLAR.get(), CaterpillarRenderer::new);
        event.registerEntityRenderer(Entomia.DUNG_BEETLE.get(), DungBeetleRenderer::new);
    }

    @SubscribeEvent
    static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(Entomia.APHID.get(), sprites -> (type, level, x, y, z, dx, dy, dz) ->
                new AphidParticle(level, x, y, z, sprites));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Entomia.MODID, path);
    }

    private static class LadybugRenderer extends MobRenderer<Ladybug, LadybugModel> {
        LadybugRenderer(EntityRendererProvider.Context context) {
            super(context, new LadybugModel(context.bakeLayer(LADYBUG)), 0.12F);
        }

        @Override
        protected void scale(Ladybug ladybug, PoseStack pose, float partialTick) {
            pose.scale(0.6F, 0.6F, 0.6F);
        }

        @Override
        public ResourceLocation getTextureLocation(Ladybug ladybug) {
            return id(ladybug.isYellow() ? "textures/entity/ladybug_yellow.png" : "textures/entity/ladybug.png");
        }
    }

    private static class ButterflyRenderer extends MobRenderer<Butterfly, ButterflyModel> {
        ButterflyRenderer(EntityRendererProvider.Context context) {
            super(context, new ButterflyModel(context.bakeLayer(BUTTERFLY)), 0.15F);
        }

        @Override
        protected void scale(Butterfly insect, PoseStack pose, float partialTick) {
            pose.scale(0.8F, 0.8F, 0.8F);
        }

        @Override
        public ResourceLocation getTextureLocation(Butterfly insect) {
            return id("textures/entity/butterfly/" + insect.species().id + ".png");
        }
    }

    private static class CaterpillarRenderer extends MobRenderer<Caterpillar, CaterpillarModel> {
        CaterpillarRenderer(EntityRendererProvider.Context context) {
            super(context, new CaterpillarModel(context.bakeLayer(CATERPILLAR)), 0.1F);
        }

        @Override
        protected void scale(Caterpillar insect, PoseStack pose, float partialTick) {
            pose.scale(0.7F, 0.7F, 0.7F);
        }

        @Override
        public ResourceLocation getTextureLocation(Caterpillar insect) {
            return id("textures/entity/caterpillar/" + insect.species().id + ".png");
        }
    }

    private static class DungBeetleRenderer extends MobRenderer<DungBeetle, DungBeetleModel> {
        DungBeetleRenderer(EntityRendererProvider.Context context) {
            super(context, new DungBeetleModel(context.bakeLayer(DUNG_BEETLE)), 0.15F);
        }

        @Override
        protected void scale(DungBeetle beetle, PoseStack pose, float partialTick) {
            pose.scale(0.7F, 0.7F, 0.7F);
        }

        @Override
        public ResourceLocation getTextureLocation(DungBeetle beetle) {
            return id("textures/entity/dung_beetle.png");
        }
    }

    private static class MothRenderer extends MobRenderer<Moth, MothModel> {
        MothRenderer(EntityRendererProvider.Context context) {
            super(context, new MothModel(context.bakeLayer(MOTH)), 0.12F);
        }

        @Override
        protected void scale(Moth insect, PoseStack pose, float partialTick) {
            pose.scale(0.7F, 0.7F, 0.7F);
        }

        @Override
        public ResourceLocation getTextureLocation(Moth insect) {
            return id("textures/entity/moth.png");
        }
    }

    private static class FireflyRenderer extends MobRenderer<Firefly, FireflyModel> {
        FireflyRenderer(EntityRendererProvider.Context context) {
            super(context, new FireflyModel(context.bakeLayer(FIREFLY)), 0.0F);
            addLayer(new FireflyGlow(this));
        }

        @Override
        protected void scale(Firefly insect, PoseStack pose, float partialTick) {
            pose.scale(0.8F, 0.8F, 0.8F);
        }

        @Override
        public ResourceLocation getTextureLocation(Firefly insect) {
            return id("textures/entity/firefly.png");
        }
    }

    /** Draws the lantern alone, unaffected by darkness. */
    private static class FireflyGlow extends RenderLayer<Firefly, FireflyModel> {
        FireflyGlow(RenderLayerParent<Firefly, FireflyModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, Firefly firefly, float limbSwing,
                float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
            if (!firefly.isGlowing()) return;
            getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(id("textures/entity/firefly_glow.png"))),
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
    }

    private static class CricketRenderer extends MobRenderer<Cricket, CricketModel> {
        CricketRenderer(EntityRendererProvider.Context context) {
            super(context, new CricketModel(context.bakeLayer(CRICKET)), 0.1F);
        }

        @Override
        protected void scale(Cricket insect, PoseStack pose, float partialTick) {
            pose.scale(0.8F, 0.8F, 0.8F);
        }

        @Override
        public ResourceLocation getTextureLocation(Cricket insect) {
            return id("textures/entity/cricket.png");
        }
    }

    private static class CicadaRenderer extends MobRenderer<Cicada, CicadaModel> {
        CicadaRenderer(EntityRendererProvider.Context context) {
            super(context, new CicadaModel(context.bakeLayer(CICADA)), 0.1F);
        }

        @Override
        protected void scale(Cicada insect, PoseStack pose, float partialTick) {
            pose.scale(0.8F, 0.8F, 0.8F);
        }

        @Override
        public ResourceLocation getTextureLocation(Cicada insect) {
            return id("textures/entity/cicada.png");
        }
    }

    private static class AphidParticle extends TextureSheetParticle {
        AphidParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
            super(level, x, y, z);
            pickSprite(sprites);
            lifetime = 21;
            quadSize = 0.07F;
            hasPhysics = false;
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
        }
    }
}

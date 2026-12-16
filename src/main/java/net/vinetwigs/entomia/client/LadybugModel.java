package net.vinetwigs.entomia.client;

import java.util.EnumSet;
import java.util.Set;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.core.Direction;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.vinetwigs.entomia.Ladybug;

/** Exported from art/ladybug.bbmodel. */
public class LadybugModel extends HierarchicalModel<Ladybug> {
    // A flat box draws two coplanar faces that flicker; one is enough, the render type is double sided.
    private static final Set<Direction> ONE_SIDE = EnumSet.of(Direction.UP);
    private final ModelPart root;

    public LadybugModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(14, 18).addBox(-2, -2, -1.5F, 4, 2, 5),
                PartPose.offset(0, 24, 0));
        root.addOrReplaceChild("right_elytron", CubeListBuilder.create().texOffs(0, 0).addBox(-3, 0, 0, 3, 3, 6),
                PartPose.offset(0, 21, -2));
        root.addOrReplaceChild("left_elytron", CubeListBuilder.create().texOffs(0, 9).addBox(0, 0, 0, 3, 3, 6),
                PartPose.offset(0, 21, -2));
        root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 25).addBox(-5, 0, 0, 5, 0, 6, ONE_SIDE),
                PartPose.offset(0, 21.5F, -1));
        root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 25).addBox(0, 0, 0, 5, 0, 6, ONE_SIDE),
                PartPose.offset(0, 21.5F, -1));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-1.5F, -1, -2, 3, 2, 2)
                .texOffs(4, 22).addBox(-1.5F, -2, -2, 1, 1, 1)
                .texOffs(4, 22).addBox(0.5F, -2, -2, 1, 1, 1), PartPose.offset(0, 23, -2));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Ladybug entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        boolean flying = !entity.onGround();
        // Elytra lift and spread, the membranous wings beneath them beat.
        float lift = flying ? 0.5F : 0;
        float spread = flying ? 0.9F : 0;
        float beat = Mth.sin(age * 2.5F) * 0.6F;
        ModelPart right = root.getChild("right_elytron");
        ModelPart left = root.getChild("left_elytron");
        right.xRot = left.xRot = lift;
        right.zRot = spread;
        left.zRot = -spread;
        ModelPart rightWing = root.getChild("right_wing");
        ModelPart leftWing = root.getChild("left_wing");
        rightWing.visible = leftWing.visible = flying;
        rightWing.zRot = beat;
        leftWing.zRot = -beat;
    }
}

package net.vinetwigs.entomia.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.vinetwigs.entomia.DungBeetle;

/** From art/dung_beetle.bbmodel. */
public class DungBeetleModel extends HierarchicalModel<DungBeetle> {
    private final ModelPart root;

    public DungBeetleModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2, -2, -1, 4, 2, 4)
                .texOffs(16, 0).addBox(-1.5F, -2, -3, 3, 2, 2)
                .texOffs(0, 6).addBox(-1, -1, -4, 2, 1, 1)
                .texOffs(8, 6).addBox(-0.5F, -2, -4, 1, 1, 1), PartPose.offset(0, 24, 0));
        // Pivot at the centre of the ball, so it can roll.
        root.addOrReplaceChild("ball", CubeListBuilder.create().texOffs(0, 8).addBox(-2, -2, -2, 4, 4, 4),
                PartPose.offset(0, 22, -6));
        return LayerDefinition.create(mesh, 32, 16);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(DungBeetle entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        ModelPart ball = root.getChild("ball");
        ball.visible = entity.isCarrying();
        ball.xRot = limbSwing * 2;
    }
}

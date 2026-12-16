package net.vinetwigs.entomia.client;

import java.util.EnumSet;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.vinetwigs.entomia.Butterfly;

/** From art/butterfly.bbmodel. */
public class ButterflyModel extends HierarchicalModel<Butterfly> {
    private final ModelPart root;

    public ButterflyModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 8).addBox(-0.5F, -1, -2, 1, 1, 5)
                .texOffs(12, 12).addBox(-0.5F, -1, -3, 1, 1, 1), PartPose.offset(0, 24, 0));
        // One face per wing: two coplanar faces would flicker.
        root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-6, 0, -4, 6, 0, 8, EnumSet.of(Direction.DOWN)), PartPose.offset(0, 23, 0));
        root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 0).mirror()
                .addBox(0, 0, -4, 6, 0, 8, EnumSet.of(Direction.DOWN)), PartPose.offset(0, 23, 0));
        return LayerDefinition.create(mesh, 16, 16);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Butterfly entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        // Fast flapping in the air, slow opening and closing while resting.
        float lift = entity.onGround() ? 0.7F + Mth.sin(age * 0.1F) * 0.6F : 0.2F + Mth.sin(age * 1.3F);
        root.getChild("right_wing").zRot = lift;
        root.getChild("left_wing").zRot = -lift;
    }
}

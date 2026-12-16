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
import net.vinetwigs.entomia.Firefly;

/** From art/firefly.bbmodel. */
public class FireflyModel extends HierarchicalModel<Firefly> {
    private final ModelPart root;

    public FireflyModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 4).addBox(-0.5F, -1, -1, 1, 1, 2)
                .texOffs(8, 4).addBox(-0.5F, -1, 1, 1, 1, 1), PartPose.offset(0, 24, 0));
        root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3, 0, -1, 3, 0, 3, EnumSet.of(Direction.DOWN)), PartPose.offset(0, 23, 0));
        root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 0).mirror()
                .addBox(0, 0, -1, 3, 0, 3, EnumSet.of(Direction.DOWN)), PartPose.offset(0, 23, 0));
        return LayerDefinition.create(mesh, 16, 16);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Firefly entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        float lift = entity.onGround() ? 0.1F : 0.2F + Mth.sin(age * 2.0F) * 0.8F;
        root.getChild("right_wing").zRot = lift;
        root.getChild("left_wing").zRot = -lift;
    }
}

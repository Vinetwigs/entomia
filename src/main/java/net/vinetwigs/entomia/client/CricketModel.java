package net.vinetwigs.entomia.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.vinetwigs.entomia.Cricket;

/** From art/cricket.bbmodel. */
public class CricketModel extends HierarchicalModel<Cricket> {
    private final ModelPart root;

    public CricketModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1, -2, -1, 2, 2, 4)
                .texOffs(0, 6).addBox(-1, -2, -2, 2, 2, 1)
                .texOffs(12, 0).addBox(-2, -3, 1, 1, 3, 1)
                .texOffs(12, 0).addBox(1, -3, 1, 1, 3, 1), PartPose.offset(0, 24, 0));
        return LayerDefinition.create(mesh, 16, 16);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Cricket entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
    }
}

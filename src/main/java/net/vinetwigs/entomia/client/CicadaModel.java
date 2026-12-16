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
import net.vinetwigs.entomia.Cicada;

/** From art/cicada.bbmodel: upright, belly towards the trunk in front of it. */
public class CicadaModel extends HierarchicalModel<Cicada> {
    private final ModelPart root;

    public CicadaModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1, -5, -1, 2, 5, 1)
                .texOffs(0, 6).addBox(-1.5F, -6, -1, 3, 1, 1)
                .texOffs(8, 0).addBox(-2.5F, -5, 0.2F, 5, 5, 0, EnumSet.of(Direction.NORTH)), PartPose.offset(0, 24, -1.4F));
        return LayerDefinition.create(mesh, 16, 16);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Cicada entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
    }
}

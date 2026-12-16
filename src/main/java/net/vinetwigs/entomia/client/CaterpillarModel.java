package net.vinetwigs.entomia.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.vinetwigs.entomia.Caterpillar;

/** From art/caterpillar.bbmodel. */
public class CaterpillarModel extends HierarchicalModel<Caterpillar> {
    private static final String[] BODY = {"head", "segment1", "segment2", "segment3"};
    private final ModelPart root;

    public CaterpillarModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        int[][] uv = {{8, 0}, {0, 0}, {0, 4}, {0, 0}};
        for (int i = 0; i < BODY.length; i++) {
            root.addOrReplaceChild(BODY[i], CubeListBuilder.create().texOffs(uv[i][0], uv[i][1]).addBox(-1, -2, -4 + i * 2, 2, 2, 2),
                    PartPose.offset(0, 24, 0));
        }
        // Spindle shaped chrysalis, leaning a little on its silk pad.
        root.addOrReplaceChild("pupa", CubeListBuilder.create()
                .texOffs(16, 10).addBox(-0.5F, -1, -0.5F, 1, 1, 1)
                .texOffs(16, 0).addBox(-1.5F, -4, -1.5F, 3, 3, 3)
                .texOffs(16, 6).addBox(-1, -6, -1, 2, 2, 2)
                .texOffs(16, 10).addBox(-0.5F, -7, -0.5F, 1, 1, 1),
                PartPose.offsetAndRotation(0, 24, 0, 0.15F, 0, 0));
        return LayerDefinition.create(mesh, 32, 16);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Caterpillar entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        boolean pupa = entity.isPupa();
        root.getChild("pupa").visible = pupa;
        for (int i = 0; i < BODY.length; i++) {
            ModelPart part = root.getChild(BODY[i]);
            part.visible = !pupa;
            // A slow ripple along the body, as if chewing.
            part.y = 24 - Math.max(0, Mth.sin(age * 0.15F - i)) * 0.5F;
        }
    }
}

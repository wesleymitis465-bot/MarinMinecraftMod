package dev.marincompanion.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;

/**
 * First hand-built Marin model: school uniform, long blonde hair, and pink tips
 * on the front and back strands.
 */
public final class MarinModel extends EntityModel<MarinRenderState> {
    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Head and face
        root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8),
                PartPose.ZERO);

        // Hair cap and long side locks. Pink end-cubes are separate so the
        // signature tips remain visible from the front and behind.
        root.addOrReplaceChild("hair_cap",
                CubeListBuilder.create().texOffs(32, 0).addBox(-4.5F, -9.2F, -4.5F, 9, 3, 9),
                PartPose.ZERO);
        root.addOrReplaceChild("front_left_hair",
                CubeListBuilder.create().texOffs(64, 0).addBox(-4.7F, -6.5F, -4.8F, 2, 8, 2),
                PartPose.ZERO);
        root.addOrReplaceChild("front_right_hair",
                CubeListBuilder.create().texOffs(64, 32).addBox(2.7F, -6.5F, -4.8F, 2, 8, 2),
                PartPose.ZERO);
        root.addOrReplaceChild("back_left_hair",
                CubeListBuilder.create().texOffs(96, 0).addBox(-4.7F, -6.5F, 2.8F, 2, 10, 2),
                PartPose.ZERO);
        root.addOrReplaceChild("back_right_hair",
                CubeListBuilder.create().texOffs(96, 32).addBox(2.7F, -6.5F, 2.8F, 2, 10, 2),
                PartPose.ZERO);

        root.addOrReplaceChild("front_left_tip",
                CubeListBuilder.create().texOffs(64, 64).addBox(-4.7F, -0.2F, -4.8F, 2, 2, 2),
                PartPose.ZERO);
        root.addOrReplaceChild("front_right_tip",
                CubeListBuilder.create().texOffs(64, 96).addBox(2.7F, -0.2F, -4.8F, 2, 2, 2),
                PartPose.ZERO);
        root.addOrReplaceChild("back_left_tip",
                CubeListBuilder.create().texOffs(96, 64).addBox(-4.7F, 1.8F, 2.8F, 2, 2, 2),
                PartPose.ZERO);
        root.addOrReplaceChild("back_right_tip",
                CubeListBuilder.create().texOffs(96, 96).addBox(2.7F, 1.8F, 2.8F, 2, 2, 2),
                PartPose.ZERO);

        // White blouse, navy school jacket, red tie and pleated dark skirt.
        root.addOrReplaceChild("blouse",
                CubeListBuilder.create().texOffs(0, 32).addBox(-4, 0, -2, 8, 12, 4),
                PartPose.ZERO);
        root.addOrReplaceChild("jacket_front",
                CubeListBuilder.create().texOffs(32, 32).addBox(-4.2F, 0.5F, -2.3F, 8.4F, 11, 1),
                PartPose.ZERO);
        root.addOrReplaceChild("tie",
                CubeListBuilder.create().texOffs(0, 64).addBox(-1, 1, -2.65F, 2, 5, 1),
                PartPose.ZERO);
        root.addOrReplaceChild("skirt",
                CubeListBuilder.create().texOffs(32, 64).addBox(-4.5F, 10.5F, -2.5F, 9, 5, 5),
                PartPose.ZERO);

        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(0, 96).addBox(-2, 0, -2, 4, 11, 4),
                PartPose.offset(-5, 1, 0));
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(32, 96).addBox(-2, 0, -2, 4, 11, 4),
                PartPose.offset(5, 1, 0));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2, 0, -2, 4, 12, 4),
                PartPose.offset(-2, 12, 0));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(32, 0).addBox(-2, 0, -2, 4, 12, 4),
                PartPose.offset(2, 12, 0));

        return LayerDefinition.create(mesh, 128, 128);
    }

    public MarinModel(ModelPart root) {
        super(root);
    }
}

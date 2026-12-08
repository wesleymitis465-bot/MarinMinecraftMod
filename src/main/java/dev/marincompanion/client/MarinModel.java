package dev.marincompanion.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Reference-based Marin model. The selected 64x64 skin is the actual texture
 * atlas; geometry adds a larger anime-inspired head, layered hair, side locks,
 * school collar/tie, skirt panels and separate limbs. All parts share a
 * continuous feet-to-head coordinate layout to prevent floating sections.
 */
public final class MarinModel extends EntityModel<MarinRenderState> {
    public MarinModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Head: slightly larger than a player head for an anime-inspired look.
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-3.65F, -7.3F, -3.55F, 7.3F, 7.3F, 7.1F,
                                new CubeDeformation(0.0F)),
                PartPose.offset(0, 0.0F, 0));

        // Hair cap and layered fringe use the skin's outer-head UV region.
        head.addOrReplaceChild("hair_cap",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-3.95F, -7.65F, -3.8F, 7.9F, 2.8F, 7.6F,
                                new CubeDeformation(0.08F)),
                PartPose.ZERO);
        head.addOrReplaceChild("fringe_center",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-1.35F, -5.75F, -4.02F, 2.7F, 2.15F, 0.55F),
                PartPose.ZERO);
        head.addOrReplaceChild("fringe_left",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-3.15F, -6.1F, -3.95F, 1.9F, 2.7F, 0.55F),
                PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.12F));
        head.addOrReplaceChild("fringe_right",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(1.25F, -6.0F, -3.95F, 1.9F, 2.55F, 0.55F),
                PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.12F));

        // Long front strands, with separate pink lower segments.
        addHairLock(head, "front_left", -3.5F, -4.3F, -3.15F, 1.05F, 5.7F, 1.0F, -0.10F);
        addHairLock(head, "front_right", 2.45F, -4.3F, -3.15F, 1.05F, 5.7F, 1.0F, 0.10F);
        // Long rear hair frames the back of the uniform.
        addHairLock(head, "back_left", -3.55F, -4.0F, 2.45F, 1.05F, 8.3F, 1.15F, -0.06F);
        addHairLock(head, "back_right", 2.5F, -4.0F, 2.45F, 1.05F, 8.3F, 1.15F, 0.06F);
        head.addOrReplaceChild("back_hair",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-3.25F, -4.9F, 2.8F, 6.5F, 7.0F, 1.0F,
                                new CubeDeformation(0.04F)),
                PartPose.ZERO);

        // Neck and fitted upper body.
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 16)
                        .addBox(-3.0F, 0.0F, -1.75F, 6.0F, 9.2F, 3.5F),
                PartPose.offset(0, 0.0F, 0));
        root.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-1.0F, -0.3F, -0.9F, 2.0F, 1.8F, 1.8F),
                PartPose.offset(0, 8.0F, 0));

        // Separate collar points and tie make the school uniform readable.
        PartDefinition collar = root.addOrReplaceChild("collar",
                CubeListBuilder.create().texOffs(16, 16)
                        .addBox(-2.2F, 0.0F, -2.0F, 4.4F, 1.25F, 0.3F),
                PartPose.offset(0, 8.0F, 0));
        collar.addOrReplaceChild("tie",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-0.45F, 0.9F, -2.15F, 0.9F, 3.0F, 0.22F),
                PartPose.ZERO);

        // Sleeves and hands are separate pivots for later idle/wave animation.
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(40, 16)
                        .addBox(-1.05F, 0.0F, -1.05F, 2.1F, 8.5F, 2.1F),
                PartPose.offset(-3.75F, 0.0F, 0));
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(32, 48)
                        .addBox(-1.05F, 0.0F, -1.05F, 2.1F, 8.5F, 2.1F),
                PartPose.offset(3.75F, 0.0F, 0));

        // Plaid skirt volume with individually raised pleat strips.
        PartDefinition skirt = root.addOrReplaceChild("skirt",
                CubeListBuilder.create().texOffs(16, 16)
                        .addBox(-3.45F, 0.0F, -2.25F, 6.9F, 4.0F, 4.5F,
                                new CubeDeformation(0.08F)),
                PartPose.offset(0, 9.2F, 0));
        for (int i = 0; i < 5; i++) {
            float x = -2.8F + i * 1.4F;
            skirt.addOrReplaceChild("pleat_" + i,
                    CubeListBuilder.create().texOffs(16, 16)
                            .addBox(x, 0.65F, -2.38F, 0.55F, 3.0F, 0.16F),
                    PartPose.ZERO);
        }

        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(0, 16)
                        .addBox(-1.05F, 0.0F, -1.05F, 2.1F, 10.5F, 2.1F),
                PartPose.offset(-1.45F, 13.2F, 0));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(16, 48)
                        .addBox(-1.05F, 0.0F, -1.05F, 2.1F, 10.5F, 2.1F),
                PartPose.offset(1.45F, 13.2F, 0));

        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void addHairLock(PartDefinition head, String name,
                                    float x, float y, float z,
                                    float width, float length, float depth,
                                    float roll) {
        PartDefinition lock = head.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(48, 0)
                        .addBox(0, 0, 0, width, length, depth,
                                new CubeDeformation(0.035F)),
                PartPose.offsetAndRotation(x, y, z, 0, 0, roll));
        // A separate lower cap follows the pink-tip area of the supplied skin.
        lock.addOrReplaceChild("pink_tip",
                CubeListBuilder.create().texOffs(48, 8)
                        .addBox(0.02F, length - 1.75F, 0.02F,
                                width - 0.04F, 1.78F, depth - 0.04F),
                PartPose.ZERO);
    }
}

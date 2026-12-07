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
 * Stylized anime-inspired Marin model.
 *
 * The geometry is intentionally split into many independently shaped parts:
 * face framing locks, layered fringe, rear hair, jacket panels, collar, tie,
 * pleated skirt and slim limbs. This is a custom model, not the vanilla player
 * model. The renderer still uses Minecraft's cuboid model format, so the
 * silhouette is faceted rather than a fully smooth sculpt.
 */
public final class MarinModel extends EntityModel<MarinRenderState> {
    public MarinModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Narrow, anime-proportioned torso and neck.
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-3.4F, -8.5F, -1.9F, 6.8F, 8.5F, 3.8F)
                        .texOffs(24, 32).addBox(-3.7F, -8.2F, -2.05F, 7.4F, 5.4F, 0.35F),
                PartPose.offset(0, 12, 0));
        body.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.05F, -10.2F, -1.0F, 2.1F, 2.2F, 2.0F),
                PartPose.ZERO);

        // Face/head group: eyes are separate raised details so they read clearly.
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(64, 32).addBox(-3.45F, -7.0F, -3.15F, 6.9F, 7.0F, 6.3F)
                        .texOffs(64, 48).addBox(-2.25F, -0.35F, -3.0F, 4.5F, 1.0F, 0.35F),
                PartPose.offset(0, 3.0F, 0));
        // Pink irises and dark pupils; positioned on the front (-Z) face.
        head.addOrReplaceChild("left_eye",
                CubeListBuilder.create().texOffs(0, 16).addBox(-2.15F, -3.65F, -3.28F, 1.15F, 1.15F, 0.16F),
                PartPose.ZERO);
        head.addOrReplaceChild("right_eye",
                CubeListBuilder.create().texOffs(0, 16).addBox(1.0F, -3.65F, -3.28F, 1.15F, 1.15F, 0.16F),
                PartPose.ZERO);
        head.addOrReplaceChild("left_pupil",
                CubeListBuilder.create().texOffs(8, 16).addBox(-1.72F, -3.45F, -3.42F, 0.42F, 0.72F, 0.12F),
                PartPose.ZERO);
        head.addOrReplaceChild("right_pupil",
                CubeListBuilder.create().texOffs(8, 16).addBox(1.3F, -3.45F, -3.42F, 0.42F, 0.72F, 0.12F),
                PartPose.ZERO);
        head.addOrReplaceChild("left_brow",
                CubeListBuilder.create().texOffs(0, 20).addBox(-2.2F, -4.45F, -3.22F, 1.25F, 0.22F, 0.12F),
                PartPose.ZERO);
        head.addOrReplaceChild("right_brow",
                CubeListBuilder.create().texOffs(0, 20).addBox(0.95F, -4.45F, -3.22F, 1.25F, 0.22F, 0.12F),
                PartPose.ZERO);

        // Blonde crown with layered fringe. Angled overlapping locks create a
        // softer silhouette than a single helmet-shaped cube.
        PartDefinition hair = head.addOrReplaceChild("hair",
                CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-3.85F, -7.65F, -3.55F, 7.7F, 2.65F, 7.1F)
                        .texOffs(32, 16).addBox(-3.65F, -7.15F, -3.75F, 7.3F, 1.3F, 0.65F),
                PartPose.ZERO);
        hair.addOrReplaceChild("fringe_center",
                CubeListBuilder.create().texOffs(48, 0).addBox(-1.15F, -5.8F, -3.9F, 2.3F, 2.4F, 0.9F),
                PartPose.ZERO);
        hair.addOrReplaceChild("fringe_left",
                CubeListBuilder.create().texOffs(48, 8).addBox(-3.0F, -6.15F, -3.75F, 2.1F, 2.65F, 0.85F),
                PartPose.offsetAndRotation(-0.1F, 0, 0, 0, 0, -0.13F));
        hair.addOrReplaceChild("fringe_right",
                CubeListBuilder.create().texOffs(48, 16).addBox(0.9F, -6.0F, -3.75F, 2.1F, 2.5F, 0.85F),
                PartPose.offsetAndRotation(0.1F, 0, 0, 0, 0, 0.13F));

        // Long side locks: blonde upper lengths and distinct pink lower tips.
        addLock(hair, "left_front_lock", -3.65F, -4.2F, -3.25F, 1.05F, 5.4F, 1.25F, true, -0.12F);
        addLock(hair, "right_front_lock", 2.6F, -4.2F, -3.25F, 1.05F, 5.4F, 1.25F, true, 0.12F);
        addLock(hair, "left_rear_lock", -3.75F, -4.6F, 1.65F, 1.1F, 7.4F, 1.25F, true, -0.08F);
        addLock(hair, "right_rear_lock", 2.65F, -4.6F, 1.65F, 1.1F, 7.4F, 1.25F, true, 0.08F);
        // Extra rear layers add volume and prevent the hair reading as four rods.
        hair.addOrReplaceChild("back_hair_upper",
                CubeListBuilder.create().texOffs(80, 0).addBox(-3.0F, -4.7F, 2.8F, 6.0F, 6.0F, 1.25F),
                PartPose.ZERO);
        hair.addOrReplaceChild("back_hair_lower",
                CubeListBuilder.create().texOffs(80, 16).addBox(-2.7F, 0.4F, 2.9F, 5.4F, 2.8F, 1.1F),
                PartPose.ZERO);

        // Collar, lapels, fitted jacket front, buttons and tie.
        body.addOrReplaceChild("shirt_collar_left",
                CubeListBuilder.create().texOffs(0, 48).addBox(-2.15F, -8.65F, -2.18F, 1.65F, 1.35F, 0.3F),
                PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.24F));
        body.addOrReplaceChild("shirt_collar_right",
                CubeListBuilder.create().texOffs(0, 52).addBox(0.5F, -8.65F, -2.18F, 1.65F, 1.35F, 0.3F),
                PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.24F));
        body.addOrReplaceChild("left_lapel",
                CubeListBuilder.create().texOffs(16, 48).addBox(-3.15F, -8.0F, -2.28F, 1.35F, 5.0F, 0.38F),
                PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.16F));
        body.addOrReplaceChild("right_lapel",
                CubeListBuilder.create().texOffs(24, 48).addBox(1.8F, -8.0F, -2.28F, 1.35F, 5.0F, 0.38F),
                PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.16F));
        body.addOrReplaceChild("tie_knot",
                CubeListBuilder.create().texOffs(0, 56).addBox(-0.55F, -7.55F, -2.42F, 1.1F, 1.0F, 0.35F),
                PartPose.ZERO);
        body.addOrReplaceChild("tie_tail",
                CubeListBuilder.create().texOffs(8, 56).addBox(-0.65F, -6.65F, -2.4F, 1.3F, 3.8F, 0.32F),
                PartPose.ZERO);
        body.addOrReplaceChild("jacket_buttons",
                CubeListBuilder.create().texOffs(16, 56).addBox(1.0F, -4.8F, -2.38F, 0.28F, 0.28F, 0.12F)
                        .texOffs(16, 56).addBox(1.0F, -3.6F, -2.38F, 0.28F, 0.28F, 0.12F),
                PartPose.ZERO);

        // Slim sleeves and hands. Arms are separate pivots for future animation.
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(0, 64).addBox(-1.05F, 0, -1.05F, 2.1F, 8.5F, 2.1F)
                        .texOffs(0, 76).addBox(-1.0F, 8.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offset(-4.15F, 4.0F, 0));
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(16, 64).addBox(-1.05F, 0, -1.05F, 2.1F, 8.5F, 2.1F)
                        .texOffs(16, 76).addBox(-1.0F, 8.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offset(4.15F, 4.0F, 0));

        // Waist and pleated skirt: separate panels create visible folds.
        PartDefinition skirt = root.addOrReplaceChild("skirt",
                CubeListBuilder.create().texOffs(32, 64).addBox(-3.5F, 0, -2.1F, 7.0F, 3.8F, 4.2F),
                PartPose.offset(0, 12.0F, 0));
        skirt.addOrReplaceChild("pleat_front_left",
                CubeListBuilder.create().texOffs(48, 64).addBox(-3.0F, 0.7F, -2.28F, 1.0F, 3.2F, 0.22F),
                PartPose.ZERO);
        skirt.addOrReplaceChild("pleat_front_mid_left",
                CubeListBuilder.create().texOffs(48, 64).addBox(-1.45F, 0.7F, -2.28F, 0.75F, 3.2F, 0.22F),
                PartPose.ZERO);
        skirt.addOrReplaceChild("pleat_front_mid_right",
                CubeListBuilder.create().texOffs(48, 64).addBox(0.7F, 0.7F, -2.28F, 0.75F, 3.2F, 0.22F),
                PartPose.ZERO);
        skirt.addOrReplaceChild("pleat_front_right",
                CubeListBuilder.create().texOffs(48, 64).addBox(2.0F, 0.7F, -2.28F, 1.0F, 3.2F, 0.22F),
                PartPose.ZERO);
        skirt.addOrReplaceChild("hem",
                CubeListBuilder.create().texOffs(32, 72).addBox(-3.55F, 3.45F, -2.2F, 7.1F, 0.38F, 4.4F),
                PartPose.ZERO);

        // Legs are slim and slightly separated for a less block-like stance.
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(64, 64).addBox(-1.05F, 0, -1.05F, 2.1F, 10.8F, 2.1F),
                PartPose.offset(-1.55F, 15.5F, 0));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(80, 64).addBox(-1.05F, 0, -1.05F, 2.1F, 10.8F, 2.1F),
                PartPose.offset(1.55F, 15.5F, 0));

        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addLock(PartDefinition parent, String name,
                                float x, float y, float z,
                                float width, float length, float depth,
                                boolean pinkTip, float roll) {
        PartDefinition lock = parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(32, 24)
                        .addBox(0, 0, 0, width, length, depth, new CubeDeformation(0.03F)),
                PartPose.offsetAndRotation(x, y, z, 0, 0, roll));
        if (pinkTip) {
            lock.addOrReplaceChild(name + "_pink_end",
                    CubeListBuilder.create().texOffs(48, 24)
                            .addBox(0.015F, length - 1.65F, 0.015F,
                                    width - 0.03F, 1.7F, depth - 0.03F),
                    PartPose.ZERO);
        }
    }
}

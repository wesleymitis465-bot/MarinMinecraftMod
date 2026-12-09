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
 * Custom companion silhouette using the supplied 64x64 skin atlas.
 * The separate hair locks keep the long hairstyle readable, while the
 * articulated head and limbs provide the standard Minecraft walk animation.
 */
public final class MarinModel extends EntityModel<MarinRenderState> {
    private final ModelPart head;
    private final ModelPart skirt;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public MarinModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.skirt = root.getChild("skirt");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.ZERO);

        head.addOrReplaceChild("hat",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-4.25F, -8.25F, -4.25F, 8.5F, 8.5F, 8.5F,
                                new CubeDeformation(0.0F)),
                PartPose.ZERO);

        // Long rear hair: two overlapping layers with a stepped silhouette.
        head.addOrReplaceChild("hair_back",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-4.35F, -1.0F, 2.0F, 8.7F, 13.0F, 2.0F)
                        .addBox(-3.8F, 8.0F, 1.7F, 7.6F, 4.0F, 2.4F),
                PartPose.ZERO);

        // Face-framing locks on both sides, extending below the jaw.
        head.addOrReplaceChild("hair_front_left",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-4.65F, -2.0F, -3.9F, 2.0F, 12.0F, 2.0F),
                PartPose.ZERO);
        head.addOrReplaceChild("hair_front_right",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(2.65F, -2.0F, -3.9F, 2.0F, 12.0F, 2.0F),
                PartPose.ZERO);

        // Torso, jacket overlay, collar, tie, and flared pleated-skirt silhouette.
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 16)
                        .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F)
                        .texOffs(16, 32)
                        .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F,
                                new CubeDeformation(0.25F))
                        .texOffs(0, 0)
                        .addBox(-1.5F, 0.0F, -2.15F, 3.0F, 2.0F, 0.3F),
                PartPose.ZERO);

        // Separate skirt layer lets the selected outfit alter Marin's silhouette.
        root.addOrReplaceChild("skirt",
                CubeListBuilder.create().texOffs(0, 32)
                        .addBox(-4.4F, 8.5F, -2.4F, 8.8F, 4.5F, 4.8F,
                                new CubeDeformation(0.15F)),
                PartPose.ZERO);

        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(40, 16)
                        .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                        .texOffs(40, 32)
                        .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                                new CubeDeformation(0.25F)),
                PartPose.offset(-5.0F, 2.0F, 0.0F));

        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(32, 48)
                        .addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                        .texOffs(48, 48)
                        .addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                                new CubeDeformation(0.25F)),
                PartPose.offset(5.0F, 2.0F, 0.0F));

        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 16)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                        .texOffs(0, 32)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                                new CubeDeformation(0.25F)),
                PartPose.offset(-1.9F, 12.0F, 0.0F));

        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(16, 48)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                        .texOffs(0, 48)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                                new CubeDeformation(0.25F)),
                PartPose.offset(1.9F, 12.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(MarinRenderState state) {
        super.setupAnim(state);

        // Outfit choices have visible model differences even when using one skin atlas.
        switch (state.outfit) {
            case SCHOOL_UNIFORM -> { skirt.xScale = 1.0F; skirt.yScale = 1.0F; }
            case CASUAL -> { skirt.xScale = 0.92F; skirt.yScale = 0.82F; }
            case SUMMER -> { skirt.xScale = 0.96F; skirt.yScale = 0.68F; }
            case COSPLAY -> { skirt.xScale = 1.16F; skirt.yScale = 1.08F; }
        }

        // Head follows the entity's look direction.
        head.yRot = state.yRot * ((float) Math.PI / 180.0F);
        head.xRot = state.xRot * ((float) Math.PI / 180.0F);

        // Alternating limb swing follows vanilla's living-entity animation data.
        float swing = state.walkAnimationPos * 0.6662F;
        float amount = state.walkAnimationSpeed;
        rightArm.xRot = (float) Math.cos(swing + Math.PI) * 1.4F * amount;
        leftArm.xRot = (float) Math.cos(swing) * 1.4F * amount;
        rightLeg.xRot = (float) Math.cos(swing) * 1.4F * amount;
        leftLeg.xRot = (float) Math.cos(swing + Math.PI) * 1.4F * amount;
        rightArm.zRot = 0.0F;
        leftArm.zRot = 0.0F;
    }
}

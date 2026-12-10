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
    private final ModelPart body;
    private final ModelPart skirt;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart fringe;
    private final ModelPart hairBack;
    private final ModelPart hairFrontLeft;
    private final ModelPart hairFrontRight;
    private final ModelPart sideHairLeft;
    private final ModelPart sideHairRight;
    private final ModelPart rearHairLeft;
    private final ModelPart rearHairRight;
    private final ModelPart ponytail;
    private final ModelPart ponytailTip;
    private final ModelPart schoolDetails;
    private final ModelPart casualDetails;
    private final ModelPart summerDetails;
    private final ModelPart cosplayDetails;

    public MarinModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.skirt = root.getChild("skirt");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.fringe = head.getChild("fringe");
        this.hairBack = head.getChild("hair_back");
        this.hairFrontLeft = head.getChild("hair_front_left");
        this.hairFrontRight = head.getChild("hair_front_right");
        this.sideHairLeft = head.getChild("side_hair_left");
        this.sideHairRight = head.getChild("side_hair_right");
        this.rearHairLeft = head.getChild("rear_hair_left");
        this.rearHairRight = head.getChild("rear_hair_right");
        this.ponytail = head.getChild("ponytail");
        this.ponytailTip = ponytail.getChild("ponytail_tip");
        this.schoolDetails = root.getChild("school_details");
        this.casualDetails = root.getChild("casual_details");
        this.summerDetails = root.getChild("summer_details");
        this.cosplayDetails = root.getChild("cosplay_details");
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

        // Layered fringe: several overlapping locks create a more recognizable anime hairstyle.
        head.addOrReplaceChild("fringe",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-3.8F, -7.8F, -4.45F, 2.2F, 4.8F, 1.1F)
                        .addBox(-1.9F, -8.0F, -4.55F, 2.2F, 5.3F, 1.15F)
                        .addBox(0.0F, -7.7F, -4.5F, 2.2F, 4.8F, 1.1F)
                        .addBox(1.8F, -7.5F, -4.4F, 2.0F, 4.5F, 1.0F),
                PartPose.ZERO);

        // Side and rear locks add volume instead of leaving the head as a single cube.
        head.addOrReplaceChild("side_hair_left",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-4.9F, -2.0F, -2.0F, 1.8F, 9.0F, 3.8F)
                        .addBox(-4.6F, 5.5F, -1.8F, 1.5F, 3.8F, 2.8F),
                PartPose.ZERO);
        head.addOrReplaceChild("side_hair_right",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(3.1F, -2.0F, -2.0F, 1.8F, 9.0F, 3.8F)
                        .addBox(3.1F, 5.5F, -1.8F, 1.5F, 3.8F, 2.8F),
                PartPose.ZERO);
        head.addOrReplaceChild("rear_hair_left",
                CubeListBuilder.create().texOffs(32, 16)
                        .addBox(-4.1F, 5.0F, 2.5F, 3.8F, 8.0F, 1.8F),
                PartPose.ZERO);
        head.addOrReplaceChild("rear_hair_right",
                CubeListBuilder.create().texOffs(32, 16)
                        .addBox(0.3F, 5.0F, 2.5F, 3.8F, 8.0F, 1.8F),
                PartPose.ZERO);

        // A long high ponytail adds Marin's recognizable back silhouette.
        PartDefinition ponytail = head.addOrReplaceChild("ponytail",
                CubeListBuilder.create().texOffs(32, 16)
                        .addBox(-1.7F, -0.5F, 3.0F, 3.4F, 8.0F, 3.0F)
                        .addBox(-2.0F, 5.0F, 4.0F, 4.0F, 7.0F, 2.6F),
                PartPose.offset(0.0F, -1.0F, 0.0F));
        ponytail.addOrReplaceChild("ponytail_tip",
                CubeListBuilder.create().texOffs(32, 16)
                        .addBox(-1.8F, 0.0F, 0.0F, 3.6F, 4.5F, 2.8F),
                PartPose.offset(0.0F, 10.5F, 4.0F));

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

        // Outfit-specific geometry is switched by setupAnim, not just scaled.
        root.addOrReplaceChild("school_details",
                CubeListBuilder.create().texOffs(0, 32)
                        .addBox(-4.25F, 0.0F, -2.35F, 8.5F, 7.0F, 0.5F)
                        .addBox(-1.0F, 0.0F, -2.65F, 2.0F, 4.0F, 0.35F)
                        .addBox(-1.5F, 1.4F, -2.95F, 3.0F, 1.5F, 0.45F)
                        .addBox(-0.55F, 2.8F, -3.0F, 1.1F, 1.4F, 0.4F),
                PartPose.ZERO);
        root.addOrReplaceChild("casual_details",
                CubeListBuilder.create().texOffs(16, 32)
                        .addBox(-4.3F, 0.0F, -2.3F, 8.6F, 8.0F, 0.6F,
                                new CubeDeformation(0.12F))
                        .addBox(-3.7F, -1.0F, 1.65F, 7.4F, 5.0F, 1.0F)
                        .addBox(-1.3F, 5.2F, -2.75F, 2.6F, 2.0F, 0.45F),
                PartPose.ZERO);
        root.addOrReplaceChild("summer_details",
                CubeListBuilder.create().texOffs(16, 32)
                        .addBox(-3.8F, 1.0F, -2.25F, 7.6F, 5.0F, 0.5F)
                        .addBox(-3.2F, 0.0F, -2.65F, 1.0F, 5.5F, 0.45F)
                        .addBox(2.2F, 0.0F, -2.65F, 1.0F, 5.5F, 0.45F)
                        .addBox(-2.2F, 5.6F, -2.7F, 4.4F, 0.7F, 0.4F),
                PartPose.ZERO);
        root.addOrReplaceChild("cosplay_details",
                CubeListBuilder.create().texOffs(0, 32)
                        .addBox(-5.0F, -0.2F, -2.5F, 10.0F, 3.0F, 0.8F)
                        .addBox(-5.2F, 2.0F, -2.3F, 1.0F, 6.0F, 0.7F)
                        .addBox(4.2F, 2.0F, -2.3F, 1.0F, 6.0F, 0.7F)
                        .addBox(-5.8F, 1.0F, 1.2F, 11.6F, 7.0F, 1.0F)
                        .addBox(-2.0F, -2.0F, -2.8F, 4.0F, 1.8F, 0.5F),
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
        schoolDetails.visible = state.outfit == dev.marincompanion.MarinAppearance.Outfit.SCHOOL_UNIFORM;
        casualDetails.visible = state.outfit == dev.marincompanion.MarinAppearance.Outfit.CASUAL;
        summerDetails.visible = state.outfit == dev.marincompanion.MarinAppearance.Outfit.SUMMER;
        cosplayDetails.visible = state.outfit == dev.marincompanion.MarinAppearance.Outfit.COSPLAY;
        switch (state.outfit) {
            case SCHOOL_UNIFORM -> { skirt.xScale = 1.0F; skirt.yScale = 1.0F; }
            case CASUAL -> { skirt.xScale = 0.92F; skirt.yScale = 0.82F; }
            case SUMMER -> { skirt.xScale = 0.96F; skirt.yScale = 0.68F; }
            case COSPLAY -> { skirt.xScale = 1.16F; skirt.yScale = 1.08F; }
        }

        // Subtle idle breathing and cloth movement keep Marin from looking frozen.
        float idle = (float) Math.sin(state.ageInTicks * 0.09F);
        float walkSway = (float) Math.sin(state.walkAnimationPos * 0.6662F) * state.walkAnimationSpeed;
        body.y = idle * 0.12F;
        body.zRot = idle * 0.012F + walkSway * 0.035F;
        skirt.y = idle * 0.08F;
        skirt.zRot = walkSway * 0.055F;

        // Head follows the entity's look direction with a small natural idle tilt.
        head.yRot = state.yRot * ((float) Math.PI / 180.0F);
        head.xRot = state.xRot * ((float) Math.PI / 180.0F);
        head.zRot = idle * 0.012F;

        // Alternating limb swing follows vanilla's living-entity animation data.
        float swing = state.walkAnimationPos * 0.6662F;
        float amount = state.walkAnimationSpeed;
        rightArm.xRot = (float) Math.cos(swing + Math.PI) * 1.4F * amount;
        leftArm.xRot = (float) Math.cos(swing) * 1.4F * amount;
        rightLeg.xRot = (float) Math.cos(swing) * 1.4F * amount;
        leftLeg.xRot = (float) Math.cos(swing + Math.PI) * 1.4F * amount;
        rightArm.zRot = 0.0F;
        leftArm.zRot = 0.0F;
        rightLeg.zRot = 0.0F;
        leftLeg.zRot = 0.0F;
        if (!state.sitting && amount < 0.08F) {
            rightArm.xRot += idle * 0.035F;
            leftArm.xRot -= idle * 0.035F;
        }
        if (state.sitting) {
            // A relaxed seated pose: legs angle forward and arms rest closer to the body.
            rightLeg.xRot = -1.15F;
            leftLeg.xRot = -1.15F;
            rightLeg.zRot = 0.12F;
            leftLeg.zRot = -0.12F;
            rightArm.xRot = -0.35F;
            leftArm.xRot = -0.35F;
        }
        if (state.waving) {
            // Raise the right arm and wave it side-to-side while the synchronized emote is active.
            rightArm.xRot = -2.65F;
            rightArm.zRot = -0.22F + (float) Math.sin(state.ageInTicks * 0.8F) * 0.42F;
        }
        if (state.dancing) {
            float dance = (float) Math.sin(state.ageInTicks * 0.42F);
            body.zRot = dance * 0.12F;
            head.zRot = -dance * 0.08F;
            rightArm.xRot = -0.9F + dance * 0.28F;
            leftArm.xRot = -0.9F - dance * 0.28F;
            rightArm.zRot = -0.35F;
            leftArm.zRot = 0.35F;
            skirt.zRot = dance * 0.12F;
            rightLeg.xRot = dance * 0.18F;
            leftLeg.xRot = -dance * 0.18F;
        }
        float hairSway = (float) Math.sin(state.ageInTicks * 0.08F) * 0.035F;
        float hairBounce = (float) Math.sin(state.ageInTicks * 0.11F + walkSway) * 0.025F;
        sideHairLeft.zRot = hairSway;
        sideHairRight.zRot = -hairSway;
        rearHairLeft.zRot = hairSway * 0.7F;
        rearHairRight.zRot = -hairSway * 0.7F;
        hairBack.zRot = -hairSway * 0.35F;
        // The ponytail lags gently behind head movement and walking.
        ponytail.zRot = -hairSway * 1.8F - walkSway * 0.035F;
        ponytail.xRot = hairBounce - walkSway * 0.025F;
        ponytailTip.zRot = hairSway * 0.8F;
        hairFrontLeft.zRot = hairSway * 0.55F;
        hairFrontRight.zRot = -hairSway * 0.55F;
        hairFrontLeft.xRot = hairBounce;
        hairFrontRight.xRot = hairBounce;
        fringe.xRot = head.xRot * 0.08F + hairBounce * 0.2F;
    }
}

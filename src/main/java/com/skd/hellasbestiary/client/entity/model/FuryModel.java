package com.skd.hellasbestiary.client.entity.model;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.monster.Fury;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.util.List;

public class FuryModel<T extends Fury> extends HBHumanoidModel<T> {

    public static final ModelLayerLocation FURY_MODEL_RESOURCE = new ModelLayerLocation(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "fury"), "fury");

    protected static final int LOWER_HAIR_COUNT = 12;
    protected static final int MIDDLE_HAIR_COUNT = 8;
    protected static final int UPPER_HAIR_COUNT = 6;

    protected final ModelPart leftWingArm;
    protected final ModelPart leftWingInner;
    protected final ModelPart leftWingOuter;
    protected final ModelPart rightWingArm;
    protected final ModelPart rightWingInner;
    protected final ModelPart rightWingOuter;

    protected final ModelPart hair;
    protected final ModelPart lowerHair;
    protected final ModelPart middleHair;
    protected final ModelPart upperHair;
    protected final List<ModelPart> lowerSnakes;
    protected final List<ModelPart> middleSnakes;
    protected final List<ModelPart> upperSnakes;

    public FuryModel(final ModelPart root) {
        super(root);
        this.leftWingArm = root.getChild("left_wing_arm");
        this.leftWingInner = leftWingArm.getChild("left_inner_wing");
        this.leftWingOuter = leftWingInner.getChild("left_outer_wing");
        this.rightWingArm = root.getChild("right_wing_arm");
        this.rightWingInner = rightWingArm.getChild("right_inner_wing");
        this.rightWingOuter = rightWingInner.getChild("right_outer_wing");
        this.hair = root.getChild("hair");
        this.lowerHair = hair.getChild("lower_hair");
        this.middleHair = hair.getChild("middle_hair");
        this.upperHair = hair.getChild("upper_hair");
        this.lowerSnakes = HBModelUtil.getSnakeModelParts(lowerHair, LOWER_HAIR_COUNT);
        this.middleSnakes = HBModelUtil.getSnakeModelParts(middleHair, MIDDLE_HAIR_COUNT);
        this.upperSnakes = HBModelUtil.getSnakeModelParts(upperHair, UPPER_HAIR_COUNT);
        // the hair is drawn by its own layer
        this.hair.visible = false;
    }

    /**
     * Creates an instance that only draws the hair, used by its own layer.
     */
    public static <T extends Fury> FuryModel<T> createHair(final ModelPart root) {
        final FuryModel<T> model = new FuryModel<>(root);
        HBModelUtil.showOnly(model.root(), model.hair);
        return model;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 4.0F, 0.0F));
        partdefinition.getChild("head").addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.ZERO);

        PartDefinition hair = partdefinition.addOrReplaceChild("hair", CubeListBuilder.create(), PartPose.offset(0.0F, -8.0F, 0.0F));
        PartDefinition lowerHair = hair.addOrReplaceChild("lower_hair", CubeListBuilder.create(), PartPose.offset(0.0F, -8.5F, 0.0F));
        PartDefinition middleHair = hair.addOrReplaceChild("middle_hair", CubeListBuilder.create(), PartPose.offset(0.0F, -8.5F, 0.0F));
        PartDefinition upperHair = hair.addOrReplaceChild("upper_hair", CubeListBuilder.create(), PartPose.offset(0.0F, -8.5F, 0.0F));
        HBModelUtil.createSnakeLayers(lowerHair, 3.8F, (float) Math.PI / (LOWER_HAIR_COUNT * 0.5F), CubeDeformation.NONE, 0, 52);
        HBModelUtil.createSnakeLayers(middleHair, 2.25F, (float) Math.PI / (MIDDLE_HAIR_COUNT * 0.5F), CubeDeformation.NONE, 0, 52);
        HBModelUtil.createSnakeLayers(upperHair, 1.25F, (float) Math.PI / (UPPER_HAIR_COUNT * 0.5F), CubeDeformation.NONE, 0, 52);

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 4.0F, -2.0F, 8.0F, 12.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(0, 32).addBox(-3.99F, 0.0F, 0.0F, 8.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 5.0F, -2.0F, -0.2182F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-2.0F, -1.0F, -2.0F, 3.0F, 12.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(-5.0F, 5.0F, 0.0F));
        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -1.0F, -2.0F, 3.0F, 12.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(5.0F, 5.0F, 0.0F));

        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.1F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(-1.9F, 16.0F, 0.0F));
        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48).addBox(-1.9F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(1.9F, 16.0F, 0.0F));

        PartDefinition leftWingArm = partdefinition.addOrReplaceChild("left_wing_arm", CubeListBuilder.create().texOffs(47, 33).addBox(0.0F, -2.0F, -0.1F, 2.0F, 2.0F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.0F, 8.0F, 2.0F, 0.0873F, 0.3927F, 0.0F));
        PartDefinition leftInnerWing = leftWingArm.addOrReplaceChild("left_inner_wing", CubeListBuilder.create().texOffs(31, 33).addBox(-1.0F, -7.0F, 0.0F, 6.0F, 14.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 0.0F, 4.0F));
        leftInnerWing.addOrReplaceChild("left_outer_wing", CubeListBuilder.create().texOffs(46, 43).addBox(0.0F, -3.0F, 0.0F, 8.0F, 20.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.0F, -7.0F, 0.0F, 0.0F, 0.3491F, 0.0F));

        PartDefinition rightWingArm = partdefinition.addOrReplaceChild("right_wing_arm", CubeListBuilder.create().texOffs(47, 33).addBox(-2.0F, -2.0F, -0.1F, 2.0F, 2.0F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.0F, 8.0F, 2.0F, 0.0873F, -0.3927F, 0.0F));
        PartDefinition rightInnerWing = rightWingArm.addOrReplaceChild("right_inner_wing", CubeListBuilder.create().texOffs(31, 33).mirror().addBox(-5.0F, -7.0F, 0.0F, 6.0F, 14.0F, 1.0F, CubeDeformation.NONE).mirror(false), PartPose.offset(0.0F, 0.0F, 4.0F));
        rightInnerWing.addOrReplaceChild("right_outer_wing", CubeListBuilder.create().texOffs(46, 43).mirror().addBox(-8.0F, -2.0F, 0.0F, 8.0F, 20.0F, 1.0F, CubeDeformation.NONE).mirror(false), PartPose.offsetAndRotation(-5.0F, -8.0F, 0.0F, 0.0F, -0.3491F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(final HBRenderState<T> state) {
        final T entity = state.entity;
        final float ageInTicks = state.ageInTicks;
        super.setupAnim(state);
        head.setPos(0.0F, 4.0F, 0.0F);
        rightArm.setPos(-5.0F, 5.0F, 0.0F);
        leftArm.setPos(5.0F, 5.0F, 0.0F);
        rightLeg.setPos(-1.9F, 16.0F, 0.0F);
        leftLeg.setPos(1.9F, 16.0F, 0.0F);

        final float flyingTime = entity.getFlyingTime(ageInTicks - entity.tickCount);
        final boolean flying = flyingTime > 0.08F;
        float wingSpeed = 0.35F;
        float wingSpan = 0.11F;
        if (flying) {
            wingSpeed += 0.225F;
            wingSpan += 0.06F;
        }
        final float wingAngle = wingSpan - Mth.cos((ageInTicks + entity.getId()) * wingSpeed) * wingSpan;
        this.leftWingInner.yRot = -wingSpan + wingAngle;
        this.leftWingOuter.yRot = 0.1491F + wingAngle;
        this.rightWingInner.yRot = -this.leftWingInner.yRot;
        this.rightWingOuter.yRot = -this.leftWingOuter.yRot;
        if (flying) {
            this.leftLeg.xRot *= 0.25F;
            this.rightLeg.xRot *= 0.25F;
        }
        this.leftArm.xRot *= 0.65F;
        this.rightArm.xRot *= 0.65F;
        if (this.hair.visible) {
            this.setupSnakeAnim(ageInTicks);
        }
    }

    private void setupSnakeAnim(final float ageInTicks) {
        hair.loadPose(head.storePose());
        HBModelUtil.setupSnakeAnim(lowerSnakes, ageInTicks, 1.7F);
        HBModelUtil.setupSnakeAnim(middleSnakes, ageInTicks, 1.03F);
        HBModelUtil.setupSnakeAnim(upperSnakes, ageInTicks, 0.82F);
    }
}

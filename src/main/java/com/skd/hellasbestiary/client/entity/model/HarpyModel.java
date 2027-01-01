package com.skd.hellasbestiary.client.entity.model;

import com.google.common.collect.ImmutableList;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.monster.Harpy;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class HarpyModel<T extends Harpy> extends HumanoidModel<T> {
    public static final ModelLayerLocation HARPY_MODEL_RESOURCE = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "harpy"), "harpy");
    private final ModelPart leftWing1, leftWing2, leftWing3, rightWing1, rightWing2, rightWing3;

    public HarpyModel(final ModelPart root) {
        super(root);
        leftWing1 = root.getChild("left_inner_wing");
        leftWing2 = leftWing1.getChild("left_middle_wing");
        leftWing3 = leftWing2.getChild("left_outer_wing");
        rightWing1 = root.getChild("right_inner_wing");
        rightWing2 = rightWing1.getChild("right_middle_wing");
        rightWing3 = rightWing2.getChild("right_outer_wing");
        this.rightArm.visible = false;
        this.leftArm.visible = false;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE)
                .texOffs(40, 16).addBox(-4.0F, 0.0F, 3.0F, 8.0F, 5.0F, 1.0F, CubeDeformation.NONE), PartPose.ZERO);
        partdefinition.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.ZERO);

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, CubeDeformation.NONE), PartPose.ZERO);
        body.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(16, 33).addBox(-4.01F, 0.0F, 0.0F, 8.0F, 4.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 1.0F, -2.0F, -0.3491F, 0.0F, 0.0F));
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(46, 56).addBox(-4.0F, 0.0F, -1.0F, 8.0F, 7.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 12.0F, 2.0F, 0.3491F, 0.0F, 0.0F));

        PartDefinition rightLeg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 17).addBox(-2.1F, 0.0F, -2.0F, 3.0F, 11.0F, 3.0F, CubeDeformation.NONE), PartPose.offset(-1.9F, 12.0F, 0.0F));
        PartDefinition rightFoot = rightLeg.addOrReplaceChild("right_foot", CubeListBuilder.create(), PartPose.offset(-0.1F, 0.0F, 0.0F));
        rightFoot.addOrReplaceChild("right_front_outer_toe", CubeListBuilder.create().texOffs(16, 42).addBox(-1.0F, 0.0F, -4.0F, 1.0F, 1.0F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.0F, 10.0F, -2.0F, 0.3491F, 0.3491F, 0.0F));
        rightFoot.addOrReplaceChild("right_front_inner_toe", CubeListBuilder.create().texOffs(16, 42).addBox(0.0F, 0.0F, -4.0F, 1.0F, 1.0F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 10.0F, -2.0F, 0.3491F, -0.3491F, 0.0F));
        rightFoot.addOrReplaceChild("right_back_toe", CubeListBuilder.create().texOffs(27, 43).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 3.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 10.0F, 1.0F, -0.5236F, 0.0F, 0.0F));

        PartDefinition leftLeg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 33).addBox(-0.9F, 0.0F, -2.0F, 3.0F, 11.0F, 3.0F, CubeDeformation.NONE), PartPose.offset(1.9F, 12.0F, 0.0F));
        PartDefinition leftFoot = leftLeg.addOrReplaceChild("left_foot", CubeListBuilder.create(), PartPose.offset(0.1F, 0.0F, 0.0F));
        leftFoot.addOrReplaceChild("left_front_inner_toe", CubeListBuilder.create().texOffs(16, 42).addBox(-1.0F, 0.0F, -4.0F, 1.0F, 1.0F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 10.0F, -2.0F, 0.3491F, 0.3491F, 0.0F));
        leftFoot.addOrReplaceChild("left_front_outer_toe", CubeListBuilder.create().texOffs(16, 42).addBox(0.0F, 0.0F, -4.0F, 1.0F, 1.0F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.0F, 10.0F, -2.0F, 0.3491F, -0.3491F, 0.0F));
        leftFoot.addOrReplaceChild("left_back_toe", CubeListBuilder.create().texOffs(27, 43).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 3.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.0F, 10.0F, 1.0F, -0.5236F, 0.0F, 0.0F));

        PartDefinition leftInnerWing = partdefinition.addOrReplaceChild("left_inner_wing", CubeListBuilder.create().texOffs(0, 48).mirror().addBox(0.0F, 0.0F, -1.0F, 6.0F, 10.0F, 1.0F, CubeDeformation.NONE).mirror(false), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 1.0472F, 0.0F, 1.0472F));
        PartDefinition leftMiddleWing = leftInnerWing.addOrReplaceChild("left_middle_wing", CubeListBuilder.create().texOffs(14, 48).mirror().addBox(0.0F, -1.0F, -1.0F, 8.0F, 10.0F, 1.0F, CubeDeformation.NONE).mirror(false), PartPose.offsetAndRotation(6.0F, 1.0F, 0.0F, 0.0F, 0.5236F, 0.0F));
        leftMiddleWing.addOrReplaceChild("left_outer_wing", CubeListBuilder.create().texOffs(32, 48).mirror().addBox(0.0F, -1.0F, -1.0F, 6.0F, 10.0F, 1.0F, CubeDeformation.NONE).mirror(false), PartPose.offsetAndRotation(8.0F, 0.0F, 0.0F, 0.0F, 0.1745F, 0.0F));

        PartDefinition rightInnerWing = partdefinition.addOrReplaceChild("right_inner_wing", CubeListBuilder.create().texOffs(0, 48).addBox(-6.0F, 0.0F, -1.0F, 6.0F, 10.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.2618F, 0.0F, 0.0F));
        PartDefinition rightMiddleWing = rightInnerWing.addOrReplaceChild("right_middle_wing", CubeListBuilder.create().texOffs(14, 48).addBox(-8.0F, -1.0F, -1.0F, 8.0F, 10.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(-6.0F, 1.0F, 0.0F));
        rightMiddleWing.addOrReplaceChild("right_outer_wing", CubeListBuilder.create().texOffs(32, 48).addBox(-6.0F, -1.0F, -1.0F, 6.0F, 10.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(-8.0F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(this.body, this.rightLeg, this.leftLeg, this.rightWing1, this.leftWing1, this.hat);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        final float flyingTime = entity.getFlyingTime(ageInTicks - entity.tickCount);
        final float flyingTimeLeft = 1.0F - flyingTime;
        final float flyingTimeLeftAdjusted = Mth.clamp(flyingTimeLeft + 0.15F, 0.0F, 1.0F);
        this.leftLeg.xRot *= (flyingTimeLeftAdjusted * 0.6F);
        this.leftLeg.xRot += (-0.35F * flyingTime);
        this.rightLeg.xRot *= (flyingTimeLeftAdjusted * 0.6F);
        this.rightLeg.xRot += (-0.35F * flyingTime);
    }

    @Override
    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
        float ticks = entity.getId() * 2 + entity.tickCount + partialTick;
        final float flyingTime = entity.getFlyingTime(partialTick);
        final float flyingTimeLeft = 1.0F - flyingTime;
        final float downSwing = 0.5F;
        final float wingAngle = 0.5F;
        final float wingSpeed = 0.7F;
        final float cosTicks = flyingTime > 0.0F ? Mth.cos(ticks * wingSpeed) : 0.0F;
        final float sinTicks = flyingTime > 0.0F ? Mth.cos(ticks * wingSpeed + (float) Math.PI) : 0.0F;
        final float idleSwing = 0.035F * Mth.cos(ticks * 0.08F);

        this.leftWing1.xRot = 1.0472F - 0.7854F * flyingTime;
        this.leftWing1.yRot = ((cosTicks + downSwing) * wingAngle * 0.75F) * flyingTime;
        this.leftWing1.zRot = 0.9908F - 0.8908F * flyingTime + idleSwing;
        this.leftWing2.yRot = 0.5236F * flyingTimeLeft + ((cosTicks + downSwing) * wingAngle) * flyingTime;
        this.leftWing3.yRot = 0.1745F * flyingTimeLeft + ((cosTicks + downSwing) * wingAngle) * flyingTime;

        this.rightWing1.xRot = this.leftWing1.xRot;
        this.rightWing1.yRot = ((sinTicks - downSwing) * 0.32F) * flyingTime;
        this.rightWing1.zRot = -0.9908F + 0.8908F * flyingTime - idleSwing;
        this.rightWing2.yRot = -0.5236F * flyingTimeLeft + ((sinTicks - downSwing) * wingAngle) * flyingTime;
        this.rightWing3.yRot = -0.1745F * flyingTimeLeft + ((sinTicks - downSwing) * wingAngle) * flyingTime;
    }
}

package com.skd.hellasbestiary.client.entity.model;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.client.model.HumanoidModel;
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
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

public class GiganteModel<T extends LivingEntity> extends HBHumanoidModel<T> {

    public static final ModelLayerLocation GIGANTE_MODEL_RESOURCE = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "gigante"), "gigante");

    public final ModelPart leftArmItem;
    public final ModelPart rightArmItem;
    protected final boolean showLeftArmItem;
    protected final boolean showRightArmItem;

    public GiganteModel(final ModelPart root) {
        this(root, true, true);
    }

    public GiganteModel(final ModelPart root, final boolean showLeftArmItem, final boolean showRightArmItem) {
        super(root);
        this.leftArmItem = root.getChild("left_arm").getChild("left_arm_item");
        this.rightArmItem = root.getChild("right_arm").getChild("right_arm_item");
        this.showLeftArmItem = showLeftArmItem;
        this.showRightArmItem = showRightArmItem;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = GiganteModel.createGiganteMesh(CubeDeformation.NONE);
        return LayerDefinition.create(meshdefinition, 128, 64);
    }

    public static MeshDefinition createGiganteMesh(CubeDeformation cubeDeformation) {
        MeshDefinition meshdefinition = HumanoidModel.createMesh(cubeDeformation, 0.0F);
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -2.0F, -5.0F, 10.0F, 10.0F, 10.0F, cubeDeformation), PartPose.offset(0.0F, 0.0F, 0.0F));
        partdefinition.getChild("head").addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-5.0F, -2.0F, -5.0F, 10.0F, 10.0F, 10.0F, cubeDeformation.extend(0.25F)), PartPose.ZERO);

        partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 20).addBox(-6.0F, -32.0F, -3.0F, 12.0F, 16.0F, 6.0F, cubeDeformation), PartPose.offset(0.0F, 24.0F, 0.0F));

        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(64, 20).addBox(0.0F, -2.0F, -3.0F, 6.0F, 16.0F, 6.0F, cubeDeformation), PartPose.offset(6.0F, -6.0F, 0.0F));
        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 20).addBox(-6.0F, -2.0F, -3.0F, 6.0F, 16.0F, 6.0F, cubeDeformation), PartPose.offset(-6.0F, -6.0F, 0.0F));

        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(64, 42).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 16.0F, 6.0F, cubeDeformation), PartPose.offset(3.0F, 8.0F, 0.0F));
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(40, 42).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 16.0F, 6.0F, cubeDeformation), PartPose.offset(-3.0F, 8.0F, 0.0F));

        partdefinition.getChild("right_arm").addOrReplaceChild("right_arm_item", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.getChild("left_arm").addOrReplaceChild("left_arm_item", CubeListBuilder.create(), PartPose.ZERO);

        return meshdefinition;
    }

    public static MeshDefinition createMesh(final CubeDeformation cubeDeformation, final float offsetY) {
        MeshDefinition meshdefinition = HumanoidModel.createMesh(cubeDeformation, offsetY);
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.getChild("head").addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, cubeDeformation), PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, cubeDeformation).mirror(false), PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, cubeDeformation), PartPose.offset(-1.9F, 12.0F, 0.0F));
        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, cubeDeformation).mirror(false), PartPose.offset(1.9F, 12.0F, 0.0F));
        partdefinition.getChild("right_arm").addOrReplaceChild("right_arm_item", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.0F, 9.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        partdefinition.getChild("left_arm").addOrReplaceChild("left_arm_item", CubeListBuilder.create(), PartPose.offsetAndRotation(1.0F, 9.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        return meshdefinition;
    }

    @Override
    public void setupAnim(final HBRenderState<T> state) {
        final float limbSwing = state.walkAnimationPos;
        final float limbSwingAmount = state.walkAnimationSpeed;
        super.setupAnim(state);
        head.setPos(0.0F, -16.0F, 0.0F);
        body.setPos(0.0F, 24.0F, 0.0F);
        leftArm.setPos(6.0F, -6.0F, 0.0F);
        rightArm.setPos(-6.0F, -6.0F, 0.0F);
        leftLeg.setPos(3.0F, 8.0F, 0.0F);
        rightLeg.setPos(-3.0F, 8.0F, 0.0F);
        head.xRot = Mth.clamp(head.xRot, -0.261799F, 0.261799F);
        head.yRot = Mth.clamp(head.yRot, -0.785398F, 0.785398F);
        this.leftArm.xRot -= 0.4F * Mth.triangleWave(limbSwing, 14.0F) * limbSwingAmount;
        this.rightArm.xRot += 0.4F * Mth.triangleWave(limbSwing, 14.0F) * limbSwingAmount;
        this.leftLeg.xRot -= 0.4F * Mth.triangleWave(limbSwing, 14.0F) * limbSwingAmount;
        this.rightLeg.xRot += 0.4F * Mth.triangleWave(limbSwing, 14.0F) * limbSwingAmount;
    }

    @Override
    public void translateToHand(final HumanoidRenderState state, final HumanoidArm sideIn, final PoseStack poseStack) {
        float dX = sideIn == HumanoidArm.RIGHT ? -2F : 2F;
        float dZ = -3.5F;
        float dY = 3.0F;
        ModelPart armModel = this.getArm(sideIn);
        armModel.x += dX;
        armModel.y += dY;
        armModel.z += dZ;
        armModel.translateAndRotate(poseStack);
        armModel.x -= dX;
        armModel.y -= dY;
        armModel.z -= dZ;
    }

    public void setHoldingItemAnimation(final T entity, final boolean isLeft) {
        final float ticks = 30.0F;
        if (isLeft) {
            this.leftArm.yRot = -0.35F + 0.08F * Mth.sin(ticks * 0.555F);
            this.leftArm.xRot = -1.08F + 0.06F * Mth.cos(ticks * 0.42F);
        } else {
            this.rightArm.yRot = 0.35F + 0.08F * Mth.sin(ticks * 0.555F);
            this.rightArm.xRot = -1.08F + 0.06F * Mth.cos(ticks * 0.42F);
        }
    }

    public void setThrowItemAnimation(final T entity, final boolean isLeft) {
        final float ticks = 10.0F;
        if (isLeft) {
            this.leftArm.yRot = -0.52F - 0.82F * Mth.sin(ticks * 0.555F);
            this.leftArm.xRot = -0.18F - 0.38F * Mth.cos(ticks * 0.42F);
        } else {
            this.rightArm.yRot = 0.52F + 0.82F * Mth.sin(ticks * 0.555F);
            this.rightArm.xRot = -0.18F - 0.38F * Mth.cos(ticks * 0.42F);
        }
    }
}

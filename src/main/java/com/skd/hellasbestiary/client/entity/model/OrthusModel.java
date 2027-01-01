package com.skd.hellasbestiary.client.entity.model;

import java.util.List;
import net.minecraft.client.model.EntityModel;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.Orthus;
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

public class OrthusModel<T extends Orthus> extends EntityModel<HBRenderState<T>> {
    public static final ModelLayerLocation ORTHUS_MODEL_RESOURCE = new ModelLayerLocation(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "orthus"), "main");

    protected final ModelPart head1;
    protected final ModelPart head2;
    protected final ModelPart mouth1;
    protected final ModelPart mouth2;
    protected final ModelPart body;
    protected final ModelPart mane;
    protected final ModelPart legBackRight;
    protected final ModelPart legBackLeft;
    protected final ModelPart legFrontRight;
    protected final ModelPart legFrontLeft;
    protected final ModelPart tail;

    public OrthusModel(ModelPart root) {
        super(root);
        this.head1 = root.getChild("head1");
        this.head2 = root.getChild("head2");
        this.mouth1 = this.head1.getChild("mouth");
        this.mouth2 = this.head2.getChild("mouth");
        this.body = root.getChild("body");
        this.mane = root.getChild("mane");
        this.legBackRight = root.getChild("leg_back_right");
        this.legBackLeft = root.getChild("leg_back_left");
        this.legFrontRight = root.getChild("leg_front_right");
        this.legFrontLeft = root.getChild("leg_front_left");
        this.tail = root.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition root = meshdefinition.getRoot();

        PartDefinition head1 = root.addOrReplaceChild("head1", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 6.0F, 4.0F, CubeDeformation.NONE)
                .texOffs(16, 14).addBox(-3.0F, -5.0F, -2.0F, 2.0F, 2.0F, 1.0F, CubeDeformation.NONE)
                .texOffs(16, 14).addBox(1.0F, -5.0F, -2.0F, 2.0F, 2.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(-2.0F, 13.5F, -7.0F));
        head1.addOrReplaceChild("mouth", CubeListBuilder.create()
                .texOffs(0, 10).addBox(-1.5F, -0.0156F, -4.0F, 3.0F, 3.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.0F, -4.0F));

        PartDefinition head2 = root.addOrReplaceChild("head2", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 6.0F, 4.0F, CubeDeformation.NONE)
                .texOffs(16, 14).addBox(-3.0F, -5.0F, -2.0F, 2.0F, 2.0F, 1.0F, CubeDeformation.NONE)
                .texOffs(16, 14).addBox(1.0F, -5.0F, -2.0F, 2.0F, 2.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(2.0F, 13.5F, -7.0F));
        head2.addOrReplaceChild("mouth", CubeListBuilder.create()
                .texOffs(0, 10).addBox(-1.5F, -0.0156F, -4.0F, 3.0F, 3.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.0F, -4.0F));

        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(18, 14).addBox(-4.0F, -2.0F, -3.0F, 6.0F, 9.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(1.0F, 14.0F, 2.0F, 1.5707964F, 0.0F, 0.0F));
        root.addOrReplaceChild("mane", CubeListBuilder.create()
                .texOffs(21, 0).addBox(-4.0F, -3.0F, -3.0F, 8.0F, 6.0F, 7.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 14.0F, -3.0F, 1.5707964F, 0.0F, 0.0F));
        root.addOrReplaceChild("leg_back_right", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(-2.5F, 16.0F, 7.0F));
        root.addOrReplaceChild("leg_back_left", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(2.5F, 16.0F, 7.0F));
        root.addOrReplaceChild("leg_front_right", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(-2.5F, 16.0F, -4.0F));
        root.addOrReplaceChild("leg_front_left", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(2.5F, 16.0F, -4.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(9, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 12.0F, 8.0F));

        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    protected void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
        if (entity.isInSittingPose() || entity.isOrderedToSit()) {
            this.mane.setPos(0.0F, 16.0F, -3.0F);
            this.mane.xRot = 1.2566371F;
            this.mane.yRot = 0.0F;
            this.body.setPos(1.0F, 18.0F, 0.0F);
            this.body.xRot = ((float) Math.PI / 4F);
            this.tail.setPos(0.0F, 21.0F, 6.0F);
            this.legBackRight.setPos(-2.5F, 22.7F, 2.0F);
            this.legBackRight.xRot = ((float) Math.PI * 1.5F);
            this.legBackLeft.setPos(2.5F, 22.7F, 2.0F);
            this.legBackLeft.xRot = ((float) Math.PI * 1.5F);
            this.legFrontRight.xRot = 5.811947F;
            this.legFrontRight.setPos(-2.49F, 17.0F, -4.0F);
            this.legFrontLeft.xRot = 5.811947F;
            this.legFrontLeft.setPos(2.49F, 17.0F, -4.0F);
            this.head1.setPos(-2.0F, 13.5F, -4.0F);
            this.head2.setPos(2.0F, 13.5F, -4.0F);
        } else {
            this.body.setPos(1.0F, 14.0F, 2.0F);
            this.body.xRot = ((float) Math.PI / 2F);
            this.mane.setPos(0.0F, 14.0F, -3.0F);
            this.mane.xRot = this.body.xRot;
            this.tail.setPos(0.0F, 12.0F, 8.0F);
            this.legBackRight.setPos(-2.5F, 16.0F, 7.0F);
            this.legBackLeft.setPos(2.5F, 16.0F, 7.0F);
            this.legFrontRight.setPos(-2.5F, 16.0F, -4.0F);
            this.legFrontLeft.setPos(2.5F, 16.0F, -4.0F);
            this.legBackRight.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
            this.legBackLeft.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
            this.legFrontRight.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
            this.legFrontLeft.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
            this.head1.setPos(-2.0F, 13.5F, -7.0F);
            this.head2.setPos(2.0F, 13.5F, -7.0F);
        }

        float headRoll = entity.getHeadRollAngle(partialTick);
        this.head1.zRot = headRoll;
        this.head2.zRot = -headRoll;

        boolean angry = entity.isAngry();
        boolean interested = entity.isInterested();
        this.mouth1.xRot = (angry ? -0.15F : 0.0F) - (interested ? 0.2F : 0.0F);
        this.mouth2.xRot = (angry ? -0.15F : 0.0F) - (interested ? 0.2F : 0.0F);
        this.tail.xRot = entity.getTailAngle();
    }

    @Override
    public void setupAnim(final HBRenderState<T> state) {
        final T entity = state.entity;
        final float limbSwing = state.walkAnimationPos;
        final float limbSwingAmount = state.walkAnimationSpeed;
        final float netHeadYaw = state.yRot;
        final float headPitch = state.xRot;
        super.setupAnim(state);
        prepareMobModel(entity, limbSwing, limbSwingAmount, state.partialTick);
        this.head1.xRot = headPitch * ((float) Math.PI / 180F);
        this.head1.yRot = netHeadYaw * ((float) Math.PI / 180F) - 0.25F;
        this.head2.xRot = headPitch * ((float) Math.PI / 180F);
        this.head2.yRot = netHeadYaw * ((float) Math.PI / 180F) + 0.25F;
        if (state.isBaby) {
            HBModelUtil.applyBabyPose(List.of(this.head1, this.head2), 1.0F, 5.0F, 2.0F);
            HBModelUtil.applyBabyPose(List.of(this.body, this.mane, this.legBackRight, this.legBackLeft, this.legFrontRight, this.legFrontLeft, this.tail), 0.5F, 24.0F, 0.0F);
        }
    }
}

package com.skd.hellasbestiary.client.entity.model;

import net.minecraft.client.model.EntityModel;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.boss.HydraHead;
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

public class HydraHeadModel<T extends HydraHead> extends EntityModel<HBRenderState<T>> {
    public static final ModelLayerLocation HYDRA_HEAD_MODEL_RESOURCE = new ModelLayerLocation(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "hydra_head"), "hydra_head");

    protected final ModelPart severedNeck;
    protected final ModelPart neck;
    protected final ModelPart neck1;
    protected final ModelPart neck2;
    protected final ModelPart neck3;
    protected final ModelPart head;
    protected final ModelPart mouth;

    public HydraHeadModel(final ModelPart root) {
        super(root);
        this.severedNeck = root.getChild("severed_neck");
        this.neck = root.getChild("neck");
        this.neck1 = neck.getChild("neck1");
        this.neck2 = neck1.getChild("neck2");
        this.neck3 = neck2.getChild("neck3");
        this.head = neck3.getChild("head");
        this.mouth = head.getChild("mouth");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("severed_neck", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, -9.0F, 0.0F, 4.0F, 10.0F, 6.0F, CubeDeformation.NONE)
                .texOffs(25, 22).addBox(-1.0F, -8.0F, 6.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 24.0F, 1.0F, 0.5236F, 0.0F, 0.0F));

        PartDefinition neck = partdefinition.addOrReplaceChild("neck", CubeListBuilder.create(), PartPose.offset(0.0F, 22.0F, -3.0F));
        PartDefinition neck1 = neck.addOrReplaceChild("neck1", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, -9.0F, 0.0F, 4.0F, 10.0F, 6.0F, CubeDeformation.NONE)
                .texOffs(25, 22).addBox(-1.0F, -8.0F, 6.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 2.0F, -3.0F, 0.5236F, 0.0F, 0.0F));
        PartDefinition neck2 = neck1.addOrReplaceChild("neck2", CubeListBuilder.create().texOffs(0, 16).addBox(-2.01F, -10.0F, 0.0F, 4.0F, 10.0F, 6.0F, CubeDeformation.NONE)
                .texOffs(25, 22).addBox(-1.0F, -10.0F, 6.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
        PartDefinition neck3 = neck2.addOrReplaceChild("neck3", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, -10.0F, 0.0F, 4.0F, 10.0F, 6.0F, CubeDeformation.NONE)
                .texOffs(25, 22).addBox(-1.0F, -9.0F, 6.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, -0.1745F, 0.0F, 0.0F));
        PartDefinition head = neck3.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 8.0F, 8.0F, CubeDeformation.NONE)
                .texOffs(33, 0).addBox(-3.0F, -4.0F, -10.0F, 6.0F, 3.0F, 6.0F, CubeDeformation.NONE)
                .texOffs(38, 25).addBox(-2.5F, -3.25F, -9.5F, 5.0F, 3.0F, 4.0F, CubeDeformation.NONE)
                .texOffs(25, 22).addBox(-1.0F, -8.0F, 4.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE), PartPose.offset(0.0F, -9.0F, 3.0F));
        head.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(33, 9).addBox(-3.0F, 0.0F, -6.0F, 6.0F, 1.0F, 6.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -1.0F, -4.0F, 0.2618F, 0.0F, 0.0F));

        PartDefinition leftLowerHorn = head.addOrReplaceChild("left_lower_horn", CubeListBuilder.create().texOffs(56, 27).addBox(-2.0F, -3.0F, -2.0F, 2.0F, 3.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(3.0F, -6.0F, 1.0F, 0.0F, 0.0F, 0.5236F));
        PartDefinition leftMiddleHorn = leftLowerHorn.addOrReplaceChild("left_middle_horn", CubeListBuilder.create().texOffs(56, 22).addBox(-2.0F, -3.0F, -2.0F, 2.0F, 3.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.5236F, 0.0873F, 0.0F));
        leftMiddleHorn.addOrReplaceChild("left_upper_horn", CubeListBuilder.create().texOffs(56, 17).addBox(-2.0F, -4.0F, -1.0F, 2.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 1.0472F, 0.0873F, 0.0F));

        PartDefinition rightLowerHorn = head.addOrReplaceChild("right_lower_horn", CubeListBuilder.create().texOffs(56, 27).addBox(0.0F, -3.0F, -2.0F, 2.0F, 3.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.0F, -6.0F, 1.0F, 0.0F, 0.0F, -0.5236F));
        PartDefinition rightMiddleHorn = rightLowerHorn.addOrReplaceChild("right_middle_horn", CubeListBuilder.create().texOffs(56, 22).addBox(-1.0F, -3.0F, -2.0F, 2.0F, 3.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.0F, -3.0F, 0.0F, 0.5236F, -0.0873F, 0.0F));
        rightMiddleHorn.addOrReplaceChild("right_upper_horn", CubeListBuilder.create().texOffs(56, 17).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 1.0472F, -0.0873F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    @Override
    public void setupAnim(final HBRenderState<T> state) {
        final T entityIn = state.entity;
        final float limbSwing = state.walkAnimationPos;
        final float limbSwingAmount = state.walkAnimationSpeed;
        final float netHeadYaw = state.yRot;
        final float headPitch = state.xRot;
        super.setupAnim(state);
        prepareMobModel(entityIn, limbSwing, limbSwingAmount, state.partialTick);

        final float spawnPercent = entityIn.getSpawnPercent(state.partialTick);
        neck.visible = !entityIn.isSevered() && !entityIn.isCharred() && spawnPercent > 0.0F;

        float yaw = netHeadYaw * ((float) Math.PI / 180F);
        head.xRot = headPitch * ((float) Math.PI / 180F);
        head.yRot = yaw * 0.4F;
        neck1.yRot = yaw * 0.1F;
        neck2.yRot = yaw * 0.2F;
        neck3.yRot = yaw * 0.3F;

        severedNeck.xRot = neck1.xRot + neck.xRot;
        severedNeck.yRot = neck1.yRot + neck.yRot;
        severedNeck.zRot = neck1.zRot + neck.zRot;
        severedNeck.setPos(neck.x, neck.y + 2, neck.z - 3);
        // move the whole head forward
        severedNeck.z += 4.0F;
        // the head and the neck grow from the severed portion
        neck.setPos(neck.x * spawnPercent, 16.0F * (1.0F - spawnPercent) + neck.y * spawnPercent, neck.z * spawnPercent + 4.0F);
        neck.xScale = neck.yScale = neck.zScale = spawnPercent;
    }

    protected void prepareMobModel(T entityIn, float limbSwing, float limbSwingAmount, float partialTick) {
        final float idleSwingCos = Mth.cos((31 * entityIn.getId() + entityIn.tickCount + partialTick) * 0.19F);
        final float swingPercent = entityIn.getSwingAnimation(partialTick);
        final float swing = Mth.cos((swingPercent - 0.5F) * (float) Math.PI);
        mouth.xRot = (0.2618F + 0.45F * swing + 0.08F * idleSwingCos);
        neck1.xRot = 0.5236F + swing * 0.78F;
        neck2.xRot = -0.3491F + idleSwingCos * 0.04F;
        neck3.xRot = -0.1745F + idleSwingCos * 0.02F;
    }

}

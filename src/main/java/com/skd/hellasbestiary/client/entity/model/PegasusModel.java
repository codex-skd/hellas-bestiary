package com.skd.hellasbestiary.client.entity.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.Pegasus;
import net.minecraft.client.model.HorseModel;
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
import net.minecraft.util.Mth;

public class PegasusModel<T extends Pegasus> extends HorseModel<T> {
    public static final ModelLayerLocation PEGASUS_MODEL_RESOURCE = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "pegasus"), "main");
    public static final ModelLayerLocation PEGASUS_MARKINGS_MODEL_RESOURCE = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "pegasus"), "markings");

    private final ModelPart leftWing;
    private final ModelPart leftOuterWing;
    private final ModelPart rightWing;
    private final ModelPart rightOuterWing;

    public PegasusModel(final ModelPart root) {
        super(root);
        this.leftWing = root.getChild("left_wing");
        this.leftOuterWing = this.leftWing.getChild("left_outer_wing");
        this.rightWing = root.getChild("right_wing");
        this.rightOuterWing = this.rightWing.getChild("right_outer_wing");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = HorseModel.createBodyMesh(CubeDeformation.NONE);
        PartDefinition partdefinition = meshdefinition.getRoot();
        // the wings have their own texture, HorseModel does not draw them and its layer renders them separately
        partdefinition.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 0).mirror()
                .addBox(-6.0F, 0.0F, 0.0F, 11.0F, 10.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.0F, 3.0F, -1.0F, 0.0F, -1.5708F, 0.0F))
                .addOrReplaceChild("left_outer_wing", CubeListBuilder.create().texOffs(0, 21).mirror()
                .addBox(-6.0F, 0.0F, 0.0F, 11.0F, 10.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 10.0F, 0.0F));
        partdefinition.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-6.0F, 0.0F, 0.0F, 11.0F, 10.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.0F, 3.0F, -1.0F, 0.0F, 1.5708F, 0.0F))
                .addOrReplaceChild("right_outer_wing", CubeListBuilder.create().texOffs(0, 21)
                .addBox(-6.0F, 0.0F, 0.0F, 11.0F, 10.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 10.0F, 0.0F));
        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
        float wingSpan = 0.4F;
        float wingSpeed = 0.08F;
        if (entity.isFlying()) {
            wingSpan += 0.2F;
        }
        if (entity.isVehicle()) {
            wingSpeed += 0.32F;
        }
        final float wingAngle = Mth.cos((entity.tickCount + entity.getId() * 3 + partialTick) * wingSpeed) * wingSpan;
        this.leftWing.zRot = -(1.5708F + wingAngle * 0.75F);
        this.leftOuterWing.xRot = -(wingAngle * 0.5F);
        this.rightWing.zRot = 1.5708F + wingAngle * 0.75F;
        this.rightOuterWing.xRot = this.leftOuterWing.xRot;
    }

    public void renderWings(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay) {
        this.leftWing.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        this.rightWing.render(poseStack, vertexConsumer, packedLight, packedOverlay);
    }
}

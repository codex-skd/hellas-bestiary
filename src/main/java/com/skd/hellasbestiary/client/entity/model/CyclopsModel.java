package com.skd.hellasbestiary.client.entity.model;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

public class CyclopsModel<T extends LivingEntity> extends GiganteModel<T> {

    public static final ModelLayerLocation CYCLOPS_MODEL_RESOURCE = new ModelLayerLocation(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "cyclops"), "cyclops");

    public CyclopsModel(final ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = GiganteModel.createGiganteMesh(CubeDeformation.NONE);
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -2.0F, -5.0F, 10.0F, 10.0F, 10.0F, CubeDeformation.NONE)
                .texOffs(0, 0).addBox(-2.0F, 1.0F, -6.0F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 64);
    }

    @Override
    public void translateToHand(final HumanoidRenderState state, final HumanoidArm side, final PoseStack poseStack) {
        super.translateToHand(state, side, poseStack);
        if (side == HumanoidArm.LEFT) {
            float dX = 1.0F / 16.0F;
            float dZ = 2.0F / 16.0F;
            poseStack.translate(dX, 0.0D, dZ);
        }
    }
}

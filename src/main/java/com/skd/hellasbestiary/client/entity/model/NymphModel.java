package com.skd.hellasbestiary.client.entity.model;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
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
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;

public class NymphModel<T extends PathfinderMob> extends HBHumanoidModel<T> {
    public static final ModelLayerLocation NYMPH_LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "nymph"), "nymph");

    public NymphModel(ModelPart root, boolean hatVisible) {
        super(root);
        this.hat.visible = hatVisible;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, -7.0F, -3.5F, 7.0F, 7.0F, 7.0F, CubeDeformation.NONE)
                .texOffs(21, 0).addBox(-3.5F, 0.0F, 2.5F, 7.0F, 5.0F, 1.0F, CubeDeformation.NONE), PartPose.ZERO);

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 16).addBox(-3.0F, 0.0F, -1.5F, 6.0F, 12.0F, 3.0F, CubeDeformation.NONE), PartPose.ZERO);
        body.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(30, 7).addBox(-2.99F, 0.3473F, -2.5F, 6.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 1.0F, 1.0F, -0.1745F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(19, 16).addBox(0.0F, -2.0F, -1.5F, 2.0F, 12.0F, 3.0F, CubeDeformation.NONE), PartPose.offset(3.0F, 2.0F, 0.0F));
        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(29, 16).addBox(-2.0F, -2.0F, -1.5F, 2.0F, 12.0F, 3.0F, CubeDeformation.NONE), PartPose.offset(-3.0F, 2.0F, 0.0F));

        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(40, 16).addBox(-1.49F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F, CubeDeformation.NONE), PartPose.offset(1.5F, 12.0F, 0.0F));
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(52, 16).addBox(-1.51F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F, CubeDeformation.NONE), PartPose.offset(-1.5F, 12.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    @Override
    public void setupAnim(final HBRenderState<T> state) {
        final T entity = state.entity;
        ItemStack item = entity.getMainHandItem();
        if (item.getUseAnimation() == ItemUseAnimation.TRIDENT && entity.isAggressive()) {
            if (entity.getMainArm() == HumanoidArm.RIGHT) {
                state.rightArmPose = HumanoidModel.ArmPose.THROW_TRIDENT;
            } else {
                state.leftArmPose = HumanoidModel.ArmPose.THROW_TRIDENT;
            }
        } else {
            state.rightArmPose = state.leftArmPose = HumanoidModel.ArmPose.EMPTY;
        }
        super.setupAnim(state);
        leftArm.setPos(3.0F, 2.0F, 0.0F);
        rightArm.setPos(-3.0F, 2.0F, 0.0F);
        leftLeg.setPos(1.5F, 12.0F, 0.0F);
        rightLeg.setPos(-1.5F, 12.0F, 0.0F);
        // lie down while swimming
        if (state.swimAmount > 0.0F) {
            this.root().setPos(0.0F, state.swimAmount * 22.0F, state.swimAmount * -6.4F);
            this.root().xRot = state.swimAmount * ((float) Math.PI / 2F);
        }
    }
}

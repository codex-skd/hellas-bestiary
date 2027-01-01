package com.skd.hellasbestiary.client.entity.model;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.monster.Drakaina;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;

public class DrakainaModel<T extends Drakaina> extends NagaModel<T> {

    public static final ModelLayerLocation DRAKAINA_MODEL_RESOURCE = new ModelLayerLocation(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "drakaina"), "drakaina");

    public DrakainaModel(final ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = NagaModel.createMesh(CubeDeformation.NONE, 0.0F);
        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(final HBRenderState<T> state) {
        final T entity = state.entity;
        final float limbSwing = state.walkAnimationPos;
        final float limbSwingAmount = state.walkAnimationSpeed;
        // set arm poses
        final ItemStack item = entity.getMainHandItem();
        if (entity.isAggressive() && item.getItem() instanceof BowItem) {
            if (entity.getMainArm() == HumanoidArm.RIGHT) {
                state.rightArmPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
            } else {
                state.leftArmPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
            }
        } else {
            state.rightArmPose = state.leftArmPose = HumanoidModel.ArmPose.EMPTY;
        }
        // super method
        super.setupAnim(state);
        prepareMobModel(entity, limbSwing, limbSwingAmount, state.partialTick);
        leftArm.x = 4.0F;
        leftArm.z = -2.0F;
        rightArm.x = -4.0F;
        rightArm.z = -2.0F;
    }

    protected void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
        // animate snake body
        final float limbSwingCos = (float) Math.cos(limbSwing);
        upperTail.yRot = limbSwingCos * 0.1F;
        lowerTail1.zRot = limbSwingCos * 0.67F;
        lowerTail2.zRot = limbSwingCos * -0.75F;
        lowerTail3.zRot = limbSwingCos * 0.4F;
    }
}

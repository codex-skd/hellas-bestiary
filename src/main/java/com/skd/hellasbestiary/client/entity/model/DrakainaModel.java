package com.skd.hellasbestiary.client.entity.model;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.monster.Drakaina;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;

public class DrakainaModel<T extends Drakaina> extends NagaModel<T> {

    public static final ModelLayerLocation DRAKAINA_MODEL_RESOURCE = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "drakaina"), "drakaina");

    public DrakainaModel(final ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = NagaModel.createMesh(CubeDeformation.NONE, 0.0F);
        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // set arm poses
        final ItemStack item = entity.getMainHandItem();
        if (entity.isAggressive() && item.getItem() instanceof BowItem) {
            if (entity.getMainArm() == HumanoidArm.RIGHT) {
                this.rightArmPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
            } else {
                this.leftArmPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
            }
        } else {
            this.rightArmPose = this.leftArmPose = HumanoidModel.ArmPose.EMPTY;
        }
        // super method
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        leftArm.x = 4.0F;
        leftArm.z = -2.0F;
        rightArm.x = -4.0F;
        rightArm.z = -2.0F;
    }

    @Override
    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
        // animate snake body
        final float limbSwingCos = (float) Math.cos(limbSwing);
        upperTail.yRot = limbSwingCos * 0.1F;
        lowerTail1.zRot = limbSwingCos * 0.67F;
        lowerTail2.zRot = limbSwingCos * -0.75F;
        lowerTail3.zRot = limbSwingCos * 0.4F;
    }
}

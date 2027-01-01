package com.skd.hellasbestiary.client.entity.model;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Function;

/**
 * Base of the humanoid models of the mod.
 *
 * <p>The vanilla animation starts from the pose declared in the mesh and adds to
 * it, while the models of the mod were made for an animation that first moved
 * the limbs to the standard humanoid positions. Those positions are therefore
 * set as the initial pose, and each model moves its parts from there.</p>
 */
public class HBHumanoidModel<T extends LivingEntity> extends HumanoidModel<HBRenderState<T>> {

    public HBHumanoidModel(final ModelPart root) {
        this(root, RenderTypes::entityCutout);
    }

    public HBHumanoidModel(final ModelPart root, final Function<Identifier, RenderType> renderType) {
        super(root, renderType);
        final PartPose headPose = this.head.getInitialPose();
        this.head.setInitialPose(PartPose.offsetAndRotation(headPose.x(), 0.0F, headPose.z(), 0.0F, 0.0F, headPose.zRot()));
        final PartPose bodyPose = this.body.getInitialPose();
        this.body.setInitialPose(PartPose.offsetAndRotation(bodyPose.x(), 0.0F, bodyPose.z(), 0.0F, 0.0F, bodyPose.zRot()));
        this.rightArm.setInitialPose(PartPose.offset(-5.0F, 2.0F, 0.0F));
        this.leftArm.setInitialPose(PartPose.offset(5.0F, 2.0F, 0.0F));
        this.rightLeg.setInitialPose(PartPose.offset(this.rightLeg.getInitialPose().x(), 12.0F, 0.0F));
        this.leftLeg.setInitialPose(PartPose.offset(this.leftLeg.getInitialPose().x(), 12.0F, 0.0F));
        this.resetPose();
    }
}

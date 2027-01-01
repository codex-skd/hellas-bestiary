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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;

public class TritonModel<T extends Mob> extends HBHumanoidModel<T> {

    public static final ModelLayerLocation TRITON_MODEL_RESOURCE = new ModelLayerLocation(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "triton"), "triton");

    protected final ModelPart chest;
    protected final ModelPart upperTail;
    protected final ModelPart middleTail;
    protected final ModelPart lowerTail;

    public TritonModel(final ModelPart root) {
        super(root);
        this.chest = body.getChild("chest");
        this.upperTail = root.getChild("upper_tail");
        this.middleTail = upperTail.getChild("middle_tail");
        this.lowerTail = middleTail.getChild("lower_tail");

        // hide legs
        this.leftLeg.visible = false;
        this.rightLeg.visible = false;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE), PartPose.offset(0.0F, -2.0F, 0.0F));
        partdefinition.getChild("head").addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.ZERO);

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, -2.0F, -2.0F, 8.0F, 12.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(0, 17).addBox(-4.01F, 0.0F, 0.0F, 8.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -1.0F, -2.0F, -0.2182F, 0.0F, 0.0F));

        PartDefinition upper_tail = partdefinition.addOrReplaceChild("upper_tail", CubeListBuilder.create().texOffs(0, 32).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 6.0F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 10.0F, 2.0F, -0.2618F, 0.0F, 0.0F));
        PartDefinition middle_tail = upper_tail.addOrReplaceChild("middle_tail", CubeListBuilder.create().texOffs(0, 46).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 6.0F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 6.0F, -4.0F, 0.5236F, 0.0F, 0.0F));
        PartDefinition lower_tail = middle_tail.addOrReplaceChild("lower_tail", CubeListBuilder.create().texOffs(0, 23).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 5.0F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.2618F, 0.0F, 0.0F));
        lower_tail.addOrReplaceChild("fin", CubeListBuilder.create().texOffs(0, 56).addBox(-5.0F, -1.0F, 2.0F, 10.0F, 7.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 5.0F, 0.0F));

        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(0.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(4.0F, 0.0F, 0.0F));
        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(-4.0F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(final HBRenderState<T> state) {
        final T entity = state.entity;
        final float ageInTicks = state.ageInTicks;
        // set pose based on item use animation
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
        // super method
        super.setupAnim(state);
        // reset head position
        this.head.y += -2.0F;
        // reset arm positions
        this.leftArm.x += -1.0F;
        this.leftArm.y += -2.0F;
        this.rightArm.x += 1.0F;
        this.rightArm.y += -2.0F;
        // swimming animation
        if (entity.isSwimming() || entity.isInWater()) {
            final float tailAngle = 0.21F;
            final float tailSpeed = 0.14F;
            // animate tail
            final float cosTail = Mth.cos((ageInTicks + entity.getId() * 3) * tailSpeed) * tailAngle;
            upperTail.xRot = -0.2618F + cosTail * 0.4F;
            middleTail.xRot = 0.5236F + cosTail * 0.6F;
            lowerTail.xRot = 0.2618F + cosTail * 0.8F;
        }
        // lie down while swimming
        if (state.swimAmount > 0.0F) {
            this.root().setPos(0.0F, state.swimAmount * 18.8F, state.swimAmount * -6.4F);
            this.root().xRot = state.swimAmount * ((float) Math.PI / 2F);
        }
    }
}

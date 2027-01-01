package com.skd.hellasbestiary.client.armor;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.HBRenderData;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.util.Set;

public class WingedSandalsModel extends HumanoidModel<HumanoidRenderState> {

    public static final ModelLayerLocation WINGED_SANDALS_MODEL_RESOURCE = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "winged_sandals"), "winged_sandals");

    private final ModelPart leftWing;
    private final ModelPart rightWing;

    public WingedSandalsModel(final ModelPart root) {
        super(root);
        this.leftWing = leftLeg.getChild("left_wing");
        this.rightWing = rightLeg.getChild("right_wing");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(1.9F, 12.0F, 0.0F));
        left_leg.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(16, 18).mirror().addBox(0.0F, -6.0F, -1.0F, 5.0F, 6.0F, 1.0F, CubeDeformation.NONE).mirror(false), PartPose.offsetAndRotation(0.5F, 11.0F, 2.0F, 0.0F, -0.7854F, 0.0F));
        PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(-1.9F, 12.0F, 0.0F));
        right_leg.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(16, 18).addBox(-5.0F, -6.0F, -1.0F, 5.0F, 6.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-0.5F, 11.0F, 2.0F, 0.0F, 0.7854F, 0.0F));

        partdefinition.retainPartsAndChildren(Set.of("left_leg", "right_leg"));
        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    @Override
    public void setupAnim(final HumanoidRenderState state) {
        super.setupAnim(state);
        final HBRenderData.Wearer wearer = state.getRenderDataOrDefault(HBRenderData.WEARER, HBRenderData.Wearer.DEFAULT);
        // animate wings
        final float wingSpeed = wearer.onGround() ? 0.64F : 1.18F;
        final float wingSpan = 0.76854F;
        final float wingAngle = wingSpan - Mth.cos((state.ageInTicks + wearer.id()) * wingSpeed) * wingSpan * 0.65F;
        this.rightWing.yRot = wingAngle;
        this.leftWing.yRot = -wingAngle;
    }
}

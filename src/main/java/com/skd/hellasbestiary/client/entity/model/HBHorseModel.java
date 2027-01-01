package com.skd.hellasbestiary.client.entity.model;

import com.skd.hellasbestiary.client.entity.state.HBHorseRenderState;
import net.minecraft.client.model.animal.equine.AbstractEquineModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

import java.util.List;

/**
 * Base of the horse-like models of the mod. The foals reuse the adult texture,
 * so they keep the adult mesh, reduced, with their own longer legs.
 */
public class HBHorseModel<T extends AbstractHorse> extends AbstractEquineModel<HBHorseRenderState<T>> {

    private final ModelPart leftHindBabyLeg;
    private final ModelPart rightHindBabyLeg;
    private final ModelPart leftFrontBabyLeg;
    private final ModelPart rightFrontBabyLeg;

    public HBHorseModel(final ModelPart root) {
        super(root);
        this.leftHindBabyLeg = root.getChild("left_hind_baby_leg");
        this.rightHindBabyLeg = root.getChild("right_hind_baby_leg");
        this.leftFrontBabyLeg = root.getChild("left_front_baby_leg");
        this.rightFrontBabyLeg = root.getChild("right_front_baby_leg");
    }

    public static MeshDefinition createHorseMesh(final CubeDeformation cubeDeformation) {
        final MeshDefinition meshdefinition = AbstractEquineModel.createBodyMesh(cubeDeformation);
        final PartDefinition root = meshdefinition.getRoot();
        final CubeDeformation babyDeformation = cubeDeformation.extend(0.0F, 5.5F, 0.0F);
        root.addOrReplaceChild("left_hind_baby_leg", CubeListBuilder.create().texOffs(48, 21).mirror()
                .addBox(-3.0F, -1.01F, -1.0F, 4.0F, 11.0F, 4.0F, babyDeformation), PartPose.offset(4.0F, 14.0F, 7.0F));
        root.addOrReplaceChild("right_hind_baby_leg", CubeListBuilder.create().texOffs(48, 21)
                .addBox(-1.0F, -1.01F, -1.0F, 4.0F, 11.0F, 4.0F, babyDeformation), PartPose.offset(-4.0F, 14.0F, 7.0F));
        root.addOrReplaceChild("left_front_baby_leg", CubeListBuilder.create().texOffs(48, 21).mirror()
                .addBox(-3.0F, -1.01F, -1.9F, 4.0F, 11.0F, 4.0F, babyDeformation), PartPose.offset(4.0F, 14.0F, -10.0F));
        root.addOrReplaceChild("right_front_baby_leg", CubeListBuilder.create().texOffs(48, 21)
                .addBox(-1.0F, -1.01F, -1.9F, 4.0F, 11.0F, 4.0F, babyDeformation), PartPose.offset(-4.0F, 14.0F, -10.0F));
        return meshdefinition;
    }

    @Override
    public void setupAnim(final HBHorseRenderState<T> state) {
        super.setupAnim(state);
        this.setupExtraAnim(state);
        this.leftHindLeg.visible = this.rightHindLeg.visible = this.leftFrontLeg.visible = this.rightFrontLeg.visible = !state.isBaby;
        this.leftHindBabyLeg.visible = this.rightHindBabyLeg.visible = this.leftFrontBabyLeg.visible = this.rightFrontBabyLeg.visible = state.isBaby;
        if (state.isBaby) {
            this.leftHindBabyLeg.loadPose(this.leftHindLeg.storePose());
            this.rightHindBabyLeg.loadPose(this.rightHindLeg.storePose());
            this.leftFrontBabyLeg.loadPose(this.leftFrontLeg.storePose());
            this.rightFrontBabyLeg.loadPose(this.rightFrontLeg.storePose());
            HBModelUtil.applyBabyPose(List.of(this.headParts), 1.5F / 2.7272F, 16.2F, 1.36F);
            HBModelUtil.applyBabyPose(this.babyBodyParts(), 0.5F, 20.0F, 0.0F);
        }
    }

    /**
     * Animates the parts added by the subclass, before the foal scale is applied.
     */
    protected void setupExtraAnim(final HBHorseRenderState<T> state) {
    }

    protected List<ModelPart> babyBodyParts() {
        return List.of(this.body, this.leftHindBabyLeg, this.rightHindBabyLeg, this.leftFrontBabyLeg, this.rightFrontBabyLeg);
    }
}

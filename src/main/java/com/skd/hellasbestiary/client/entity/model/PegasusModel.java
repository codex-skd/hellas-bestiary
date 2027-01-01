package com.skd.hellasbestiary.client.entity.model;

import java.util.ArrayList;
import java.util.List;
import com.skd.hellasbestiary.client.entity.state.HBHorseRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.Pegasus;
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

public class PegasusModel<T extends Pegasus> extends HBHorseModel<T> {
    public static final ModelLayerLocation PEGASUS_MODEL_RESOURCE = new ModelLayerLocation(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "pegasus"), "main");

    private final ModelPart wings;
    private final ModelPart leftWing;
    private final ModelPart leftOuterWing;
    private final ModelPart rightWing;
    private final ModelPart rightOuterWing;

    public PegasusModel(final ModelPart root) {
        super(root);
        this.wings = root.getChild("wings");
        this.leftWing = this.wings.getChild("left_wing");
        this.leftOuterWing = this.leftWing.getChild("left_outer_wing");
        this.rightWing = this.wings.getChild("right_wing");
        this.rightOuterWing = this.rightWing.getChild("right_outer_wing");
        // the wings have their own texture and are drawn by their own layer
        this.wings.visible = false;
    }

    /**
     * Creates an instance that only draws the wings, used by its own layer.
     */
    public static <T extends Pegasus> PegasusModel<T> createWings(final ModelPart root) {
        final PegasusModel<T> model = new PegasusModel<>(root);
        HBModelUtil.showOnly(model.root(), model.wings);
        return model;
    }

    public static LayerDefinition createBodyLayer() {
        final MeshDefinition meshdefinition = HBHorseModel.createHorseMesh(CubeDeformation.NONE);
        final PartDefinition partdefinition = meshdefinition.getRoot();
        final PartDefinition wings = partdefinition.addOrReplaceChild("wings", CubeListBuilder.create(), PartPose.ZERO);
        final PartDefinition leftWing = wings.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 0).mirror()
                .addBox(-6.0F, 0.0F, 0.0F, 11.0F, 10.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(5.0F, 3.0F, -1.0F, 0.0F, -1.5708F, 0.0F));
        leftWing.addOrReplaceChild("left_outer_wing", CubeListBuilder.create().texOffs(0, 21).mirror()
                .addBox(-6.0F, 0.0F, 0.0F, 11.0F, 10.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 10.0F, 0.0F));
        final PartDefinition rightWing = wings.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-6.0F, 0.0F, 0.0F, 11.0F, 10.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-5.0F, 3.0F, -1.0F, 0.0F, 1.5708F, 0.0F));
        rightWing.addOrReplaceChild("right_outer_wing", CubeListBuilder.create().texOffs(0, 21)
                .addBox(-6.0F, 0.0F, 0.0F, 11.0F, 10.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 10.0F, 0.0F));
        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    protected void setupExtraAnim(final HBHorseRenderState<T> state) {
        final T entity = state.entity;
        float wingSpan = 0.4F;
        float wingSpeed = 0.08F;
        if (entity.isFlying()) {
            wingSpan += 0.2F;
        }
        if (entity.isVehicle()) {
            wingSpeed += 0.32F;
        }
        final float wingAngle = Mth.cos((state.ageInTicks + entity.getId() * 3) * wingSpeed) * wingSpan;
        this.leftWing.zRot = -(1.5708F + wingAngle * 0.75F);
        this.leftOuterWing.xRot = -(wingAngle * 0.5F);
        this.rightWing.zRot = 1.5708F + wingAngle * 0.75F;
        this.rightOuterWing.xRot = this.leftOuterWing.xRot;
    }

    @Override
    protected List<ModelPart> babyBodyParts() {
        final List<ModelPart> parts = new ArrayList<>(super.babyBodyParts());
        parts.add(this.wings);
        return parts;
    }
}

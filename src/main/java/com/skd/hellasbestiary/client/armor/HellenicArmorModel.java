package com.skd.hellasbestiary.client.armor;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.LayerDefinitions;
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

import java.util.Set;

/**
 * The helmet with its crest. The other pieces use the vanilla armor models.
 */
public class HellenicArmorModel extends HumanoidModel<HumanoidRenderState> {

    public static final ModelLayerLocation HELLENIC_ARMOR_MODEL_RESOURCE = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "hellenic_armor"), "hellenic_armor");

    public HellenicArmorModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = HumanoidModel.createMesh(LayerDefinitions.OUTER_ARMOR_DEFORMATION, 0.0F);
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, LayerDefinitions.OUTER_ARMOR_DEFORMATION), PartPose.ZERO);

        head.addOrReplaceChild("crest", CubeListBuilder.create()
                .texOffs(0, 33).addBox(-12.85F, -0.5F, -1.15F, 10.0F, 1.0F, 9.0F, new CubeDeformation(0.85F, 0.0F, 0.85F))
                .texOffs(0, 18).addBox(-13.85F, -0.5F, -2.15F, 12.0F, 1.0F, 11.0F, new CubeDeformation(1.0F, 0.0F, 1.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5708F));

        partdefinition.retainPartsAndChildren(Set.of("head"));
        return LayerDefinition.create(meshdefinition, 64, 64);
    }
}

package com.skd.hellasbestiary.client.entity.model;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.monster.Cyprian;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class CyprianModel<T extends Cyprian> extends CentaurModel<T> {

    public static final ModelLayerLocation CYPRIAN_MODEL_RESOURCE = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "cyprian"), "cyprian");

    public CyprianModel(final ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = CentaurModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition partdefinition = meshdefinition.getRoot();
        HBModelUtil.addOrReplaceBullHead(partdefinition, "head", 58, 48);

        return LayerDefinition.create(meshdefinition, 64, 64);
    }
}

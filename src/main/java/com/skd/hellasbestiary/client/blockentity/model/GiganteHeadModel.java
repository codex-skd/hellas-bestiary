package com.skd.hellasbestiary.client.blockentity.model;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;

public class GiganteHeadModel extends Model<Unit> implements HeadedModel {
    public static final ModelLayerLocation GIGANTE_HEAD_MODEL_RESOURCE = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "gigante_head"), "gigante_head");

    protected ModelPart head;

    public GiganteHeadModel(final ModelPart root) {
        super(root, RenderTypes::entityCutout);
        this.head = root.getChild("head");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, 0.0F, -5.0F, 10.0F, 10.0F, 10.0F, CubeDeformation.NONE), PartPose.offset(-5.0F, -10.0F, -5.0F));

        return LayerDefinition.create(meshdefinition, 128, 64);
    }

    @Override
    public ModelPart getHead() {
        return this.head;
    }
}

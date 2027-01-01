package com.skd.hellasbestiary.client.blockentity.model;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.HBModelUtil;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;

public class OrthusHeadModel extends Model<Unit> implements HeadedModel {
    public static final ModelLayerLocation ORTHUS_HEAD_MODEL_RESOURCE = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "orthus_head"), "orthus_head");

    protected ModelPart head;

    public OrthusHeadModel(final ModelPart root) {
        super(root, RenderTypes::entityCutout);
        this.head = root.getChild("head");
        head.setPos(0.0F, 0.0F, 2.0F);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        HBModelUtil.addOrReplaceOrthusHead(partdefinition, "head", 0.0F);

        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    @Override
    public ModelPart getHead() {
        return this.head;
    }
}

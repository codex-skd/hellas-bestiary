package com.skd.hellasbestiary.client.entity.model;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;

public class SpearModel extends Model<Unit> {

    public static final ModelLayerLocation SPEAR_MODEL_RESOURCE = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "spear"), "spear");

    public SpearModel(final ModelPart root) {
        super(root, RenderTypes::entityCutout);
    }
}

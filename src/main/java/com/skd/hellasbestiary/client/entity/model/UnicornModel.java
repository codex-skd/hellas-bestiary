package com.skd.hellasbestiary.client.entity.model;

import com.skd.hellasbestiary.client.entity.state.HBHorseRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.Unicorn;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;

public class UnicornModel<T extends Unicorn> extends HBHorseModel<T> {
    public static final ModelLayerLocation UNICORN_MODEL_RESOURCE = new ModelLayerLocation(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "unicorn"), "main");

    private final ModelPart horn;

    public UnicornModel(final ModelPart root) {
        super(root);
        this.horn = root.getChild("horn");
        // the horn has its own texture and is drawn by its own layer
        this.horn.visible = false;
    }

    /**
     * Creates an instance that only draws the horn, used by its own layer.
     */
    public static <T extends Unicorn> UnicornModel<T> createHorn(final ModelPart root) {
        final UnicornModel<T> model = new UnicornModel<>(root);
        HBModelUtil.showOnly(model.root(), model.horn);
        return model;
    }

    public static LayerDefinition createBodyLayer() {
        final MeshDefinition meshdefinition = HBHorseModel.createHorseMesh(CubeDeformation.NONE);
        final PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("horn", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -21.0F, 0.5F, 1.0F, 5.0F, 1.0F, CubeDeformation.NONE)
                .texOffs(0, 6).addBox(-1.0F, -16.0F, 0.0F, 2.0F, 5.0F, 2.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 4.0F, -12.0F));
        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    protected void setupExtraAnim(final HBHorseRenderState<T> state) {
        this.horn.loadPose(this.headParts.storePose());
    }
}

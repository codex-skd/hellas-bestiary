package com.skd.hellasbestiary.client.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.GoldenRamModel;
import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.entity.GoldenRam;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class GoldenRamHornLayer<T extends GoldenRam> extends RenderLayer<HBRenderState<T>, GoldenRamModel<T>> {

    private static final Identifier HORN_TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/golden_ram/golden_ram_horn.png");

    private final GoldenRamModel<T> layerModel;

    public GoldenRamHornLayer(final RenderLayerParent<HBRenderState<T>, GoldenRamModel<T>> parent) {
        super(parent);
        this.layerModel = new GoldenRamModel<>(createHorns().bakeRoot());
    }

    private static LayerDefinition createHorns() {
        final MeshDefinition mesh = GoldenRamModel.createEmptyMesh();
        final PartDefinition head = mesh.getRoot().getChild("head");
        addOrReplaceRamHorn(head, "left_horn", 3.0F, -2.0F, -4.0F, true);
        addOrReplaceRamHorn(head, "right_horn", -3.0F, -2.0F, -4.0F, false);
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int packedLight,
                       final HBRenderState<T> state, final float yRot, final float xRot) {
        coloredCutoutModelCopyLayerRender(this.layerModel, HORN_TEXTURE, poseStack, collector, packedLight, state, -1, 1);
    }

    static PartDefinition addOrReplaceRamHorn(final PartDefinition root, final String name, final float x, final float y, final float z, final boolean isLeft) {
        int inv = isLeft ? 1 : -1;
        PartDefinition horn = root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offsetAndRotation(x, y, z, 1.3963F, inv * 1.0472F, 0.0F));
        PartDefinition lowerHorn = horn.addOrReplaceChild("lower_" + name, CubeListBuilder.create().texOffs(0, 0)
                .addBox(isLeft ? 0.5F : -1.5F, -4.0F, -2.0F, 1.0F, 4.0F, 2.0F, CubeDeformation.NONE), PartPose.ZERO);
        PartDefinition middleHorn = lowerHorn.addOrReplaceChild("middle_" + name, CubeListBuilder.create().texOffs(0, 6)
                .addBox(isLeft ? 7.49F : -0.51F, -3.0F, 0.0F, 1.0F, 3.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(isLeft ? -7.0F : -1.0F, -4.0F, -2.0F, -0.5236F, 0.0F, 0.0F));
        middleHorn.addOrReplaceChild("top_" + name, CubeListBuilder.create().texOffs(0, 11)
                .addBox(isLeft ? 7.5F : -0.5F, -3.0F, 0.0F, 1.0F, 3.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.5236F, 0.0F, 0.0F));
        return horn;
    }
}

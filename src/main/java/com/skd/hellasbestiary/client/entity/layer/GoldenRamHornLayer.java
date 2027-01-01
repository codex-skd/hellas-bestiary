package com.skd.hellasbestiary.client.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.GoldenRamModel;
import com.skd.hellasbestiary.entity.GoldenRam;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class GoldenRamHornLayer<T extends GoldenRam> extends RenderLayer<T, GoldenRamModel<T>> {
    private static final ResourceLocation HORN_TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/golden_ram/golden_ram_horn.png");
    private final ModelPart hornRoot;
    private final ModelPart head;

    public GoldenRamHornLayer(RenderLayerParent<T, GoldenRamModel<T>> parent) {
        super(parent);
        this.hornRoot = createHorns().bakeRoot();
        this.head = this.hornRoot.getChild("head");
    }

    private static LayerDefinition createHorns() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 6.0F, -8.0F));
        addOrReplaceRamHorn(head, "left_horn", 3.0F, -2.0F, -4.0F, true);
        addOrReplaceRamHorn(head, "right_horn", -3.0F, -2.0F, -4.0F, false);
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) return;
        // apply head transform from parent setup
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        this.head.y = 6.0F + entity.getHeadEatPositionScale(partialTick) * 9.0F;
        this.head.xRot = entity.getHeadEatAngleScale(partialTick);
        // but also keep look direction; better use head eat angle combined: recompute
        float headEat = entity.getHeadEatAngleScale(partialTick);
        if (headEat != 0.0F) {
            this.head.xRot = headEat;
        } else {
            this.head.xRot = headPitch * ((float) Math.PI / 180F);
        }
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.hornRoot.render(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(HORN_TEXTURE)), packedLight, OverlayTexture.NO_OVERLAY);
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

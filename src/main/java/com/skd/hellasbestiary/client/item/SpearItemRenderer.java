package com.skd.hellasbestiary.client.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.hellasbestiary.client.entity.model.SpearModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Renders the 3D model of the spears and the bident while they are held. The texture depends on the name of the item.
 */
public class SpearItemRenderer extends BlockEntityWithoutLevelRenderer {

    private static BlockEntityWithoutLevelRenderer instance;

    private final EntityModelSet entityModelSet;
    private SpearModel model;

    private SpearItemRenderer(final BlockEntityRenderDispatcher dispatcher, final EntityModelSet entityModelSet) {
        super(dispatcher, entityModelSet);
        this.entityModelSet = entityModelSet;
        this.model = new SpearModel(entityModelSet.bakeLayer(SpearModel.SPEAR_MODEL_RESOURCE));
    }

    public static BlockEntityWithoutLevelRenderer getInstance() {
        if (instance == null) {
            instance = new SpearItemRenderer(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        }
        return instance;
    }

    @Override
    public void onResourceManagerReload(final ResourceManager resourceManager) {
        this.model = new SpearModel(this.entityModelSet.bakeLayer(SpearModel.SPEAR_MODEL_RESOURCE));
    }

    @Override
    public void renderByItem(final ItemStack stack, final ItemDisplayContext context, final PoseStack poseStack,
                             final MultiBufferSource bufferSource, final int packedLight, final int packedOverlay) {
        final ResourceLocation name = BuiltInRegistries.ITEM.getKey(stack.getItem());
        final ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(name.getNamespace(), "textures/entity/spear/" + name.getPath() + ".png");
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        final VertexConsumer vertexConsumer = ItemRenderer.getFoilBufferDirect(bufferSource, this.model.renderType(texture), false, stack.hasFoil());
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();
    }
}

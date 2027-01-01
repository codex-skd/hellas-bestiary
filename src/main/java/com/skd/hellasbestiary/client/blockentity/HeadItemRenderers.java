package com.skd.hellasbestiary.client.blockentity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;

public final class HeadItemRenderers {

    private static BlockEntityWithoutLevelRenderer orthusHead;
    private static BlockEntityWithoutLevelRenderer cerberusHead;
    private static BlockEntityWithoutLevelRenderer giganteHead;

    private HeadItemRenderers() {
    }

    public static BlockEntityWithoutLevelRenderer getOrthusHead() {
        if (orthusHead == null) {
            final BlockEntityRenderDispatcher dispatcher = Minecraft.getInstance().getBlockEntityRenderDispatcher();
            final EntityModelSet entityModelSet = Minecraft.getInstance().getEntityModels();
            orthusHead = new OrthusHeadBlockEntityRenderer.OrthusHeadItemStackRenderer(dispatcher, entityModelSet);
        }
        return orthusHead;
    }

    public static BlockEntityWithoutLevelRenderer getGiganteHead() {
        if (giganteHead == null) {
            final BlockEntityRenderDispatcher dispatcher = Minecraft.getInstance().getBlockEntityRenderDispatcher();
            final EntityModelSet entityModelSet = Minecraft.getInstance().getEntityModels();
            giganteHead = new GiganteHeadBlockEntityRenderer.GiganteHeadItemStackRenderer(dispatcher, entityModelSet);
        }
        return giganteHead;
    }

    public static BlockEntityWithoutLevelRenderer getCerberusHead() {
        if (cerberusHead == null) {
            final BlockEntityRenderDispatcher dispatcher = Minecraft.getInstance().getBlockEntityRenderDispatcher();
            final EntityModelSet entityModelSet = Minecraft.getInstance().getEntityModels();
            cerberusHead = new CerberusHeadBlockEntityRenderer.CerberusHeadItemStackRenderer(dispatcher, entityModelSet);
        }
        return cerberusHead;
    }
}

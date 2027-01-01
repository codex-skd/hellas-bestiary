package com.skd.hellasbestiary.client.blockentity;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public class VaseRenderState extends BlockEntityRenderState {
    public ItemStackRenderState item = new ItemStackRenderState();
    public float rotation;
    @Nullable
    public Component name;
    public float namePlateHeight;
}

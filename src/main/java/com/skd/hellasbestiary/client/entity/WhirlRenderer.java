package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.entity.Whirl;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/**
 * The whirl is only made of particles, there is nothing to draw.
 */
public class WhirlRenderer<T extends Whirl> extends EntityRenderer<T, EntityRenderState> {

    public WhirlRenderer(final EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }
}

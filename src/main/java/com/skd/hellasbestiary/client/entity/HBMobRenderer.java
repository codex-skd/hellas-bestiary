package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.world.entity.Mob;

/**
 * Base renderer of the creatures that do not wear items on their head or back.
 */
public abstract class HBMobRenderer<T extends Mob, M extends EntityModel<? super HBRenderState<T>>> extends MobRenderer<T, HBRenderState<T>, M> {

    public HBMobRenderer(final EntityRendererProvider.Context context, final M model, final float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Override
    public HBRenderState<T> createRenderState() {
        return new HBRenderState<>();
    }

    @Override
    public void extractRenderState(final T entity, final HBRenderState<T> state, final float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTick, this.itemModelResolver);
        state.entity = entity;
    }
}

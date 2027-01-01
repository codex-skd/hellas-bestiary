package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.world.entity.Mob;

/**
 * Base renderer of the humanoid creatures, with held items, head items and elytra.
 */
public abstract class HBHumanoidMobRenderer<T extends Mob, M extends HumanoidModel<HBRenderState<T>>> extends HumanoidMobRenderer<T, HBRenderState<T>, M> {

    public HBHumanoidMobRenderer(final EntityRendererProvider.Context context, final M model, final float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Override
    public HBRenderState<T> createRenderState() {
        return new HBRenderState<>();
    }

    @Override
    public void extractRenderState(final T entity, final HBRenderState<T> state, final float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
    }
}

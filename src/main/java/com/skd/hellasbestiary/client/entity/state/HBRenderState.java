package com.skd.hellasbestiary.client.entity.state;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.LivingEntity;

/**
 * Render state shared by the creatures of the mod. It is created, filled and
 * consumed within the same frame, so it can safely carry the entity itself and
 * let models and layers read the animation values they need.
 */
public class HBRenderState<T extends LivingEntity> extends HumanoidRenderState {
    public T entity;
}

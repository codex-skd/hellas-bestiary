package com.skd.hellasbestiary.client.entity.state;

import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

/**
 * Render state of the horse-like creatures, see {@link HBRenderState}.
 */
public class HBHorseRenderState<T extends AbstractHorse> extends EquineRenderState {
    public T entity;
}

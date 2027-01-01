package com.skd.hellasbestiary.client.entity.state;

import com.skd.hellasbestiary.entity.Sparti;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;

/**
 * Render state of the Sparti, see {@link HBRenderState}.
 */
public class SpartiRenderState<T extends Sparti> extends SkeletonRenderState {
    public T entity;
}

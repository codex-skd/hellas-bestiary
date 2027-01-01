package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.model.HBHorseModel;
import com.skd.hellasbestiary.client.entity.state.HBHorseRenderState;
import net.minecraft.client.model.animal.equine.EquineSaddleModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.SimpleEquipmentLayer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

/**
 * Base renderer of the horse-like creatures. The saddle is a separate vanilla layer.
 */
public abstract class HBHorseRenderer<T extends AbstractHorse, M extends HBHorseModel<T>> extends MobRenderer<T, HBHorseRenderState<T>, M> {

    public HBHorseRenderer(final EntityRendererProvider.Context context, final M model, final float shadowRadius) {
        super(context, model, shadowRadius);
        this.addLayer(new SimpleEquipmentLayer<>(this, context.getEquipmentRenderer(), EquipmentClientInfo.LayerType.HORSE_SADDLE,
                state -> state.saddle, new EquineSaddleModel(context.bakeLayer(ModelLayers.SKELETON_HORSE_SADDLE)), null, 2));
    }

    @Override
    public HBHorseRenderState<T> createRenderState() {
        return new HBHorseRenderState<>();
    }

    @Override
    public void extractRenderState(final T entity, final HBHorseRenderState<T> state, final float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
        state.saddle = entity.getItemBySlot(EquipmentSlot.SADDLE).copy();
        state.bodyArmorItem = entity.getBodyArmorItem().copy();
        state.isRidden = entity.isVehicle();
        state.eatAnimation = entity.getEatAnim(partialTick);
        state.standAnimation = entity.getStandAnim(partialTick);
        state.feedingAnimation = entity.getMouthAnim(partialTick);
        state.animateTail = entity.tailCounter > 0;
    }
}

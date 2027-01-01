package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.layer.PegasusMarkingsLayer;
import com.skd.hellasbestiary.client.entity.layer.PegasusWingLayer;
import com.skd.hellasbestiary.client.entity.model.PegasusModel;
import com.skd.hellasbestiary.client.entity.state.HBHorseRenderState;
import com.skd.hellasbestiary.entity.Pegasus;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.equine.Variant;

import java.util.EnumMap;

public class PegasusRenderer<T extends Pegasus> extends HBHorseRenderer<T, PegasusModel<T>> {
    private static final EnumMap<Variant, Identifier> BODY_TEXTURES = new EnumMap<>(Variant.class);

    static {
        BODY_TEXTURES.put(Variant.WHITE, Identifier.withDefaultNamespace("textures/entity/horse/horse_white.png"));
        BODY_TEXTURES.put(Variant.CREAMY, Identifier.withDefaultNamespace("textures/entity/horse/horse_creamy.png"));
        BODY_TEXTURES.put(Variant.CHESTNUT, Identifier.withDefaultNamespace("textures/entity/horse/horse_chestnut.png"));
        BODY_TEXTURES.put(Variant.BROWN, Identifier.withDefaultNamespace("textures/entity/horse/horse_brown.png"));
        BODY_TEXTURES.put(Variant.BLACK, Identifier.withDefaultNamespace("textures/entity/horse/horse_black.png"));
        BODY_TEXTURES.put(Variant.GRAY, Identifier.withDefaultNamespace("textures/entity/horse/horse_gray.png"));
        BODY_TEXTURES.put(Variant.DARK_BROWN, Identifier.withDefaultNamespace("textures/entity/horse/horse_darkbrown.png"));
    }

    public PegasusRenderer(final EntityRendererProvider.Context context) {
        super(context, new PegasusModel<>(context.bakeLayer(PegasusModel.PEGASUS_MODEL_RESOURCE)), 0.75F);
        this.addLayer(new PegasusMarkingsLayer<>(this));
        this.addLayer(new PegasusWingLayer<>(this, context.getModelSet()));
    }

    @Override
    public Identifier getTextureLocation(final HBHorseRenderState<T> state) {
        return BODY_TEXTURES.getOrDefault(state.entity.getVariant(), BODY_TEXTURES.get(Variant.WHITE));
    }
}

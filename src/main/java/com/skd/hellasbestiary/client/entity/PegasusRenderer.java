package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.PegasusMarkingsLayer;
import com.skd.hellasbestiary.client.entity.layer.PegasusWingLayer;
import com.skd.hellasbestiary.client.entity.model.PegasusModel;
import com.skd.hellasbestiary.entity.Pegasus;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Variant;

import java.util.EnumMap;

public class PegasusRenderer<T extends Pegasus> extends MobRenderer<T, PegasusModel<T>> {

    private static final EnumMap<Variant, ResourceLocation> BODY_TEXTURES = new EnumMap<>(Variant.class);

    static {
        BODY_TEXTURES.put(Variant.WHITE, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_white.png"));
        BODY_TEXTURES.put(Variant.CREAMY, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_creamy.png"));
        BODY_TEXTURES.put(Variant.CHESTNUT, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_chestnut.png"));
        BODY_TEXTURES.put(Variant.BROWN, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_brown.png"));
        BODY_TEXTURES.put(Variant.BLACK, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_black.png"));
        BODY_TEXTURES.put(Variant.GRAY, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_gray.png"));
        BODY_TEXTURES.put(Variant.DARK_BROWN, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_darkbrown.png"));
    }

    public PegasusRenderer(EntityRendererProvider.Context context) {
        super(context, new PegasusModel<>(context.bakeLayer(PegasusModel.PEGASUS_MODEL_RESOURCE)), 0.75F);
        this.addLayer(new PegasusMarkingsLayer<>(this, context.getModelSet()));
        this.addLayer(new PegasusWingLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return BODY_TEXTURES.getOrDefault(entity.getVariant(), BODY_TEXTURES.get(Variant.WHITE));
    }
}

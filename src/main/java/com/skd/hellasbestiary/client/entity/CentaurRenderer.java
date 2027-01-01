package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.HalfHorseLayer;
import com.skd.hellasbestiary.client.entity.layer.HalfHorseMarkingsLayer;
import com.skd.hellasbestiary.client.entity.layer.QuiverLayer;
import com.skd.hellasbestiary.client.entity.model.CentaurModel;
import com.skd.hellasbestiary.entity.monster.Centaur;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Variant;

import java.util.EnumMap;

public class CentaurRenderer<T extends Centaur> extends HumanoidMobRenderer<T, CentaurModel<T>> {

    public static final EnumMap<Variant, ResourceLocation> BODY_TEXTURE_MAP = new EnumMap<>(Variant.class);

    static {
        BODY_TEXTURE_MAP.put(Variant.BLACK, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/centaur/black.png"));
        BODY_TEXTURE_MAP.put(Variant.BROWN, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/centaur/brown.png"));
        BODY_TEXTURE_MAP.put(Variant.CHESTNUT, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/centaur/chestnut.png"));
        BODY_TEXTURE_MAP.put(Variant.CREAMY, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/centaur/creamy.png"));
        BODY_TEXTURE_MAP.put(Variant.DARK_BROWN, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/centaur/darkbrown.png"));
        BODY_TEXTURE_MAP.put(Variant.GRAY, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/centaur/gray.png"));
        BODY_TEXTURE_MAP.put(Variant.WHITE, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/centaur/white.png"));
    }

    public CentaurRenderer(final EntityRendererProvider.Context context) {
        super(context, new CentaurModel<>(context.bakeLayer(CentaurModel.CENTAUR_MODEL_RESOURCE)), 0.75F);
        this.addLayer(new HalfHorseLayer<>(this, context.getModelSet()));
        this.addLayer(new HalfHorseMarkingsLayer<>(this, context.getModelSet()));
        this.addLayer(new QuiverLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(final T entity) {
        return BODY_TEXTURE_MAP.getOrDefault(entity.getVariant(), BODY_TEXTURE_MAP.get(Variant.BROWN));
    }
}

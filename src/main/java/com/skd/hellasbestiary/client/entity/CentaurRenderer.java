package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.HalfHorseLayer;
import com.skd.hellasbestiary.client.entity.layer.HalfHorseMarkingsLayer;
import com.skd.hellasbestiary.client.entity.layer.QuiverLayer;
import com.skd.hellasbestiary.client.entity.model.CentaurModel;
import com.skd.hellasbestiary.entity.monster.Centaur;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.equine.Variant;

import java.util.EnumMap;

public class CentaurRenderer<T extends Centaur> extends HBHumanoidMobRenderer<T, CentaurModel<T>> {

    public static final EnumMap<Variant, Identifier> BODY_TEXTURE_MAP = new EnumMap<>(Variant.class);

    static {
        BODY_TEXTURE_MAP.put(Variant.BLACK, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/centaur/black.png"));
        BODY_TEXTURE_MAP.put(Variant.BROWN, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/centaur/brown.png"));
        BODY_TEXTURE_MAP.put(Variant.CHESTNUT, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/centaur/chestnut.png"));
        BODY_TEXTURE_MAP.put(Variant.CREAMY, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/centaur/creamy.png"));
        BODY_TEXTURE_MAP.put(Variant.DARK_BROWN, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/centaur/darkbrown.png"));
        BODY_TEXTURE_MAP.put(Variant.GRAY, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/centaur/gray.png"));
        BODY_TEXTURE_MAP.put(Variant.WHITE, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/centaur/white.png"));
    }

    public CentaurRenderer(final EntityRendererProvider.Context context) {
        super(context, new CentaurModel<>(context.bakeLayer(CentaurModel.CENTAUR_MODEL_RESOURCE)), 0.75F);
        this.addLayer(new HalfHorseLayer<>(this, context.getModelSet()));
        this.addLayer(new HalfHorseMarkingsLayer<>(this, context.getModelSet()));
        this.addLayer(new QuiverLayer<>(this, context.getModelSet()));
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        final T entity = state.entity;
        return BODY_TEXTURE_MAP.getOrDefault(entity.getVariant(), BODY_TEXTURE_MAP.get(Variant.BROWN));
    }
}

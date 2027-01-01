package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.HalfHorseLayer;
import com.skd.hellasbestiary.client.entity.layer.HalfHorseMarkingsLayer;
import com.skd.hellasbestiary.client.entity.layer.QuiverLayer;
import com.skd.hellasbestiary.client.entity.model.CyprianModel;
import com.skd.hellasbestiary.entity.monster.Cyprian;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.equine.Variant;

import java.util.EnumMap;

public class CyprianRenderer<T extends Cyprian> extends HBHumanoidMobRenderer<T, CyprianModel<T>> {

    public static final EnumMap<Variant, Identifier> BODY_TEXTURE_MAP = new EnumMap<>(Variant.class);

    static {
        BODY_TEXTURE_MAP.put(Variant.BLACK, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/cyprian/black.png"));
        BODY_TEXTURE_MAP.put(Variant.BROWN, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/cyprian/brown.png"));
        BODY_TEXTURE_MAP.put(Variant.CHESTNUT, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/cyprian/chestnut.png"));
        BODY_TEXTURE_MAP.put(Variant.CREAMY, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/cyprian/creamy.png"));
        BODY_TEXTURE_MAP.put(Variant.DARK_BROWN, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/cyprian/darkbrown.png"));
        BODY_TEXTURE_MAP.put(Variant.GRAY, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/cyprian/gray.png"));
        BODY_TEXTURE_MAP.put(Variant.WHITE, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/cyprian/white.png"));
    }

    public CyprianRenderer(final EntityRendererProvider.Context context) {
        super(context, new CyprianModel<>(context.bakeLayer(CyprianModel.CYPRIAN_MODEL_RESOURCE)), 0.75F);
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

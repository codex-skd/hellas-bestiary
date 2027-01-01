package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.DrakainaModel;
import com.skd.hellasbestiary.entity.monster.Drakaina;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;

import java.util.EnumMap;

public class DrakainaRenderer<T extends Drakaina> extends HBMobRenderer<T, DrakainaModel<T>> {

    protected static final EnumMap<Drakaina.Variant, Identifier> TEXTURE_MAP = new EnumMap<>(Drakaina.Variant.class);

    static {
        TEXTURE_MAP.put(Drakaina.Variant.GREEN, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/drakaina/green.png"));
        TEXTURE_MAP.put(Drakaina.Variant.BROWN, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/drakaina/brown.png"));
        TEXTURE_MAP.put(Drakaina.Variant.RED, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/drakaina/red.png"));
    }

    public DrakainaRenderer(EntityRendererProvider.Context context) {
        super(context, new DrakainaModel<>(context.bakeLayer(DrakainaModel.DRAKAINA_MODEL_RESOURCE)), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this));
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        final T entity = state.entity;
        return TEXTURE_MAP.get(entity.getVariant());
    }
}

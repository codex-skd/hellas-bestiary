package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.NymphModel;
import com.skd.hellasbestiary.entity.Naiad;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public class NaiadRenderer<T extends Naiad> extends MobRenderer<T, NymphModel<T>> {

    public static final Map<Naiad.Variant, ResourceLocation> TEXTURE_MAP = new HashMap<>();

    static {
        TEXTURE_MAP.put(Naiad.Variant.RIVER, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/naiad/river.png"));
        TEXTURE_MAP.put(Naiad.Variant.OCEAN, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/naiad/ocean.png"));
    }

    public NaiadRenderer(EntityRendererProvider.Context context) {
        super(context, new NymphModel<>(context.bakeLayer(NymphModel.NYMPH_LAYER_LOCATION), false), 0.4F);
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(final T entity) {
        return TEXTURE_MAP.getOrDefault(entity.getVariant(), TEXTURE_MAP.get(Naiad.Variant.RIVER));
    }
}

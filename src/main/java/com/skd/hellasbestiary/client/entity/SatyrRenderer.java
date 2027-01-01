package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.SatyrGroverLayer;
import com.skd.hellasbestiary.client.entity.layer.SatyrPanfluteLayer;
import com.skd.hellasbestiary.client.entity.layer.SatyrShamanLayer;
import com.skd.hellasbestiary.client.entity.model.SatyrModel;
import com.skd.hellasbestiary.entity.Satyr;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Variant;

import java.util.EnumMap;

public class SatyrRenderer<T extends Satyr> extends MobRenderer<T, SatyrModel<T>> {

    private static final ResourceLocation TEXTURE_GROVER = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/satyr/grover.png");

    public static final EnumMap<Variant, ResourceLocation> BODY_TEXTURE_MAP = new EnumMap<>(Variant.class);

    static {
        BODY_TEXTURE_MAP.put(Variant.BLACK, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/satyr/black.png"));
        BODY_TEXTURE_MAP.put(Variant.BROWN, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/satyr/brown.png"));
        BODY_TEXTURE_MAP.put(Variant.CHESTNUT, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/satyr/chestnut.png"));
        BODY_TEXTURE_MAP.put(Variant.CREAMY, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/satyr/creamy.png"));
        BODY_TEXTURE_MAP.put(Variant.DARK_BROWN, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/satyr/darkbrown.png"));
        BODY_TEXTURE_MAP.put(Variant.GRAY, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/satyr/gray.png"));
        BODY_TEXTURE_MAP.put(Variant.WHITE, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/satyr/white.png"));
    }

    public SatyrRenderer(EntityRendererProvider.Context context) {
        super(context, new SatyrModel<>(context.bakeLayer(SatyrModel.SATYR_MODEL_RESOURCE)), 0.5F);
        this.addLayer(new SatyrShamanLayer<>(this, context.getModelSet()));
        this.addLayer(new SatyrPanfluteLayer<>(this));
        this.addLayer(new SatyrGroverLayer<>(this, context.getModelSet()));
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(final T entity) {
        if (entity.hasCustomName() && "Grover".equals(entity.getCustomName().getString())) {
            return TEXTURE_GROVER;
        }
        return BODY_TEXTURE_MAP.getOrDefault(entity.getVariant(), BODY_TEXTURE_MAP.get(Variant.BROWN));
    }
}

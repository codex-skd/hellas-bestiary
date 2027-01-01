package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.BabySpiderModel;
import com.skd.hellasbestiary.entity.monster.BabySpider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class BabySpiderRenderer<T extends BabySpider> extends MobRenderer<T, LivingEntityRenderState, BabySpiderModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/baby_spider.png");

    public BabySpiderRenderer(final EntityRendererProvider.Context context) {
        super(context, new BabySpiderModel(context.bakeLayer(BabySpiderModel.BABY_SPIDER_MODEL_RESOURCE)), 0.5F);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(final LivingEntityRenderState state) {
        return TEXTURE;
    }
}

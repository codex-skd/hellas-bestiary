package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.SpellModel;
import com.skd.hellasbestiary.entity.misc.Curse;
import com.skd.hellasbestiary.entity.misc.CurseOfCirce;
import com.skd.hellasbestiary.entity.misc.HealingSpell;
import com.skd.hellasbestiary.entity.misc.PoisonSpit;
import com.skd.hellasbestiary.entity.misc.WaterSpell;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.Projectile;

public abstract class SpellRenderer<T extends Projectile> extends EntityRenderer<T> {

    protected final SpellModel<T> entityModel;
    protected final boolean usePackedLight;

    public SpellRenderer(final EntityRendererProvider.Context context) {
        this(context, true);
    }

    public SpellRenderer(final EntityRendererProvider.Context context, final boolean usePackedLight) {
        super(context);
        this.entityModel = new SpellModel<>(context.bakeLayer(SpellModel.SPELL_MODEL_RESOURCE));
        this.usePackedLight = usePackedLight;
    }

    @Override
    public void render(final T entity, final float renderOffsetX, final float partialTick, final PoseStack poseStack,
                       final MultiBufferSource multiBufferSource, final int packedLight) {
        this.entityModel.prepareMobModel(entity, 0.0F, 0.0F, partialTick);
        this.entityModel.setupAnim(entity, 0.0F, 0.0F, entity.tickCount + partialTick, 0.0F, 0.0F);
        final VertexConsumer vertexConsumer = multiBufferSource.getBuffer(entityModel.renderType(getTextureLocation(entity)));
        final int light = usePackedLight ? packedLight : LightTexture.FULL_BRIGHT;
        this.entityModel.renderToBuffer(poseStack, vertexConsumer, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
    }

    public static class CurseRenderer extends SpellRenderer<Curse> {

        private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/curse.png");

        public CurseRenderer(final EntityRendererProvider.Context context) {
            super(context, false);
        }

        @Override
        public ResourceLocation getTextureLocation(final Curse entity) {
            return TEXTURE;
        }
    }

    public static class CurseOfCirceRenderer extends SpellRenderer<CurseOfCirce> {

        private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/curse_of_circe.png");

        public CurseOfCirceRenderer(final EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public ResourceLocation getTextureLocation(final CurseOfCirce entity) {
            return TEXTURE;
        }
    }

    public static class HealingSpellRenderer extends SpellRenderer<HealingSpell> {

        private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/healing_spell.png");

        public HealingSpellRenderer(final EntityRendererProvider.Context context) {
            super(context, false);
        }

        @Override
        public ResourceLocation getTextureLocation(final HealingSpell entity) {
            return TEXTURE;
        }
    }

    public static class PoisonSpitRenderer extends SpellRenderer<PoisonSpit> {

        private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/poison_spit.png");

        public PoisonSpitRenderer(final EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public ResourceLocation getTextureLocation(final PoisonSpit entity) {
            return TEXTURE;
        }
    }

    public static class WaterSpellRenderer extends SpellRenderer<WaterSpell> {

        private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/water_spell.png");

        public WaterSpellRenderer(final EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public ResourceLocation getTextureLocation(final WaterSpell entity) {
            return TEXTURE;
        }
    }
}

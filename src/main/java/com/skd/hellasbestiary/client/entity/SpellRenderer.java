package com.skd.hellasbestiary.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.SpellModel;
import com.skd.hellasbestiary.entity.misc.Curse;
import com.skd.hellasbestiary.entity.misc.CurseOfCirce;
import com.skd.hellasbestiary.entity.misc.HealingSpell;
import com.skd.hellasbestiary.entity.misc.PoisonSpit;
import com.skd.hellasbestiary.entity.misc.WaterSpell;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.projectile.Projectile;

public abstract class SpellRenderer<T extends Projectile> extends EntityRenderer<T, EntityRenderState> {

    protected final SpellModel entityModel;
    protected final boolean usePackedLight;

    public SpellRenderer(final EntityRendererProvider.Context context) {
        this(context, true);
    }

    public SpellRenderer(final EntityRendererProvider.Context context, final boolean usePackedLight) {
        super(context);
        this.entityModel = new SpellModel(context.bakeLayer(SpellModel.SPELL_MODEL_RESOURCE));
        this.usePackedLight = usePackedLight;
    }

    protected abstract Identifier getTexture();

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void submit(final EntityRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
        final int light = this.usePackedLight ? state.lightCoords : LightCoordsUtil.FULL_BRIGHT;
        collector.submitModel(this.entityModel, state, poseStack, this.entityModel.renderType(this.getTexture()), light, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
    }

    public static class CurseRenderer extends SpellRenderer<Curse> {

        private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/curse.png");

        public CurseRenderer(final EntityRendererProvider.Context context) {
            super(context, false);
        }

        @Override
        protected Identifier getTexture() {
            return TEXTURE;
        }
    }

    public static class CurseOfCirceRenderer extends SpellRenderer<CurseOfCirce> {

        private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/curse_of_circe.png");

        public CurseOfCirceRenderer(final EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected Identifier getTexture() {
            return TEXTURE;
        }
    }

    public static class HealingSpellRenderer extends SpellRenderer<HealingSpell> {

        private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/healing_spell.png");

        public HealingSpellRenderer(final EntityRendererProvider.Context context) {
            super(context, false);
        }

        @Override
        protected Identifier getTexture() {
            return TEXTURE;
        }
    }

    public static class PoisonSpitRenderer extends SpellRenderer<PoisonSpit> {

        private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/poison_spit.png");

        public PoisonSpitRenderer(final EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected Identifier getTexture() {
            return TEXTURE;
        }
    }

    public static class WaterSpellRenderer extends SpellRenderer<WaterSpell> {

        private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/water_spell.png");

        public WaterSpellRenderer(final EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected Identifier getTexture() {
            return TEXTURE;
        }
    }
}

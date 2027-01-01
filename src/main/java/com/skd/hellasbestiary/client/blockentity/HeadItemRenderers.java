package com.skd.hellasbestiary.client.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.blockentity.model.CerberusHeadModel;
import com.skd.hellasbestiary.client.blockentity.model.GiganteHeadModel;
import com.skd.hellasbestiary.client.blockentity.model.OrthusHeadModel;
import com.skd.hellasbestiary.client.entity.CerberusRenderer;
import java.util.function.Consumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Unit;
import org.joml.Vector3fc;

public final class HeadItemRenderers implements NoDataSpecialModelRenderer {

    private static final Identifier CERBERUS_TEXTURE = CerberusRenderer.TEXTURE;
    private static final Identifier GIGANTE_TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/gigante.png");
    private static final Identifier ORTHUS_TEXTURE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/orthus/orthus.png");

    private final Kind kind;
    private final Model<Unit> model;
    private final Identifier texture;

    private HeadItemRenderers(final Kind kind, final Model<Unit> model, final Identifier texture) {
        this.kind = kind;
        this.model = model;
        this.texture = texture;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        poseStack.pushPose();
        switch (this.kind) {
            case CERBERUS -> poseStack.translate(-4.0F / 16.0F, 3.0F / 16.0F, 0.0F);
            case GIGANTE -> poseStack.translate(0.0F, 4.0F / 16.0F, 0.0F);
            case ORTHUS -> poseStack.translate(0.0F, 0.0F, -2.0F / 16.0F);
        }
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        submitNodeCollector.order(0).submitModelPart(
            this.model.root(), poseStack, this.model.renderType(this.texture), lightCoords, overlayCoords, null, -1, null, outlineColor
        );
        if (hasFoil) {
            submitNodeCollector.order(1).submitModelPart(
                this.model.root(), poseStack, RenderTypes.entityGlint(), lightCoords, overlayCoords, null, -1, null, outlineColor
            );
        }
        poseStack.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        PoseStack poseStack = new PoseStack();
        switch (this.kind) {
            case CERBERUS -> poseStack.translate(-4.0F / 16.0F, 3.0F / 16.0F, 0.0F);
            case GIGANTE -> poseStack.translate(0.0F, 4.0F / 16.0F, 0.0F);
            case ORTHUS -> poseStack.translate(0.0F, 0.0F, -2.0F / 16.0F);
        }
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        this.model.root().getExtentsForGui(poseStack, output);
    }

        public record Unbaked(Kind kind) implements NoDataSpecialModelRenderer.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(StringRepresentable.fromEnum(Kind::values).fieldOf("kind").forGetter(Unbaked::kind)).apply(instance, Unbaked::new)
        );

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public HeadItemRenderers bake(SpecialModelRenderer.BakingContext context) {
            EntityModelSet modelSet = context.entityModelSet();
            return switch (this.kind) {
                case CERBERUS -> new HeadItemRenderers(
                    Kind.CERBERUS,
                    new CerberusHeadModel(modelSet.bakeLayer(CerberusHeadModel.CERBERUS_HEAD_MODEL_RESOURCE)),
                    CERBERUS_TEXTURE
                );
                case GIGANTE -> new HeadItemRenderers(
                    Kind.GIGANTE,
                    new GiganteHeadModel(modelSet.bakeLayer(GiganteHeadModel.GIGANTE_HEAD_MODEL_RESOURCE)),
                    GIGANTE_TEXTURE
                );
                case ORTHUS -> new HeadItemRenderers(
                    Kind.ORTHUS,
                    new OrthusHeadModel(modelSet.bakeLayer(OrthusHeadModel.ORTHUS_HEAD_MODEL_RESOURCE)),
                    ORTHUS_TEXTURE
                );
            };
        }
    }

    public enum Kind implements StringRepresentable {
        CERBERUS("cerberus"),
        GIGANTE("gigante"),
        ORTHUS("orthus");

        private final String name;

        Kind(final String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

}

package com.skd.hellasbestiary.client.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.model.SpearModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import org.joml.Vector3fc;
import java.util.function.Consumer;

public final class SpearSpecialRenderer implements NoDataSpecialModelRenderer {

    private final SpearModel model;
    private final Identifier texture;

    private SpearSpecialRenderer(final SpearModel model, final Identifier texture) {
        this.model = model;
        this.texture = texture;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        submitNodeCollector.order(0).submitModelPart(
            model.root(), poseStack, model.renderType(texture), lightCoords, overlayCoords, null, -1, null, outlineColor
        );
        if (hasFoil) {
            submitNodeCollector.order(1).submitModelPart(
                model.root(), poseStack, RenderTypes.entityGlint(), lightCoords, overlayCoords, null, -1, null, outlineColor
            );
        }
        poseStack.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        PoseStack poseStack = new PoseStack();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        model.root().getExtentsForGui(poseStack, output);
    }

    public record Unbaked(Identifier texture) implements NoDataSpecialModelRenderer.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(Identifier.CODEC.fieldOf("texture").forGetter(Unbaked::texture)).apply(instance, Unbaked::new)
        );

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public SpearSpecialRenderer bake(SpecialModelRenderer.BakingContext context) {
            EntityModelSet modelSet = context.entityModelSet();
            return new SpearSpecialRenderer(
                new SpearModel(modelSet.bakeLayer(SpearModel.SPEAR_MODEL_RESOURCE)),
                texture
            );
        }
    }
}

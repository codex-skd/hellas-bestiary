package com.skd.hellasbestiary.client.screen.radial;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2fc;
import org.jspecify.annotations.Nullable;

/**
 * A custom {@link net.minecraft.client.renderer.state.gui.GuiElementRenderState} that draws a radial menu
 * sector (a pie arc) exactly as the old Tesselator-based code did: same angles, radii and colours.
 * <p>
 * Instances are created while extracting the render state, with the pose captured as
 * {@code new Matrix3x2f(graphics.pose())}, and submitted via
 * {@link net.minecraft.client.gui.GuiGraphicsExtractor#submitGuiElementRenderState(GuiElementRenderState)}.
 */
public record RadialSectorRenderState(
        RenderPipeline pipeline,
        TextureSetup textureSetup,
        Matrix3x2fc pose,
        float centerX,
        float centerY,
        float radiusIn,
        float radiusOut,
        float startAngle,
        float endAngle,
        int color,
        @Nullable ScreenRectangle scissorArea,
        @Nullable ScreenRectangle bounds
) implements GuiElementRenderState {
    public static final float PRECISION = 2.5f / 360.0f;

    public RadialSectorRenderState(
            RenderPipeline pipeline,
            TextureSetup textureSetup,
            Matrix3x2fc pose,
            float centerX,
            float centerY,
            float radiusIn,
            float radiusOut,
            float startAngle,
            float endAngle,
            int color,
            @Nullable ScreenRectangle scissorArea
    ) {
        this(pipeline, textureSetup, pose, centerX, centerY, radiusIn, radiusOut, startAngle, endAngle, color,
                scissorArea, getBounds(centerX, centerY, radiusOut, pose, scissorArea));
    }

    @Override
    public void buildVertices(VertexConsumer vertexConsumer) {
        float angle = endAngle - startAngle;
        int sections = Math.max(1, Mth.ceil(angle / PRECISION));
        float slice = angle / sections;

        for (int i = 0; i < sections; i++) {
            float angle1 = startAngle + i * slice;
            float angle2 = startAngle + (i + 1) * slice;

            float pos1OutX = centerX + radiusOut * (float) Math.cos(angle1);
            float pos1OutY = centerY + radiusOut * (float) Math.sin(angle1);
            float pos1InX = centerX + radiusIn * (float) Math.cos(angle1);
            float pos1InY = centerY + radiusIn * (float) Math.sin(angle1);
            float pos2InX = centerX + radiusIn * (float) Math.cos(angle2);
            float pos2InY = centerY + radiusIn * (float) Math.sin(angle2);
            float pos2OutX = centerX + radiusOut * (float) Math.cos(angle2);
            float pos2OutY = centerY + radiusOut * (float) Math.sin(angle2);

            // Emit the quad with the same winding as ColoredRectangleRenderState so it is not culled.
            vertexConsumer.addVertexWith2DPose(pose, pos1OutX, pos1OutY).setColor(color);
            vertexConsumer.addVertexWith2DPose(pose, pos1InX, pos1InY).setColor(color);
            vertexConsumer.addVertexWith2DPose(pose, pos2InX, pos2InY).setColor(color);
            vertexConsumer.addVertexWith2DPose(pose, pos2OutX, pos2OutY).setColor(color);
        }
    }

    private static ScreenRectangle getBounds(float centerX, float centerY, float radiusOut, Matrix3x2fc pose,
                                             @Nullable ScreenRectangle scissorArea) {
        ScreenRectangle bounds = new ScreenRectangle(
                Mth.floor(centerX - radiusOut), Mth.floor(centerY - radiusOut),
                Mth.ceil(2.0F * radiusOut), Mth.ceil(2.0F * radiusOut)
        ).transformMaxBounds(pose);
        return scissorArea != null ? scissorArea.intersection(bounds) : bounds;
    }
}

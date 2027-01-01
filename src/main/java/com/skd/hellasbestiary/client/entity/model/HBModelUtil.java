package com.skd.hellasbestiary.client.entity.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;

import java.util.ArrayList;
import java.util.List;

public final class HBModelUtil {

    public static final String HOLDER = "holder_";

    private HBModelUtil() {
    }

    public static PartDefinition addOrReplaceOrthusHead(final PartDefinition root, final String name, final float offsetX) {
        return root.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 6.0F, 4.0F, CubeDeformation.NONE)
                .texOffs(16, 14).addBox(-3.0F, -5.0F, -3.0F, 2.0F, 2.0F, 1.0F, CubeDeformation.NONE)
                .texOffs(16, 14).addBox(1.0F, -5.0F, -3.0F, 2.0F, 2.0F, 1.0F, CubeDeformation.NONE)
                .texOffs(0, 10).addBox(-1.5F, -0.0156F, -7.0F, 3.0F, 3.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(offsetX, 12.5F, -5.0F));
    }

    public static PartDefinition createSnakeLayers(final PartDefinition root, final float radius,
                                                   final float deltaAngle, final CubeDeformation cubeDeformation,
                                                   final int textureX, final int textureY) {
        for (double angle = 0.0D, count = 1.0D, tau = Math.PI * 2.0D; angle < tau; angle += deltaAngle) {
            final float ptX = (float) (Math.cos(angle) * radius);
            final float ptZ = (float) (Math.sin(angle) * radius);
            final float angY = (float) (angle - (deltaAngle * 2 * count));
            final PartDefinition holder = root.addOrReplaceChild(HOLDER + (int) count, CubeListBuilder.create(),
                    PartPose.offset(ptX, -0.5F, ptZ));
            createSnakeLayer(holder, cubeDeformation, 0.0F, 0.0F, 0.0F, 0.0F, angY, 0.0F, textureX, textureY);
            count++;
        }
        return root;
    }

    public static PartDefinition createSnakeLayer(final PartDefinition root, final CubeDeformation cubeDeformation,
                                                  final float offsetX, final float offsetY, final float offsetZ,
                                                  final float angleX, final float angleY, final float angleZ,
                                                  final int textureX, final int textureY) {
        PartDefinition lowerSnake = root.addOrReplaceChild("lower_snake", CubeListBuilder.create()
                        .texOffs(textureX, textureY)
                        .addBox(-0.5F, -3.0F, -1.0F, 1.0F, 3.0F, 1.0F, cubeDeformation),
                PartPose.offsetAndRotation(offsetX, offsetY, offsetZ, 0.5236F + angleX, angleY, angleZ));
        PartDefinition middleSnake = lowerSnake.addOrReplaceChild("middle_snake", CubeListBuilder.create()
                        .texOffs(textureX, textureY + 4)
                        .addBox(-0.5F, -3.0F, -1.0F, 1.0F, 3.0F, 1.0F, cubeDeformation),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.5236F, 0.0F, 0.0F));
        middleSnake.addOrReplaceChild("upper_snake", CubeListBuilder.create()
                        .texOffs(textureX, textureY + 8)
                        .addBox(-1.0F, -1.5F, -1.0F, 2.0F, 2.0F, 2.0F, cubeDeformation),
                PartPose.offsetAndRotation(0.0F, -3.0F, -0.5F, 0.5236F, 0.0F, 0.0F));
        return lowerSnake;
    }

    public static List<ModelPart> getSnakeModelParts(final ModelPart root, final int count) {
        final List<ModelPart> list = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            list.add(root.getChild(HOLDER + i).getChild("lower_snake"));
        }
        return list;
    }

    public static void setupSnakeAnim(final List<ModelPart> list, final float ticks, final float baseAngleX) {
        int i = 0;
        for (final ModelPart m : list) {
            m.xRot = baseAngleX + (float) Math.cos(ticks * 0.15 + i * 2.89F) * 0.08F;
            i++;
        }
    }

    /**
     * Hides every part of the model but the given one, which must be a direct child of the root.
     */
    public static void showOnly(final ModelPart root, final ModelPart part) {
        root.getAllParts().forEach(p -> p.skipDraw = true);
        part.visible = true;
        part.getAllParts().forEach(p -> p.skipDraw = false);
    }

    /**
     * Reduces the given parts, direct children of the root, to the proportions of a baby.
     */
    public static void applyBabyPose(final Iterable<ModelPart> parts, final float scale, final float offsetY, final float offsetZ) {
        for (final ModelPart part : parts) {
            part.x *= scale;
            part.y = (part.y + offsetY) * scale;
            part.z = (part.z + offsetZ) * scale;
            part.xScale *= scale;
            part.yScale *= scale;
            part.zScale *= scale;
        }
    }

    public static PartDefinition addOrReplaceBullHead(final PartDefinition root, final String name, final int hornTextureX, final int hornTextureY) {
        PartDefinition head = root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE)
                .texOffs(24, 0).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 3.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 0.0F, 2.0F));

        PartDefinition lowerRightHorn = head.addOrReplaceChild("lower_right_horn", CubeListBuilder.create().texOffs(hornTextureX, hornTextureY).addBox(-1.5F, -4.0F, -2.0F, 1.0F, 4.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.0F, -7.0F, -2.0F, 1.3963F, 1.0472F, 0.0F));
        PartDefinition middleRightHorn = lowerRightHorn.addOrReplaceChild("middle_right_horn", CubeListBuilder.create().texOffs(hornTextureX, hornTextureY + 6).addBox(-0.51F, -3.0F, 0.0F, 1.0F, 3.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.0F, -4.0F, -2.0F, -0.5236F, 0.0F, 0.0F));
        middleRightHorn.addOrReplaceChild("top_right_horn", CubeListBuilder.create().texOffs(hornTextureX, hornTextureY + 11).addBox(-0.5F, -3.0F, 0.0F, 1.0F, 3.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.5236F, 0.0F, 0.0F));

        PartDefinition lowerLeftHorn = head.addOrReplaceChild("lower_left_horn", CubeListBuilder.create().texOffs(hornTextureX, hornTextureY).addBox(0.5F, -4.0F, -2.0F, 1.0F, 4.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(3.0F, -7.0F, -2.0F, 1.3963F, -1.0472F, 0.0F));
        PartDefinition middleLeftHorn = lowerLeftHorn.addOrReplaceChild("middle_left_horn", CubeListBuilder.create().texOffs(hornTextureX, hornTextureY + 6).addBox(7.49F, -3.0F, 0.0F, 1.0F, 3.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.0F, -4.0F, -2.0F, -0.5236F, 0.0F, 0.0F));
        middleLeftHorn.addOrReplaceChild("top_left_horn", CubeListBuilder.create().texOffs(hornTextureX, hornTextureY + 11).addBox(7.5F, -3.0F, 0.0F, 1.0F, 3.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.5236F, 0.0F, 0.0F));

        return head;
    }

    public static PartDefinition addOrReplaceRamHorn(final PartDefinition root, final String name, final float x, final float y, final float z, final boolean isLeft) {
        int inv = isLeft ? 1 : -1;
        PartDefinition horn = root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offsetAndRotation(x, y, z, 1.3963F, inv * 1.0472F, 0.0F));
        PartDefinition lowerHorn = horn.addOrReplaceChild("lower_" + name, CubeListBuilder.create().texOffs(0, 0)
                .addBox(isLeft ? 0.5F : -1.5F, -4.0F, -2.0F, 1.0F, 4.0F, 2.0F, CubeDeformation.NONE), PartPose.ZERO);
        PartDefinition middleHorn = lowerHorn.addOrReplaceChild("middle_" + name, CubeListBuilder.create().texOffs(0, 6)
                .addBox(isLeft ? 7.49F : -0.51F, -3.0F, 0.0F, 1.0F, 3.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(isLeft ? -7.0F : -1.0F, -4.0F, -2.0F, -0.5236F, 0.0F, 0.0F));
        middleHorn.addOrReplaceChild("top_" + name, CubeListBuilder.create().texOffs(0, 11)
                .addBox(isLeft ? 7.5F : -0.5F, -3.0F, 0.0F, 1.0F, 3.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.5236F, 0.0F, 0.0F));
        return horn;
    }

    public static PartDefinition addOrReplaceScyllaLegs(final PartDefinition root, final int count) {
        final float arc = ((float) Math.PI * 2.0F) / Math.max(1.0F, count);
        for (int index = 0; index < count; index++) {
            final float angY = (arc * index);
            final PartDefinition holder = root.addOrReplaceChild(HOLDER + index, CubeListBuilder.create(),
                    PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, angY, 0.0F));
            addOrReplaceScyllaLeg(holder);
        }
        return root;
    }

    public static PartDefinition addOrReplaceScyllaLeg(final PartDefinition root) {
        PartDefinition lowerLeg = root.addOrReplaceChild("lower_leg", CubeListBuilder.create().texOffs(32, 22).addBox(-3.0F, -5.0F, -9.0F, 6.0F, 5.0F, 9.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 0.0F, -6.0F));
        PartDefinition middleLeg = lowerLeg.addOrReplaceChild("middle_leg", CubeListBuilder.create().texOffs(62, 22).addBox(-2.0F, -1.0F, -8.0F, 4.0F, 4.0F, 10.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -3.0F, -8.0F, -2.0071F, 0.0F, 0.0F));
        PartDefinition upperLeg = middleLeg.addOrReplaceChild("upper_leg", CubeListBuilder.create().texOffs(24, 38).addBox(-1.5F, -0.25F, -9.0F, 3.0F, 4.0F, 9.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.75F, -7.75F, 0.8727F, 0.0F, 0.0F));
        upperLeg.addOrReplaceChild("monster_head", CubeListBuilder.create()
                .texOffs(32, 54).addBox(-2.0F, -1.5F, -3.0F, 4.0F, 8.0F, 5.0F, CubeDeformation.NONE)
                .texOffs(0, 70).addBox(-2.0F, 0.5F, -6.0F, 4.0F, 2.0F, 3.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 1.25F, -9.0F, -0.3491F, 0.0F, 0.0F));
        return root;
    }

    public static List<Tuple4<ModelPart>> getScyllaLegs(final ModelPart root, final int count) {
        final List<Tuple4<ModelPart>> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(getScyllaLeg(root.getChild(HOLDER + i)));
        }
        return list;
    }

    public static Tuple4<ModelPart> getScyllaLeg(final ModelPart holder) {
        ModelPart lowerLeg = holder.getChild("lower_leg");
        ModelPart middleLeg = lowerLeg.getChild("middle_leg");
        ModelPart upperLeg = middleLeg.getChild("upper_leg");
        ModelPart head = upperLeg.getChild("monster_head");
        return new Tuple4<>(lowerLeg, middleLeg, upperLeg, head);
    }

    public static void setupScyllaLegAnim(final Tuple4<ModelPart> leg, final float idleSwingCos) {
        leg.left.xRot = -idleSwingCos * 0.18F;
        leg.leftMiddle.xRot = -2.0071F + idleSwingCos * 0.4F;
        leg.rightMiddle.xRot = 0.8727F + idleSwingCos * 0.22F;
        leg.right.xRot = -0.3491F - idleSwingCos * 0.6F;
    }

    public static class Tuple4<T> {
        public final T left;
        public final T leftMiddle;
        public final T rightMiddle;
        public final T right;

        public Tuple4(T left, T leftMiddle, T rightMiddle, T right) {
            this.left = left;
            this.leftMiddle = leftMiddle;
            this.rightMiddle = rightMiddle;
            this.right = right;
        }
    }
}

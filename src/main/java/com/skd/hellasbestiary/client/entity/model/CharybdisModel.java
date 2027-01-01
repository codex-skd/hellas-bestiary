package com.skd.hellasbestiary.client.entity.model;

import com.google.common.collect.ImmutableList;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.boss.Charybdis;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public class CharybdisModel extends AgeableListModel<Charybdis> {

    public static final ModelLayerLocation CHARYBDIS_MODEL_RESOURCE = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "charybdis"), "charybdis");

    protected final ModelPart body;
    protected final ModelPart upperBody;
    protected final ModelPart upperMiddleBody;
    protected final ModelPart lowerMiddleBody;
    protected final ModelPart lowerBody;
    protected final ModelPart head;
    protected final ModelPart arms;
    protected final List<Arm> armList = new ArrayList<>();
    protected final List<ModelPart> upperFringes = new ArrayList<>();
    protected final List<ModelPart> upperMiddleFringes = new ArrayList<>();
    protected final List<ModelPart> lowerMiddleFringes = new ArrayList<>();
    protected final List<ModelPart> lowerFringes = new ArrayList<>();

    public CharybdisModel(ModelPart root) {
        this.head = root.getChild("head");
        this.arms = root.getChild("arms");
        collectArms(this.arms, "east_arms");
        collectArms(this.arms, "south_arms");
        collectArms(this.arms, "west_arms");
        collectArms(this.arms, "north_arms");
        this.body = root.getChild("body");
        this.upperBody = this.body.getChild("upper_body");
        this.upperMiddleBody = this.body.getChild("upper_middle_body");
        this.lowerMiddleBody = this.body.getChild("lower_middle_body");
        this.lowerBody = this.body.getChild("lower_body");
        collectSingle(this.upperBody, upperFringes);
        collectTriple(this.upperMiddleBody, upperMiddleFringes);
        collectTriple(this.lowerMiddleBody, lowerMiddleFringes);
        collectSingle(this.lowerBody, lowerFringes);
    }

    private void collectArms(ModelPart arms, String name) {
        ModelPart g = arms.getChild(name);
        for (String side : new String[]{"left_arm", "middle_arm", "right_arm"}) {
            ModelPart lower = g.getChild(side).getChild("lower_arm");
            ModelPart middle = lower.getChild("middle_arm");
            ModelPart upper = middle.getChild("upper_arm");
            armList.add(new Arm(lower, middle, upper));
        }
    }

    private static void collectSingle(ModelPart root, List<ModelPart> out) {
        for (String d : new String[]{"east_fringe", "south_fringe", "west_fringe", "north_fringe"}) {
            out.add(root.getChild(d).getChild("fringe"));
        }
    }

    private static void collectTriple(ModelPart root, List<ModelPart> out) {
        for (String d : new String[]{"east_fringe", "south_fringe", "west_fringe", "north_fringe"}) {
            ModelPart p = root.getChild(d);
            out.add(p.getChild("left_fringe"));
            out.add(p.getChild("middle_fringe"));
            out.add(p.getChild("right_fringe"));
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        final float r0 = 0.0F;
        final float r90 = (float) Math.toRadians(90);
        final float r180 = (float) Math.toRadians(180);
        final float r270 = (float) Math.toRadians(270);

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition upperBody = body.addOrReplaceChild("upper_body", CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -2.0F, -12.0F, 24.0F, 6.0F, 24.0F, CubeDeformation.NONE), PartPose.offset(0.0F, -30.0F, 0.0F));
        addUpperFringe(upperBody, "east_fringe", r0);
        addUpperFringe(upperBody, "south_fringe", r90);
        addUpperFringe(upperBody, "west_fringe", r180);
        addUpperFringe(upperBody, "north_fringe", r270);

        PartDefinition upperMiddleBody = body.addOrReplaceChild("upper_middle_body", CubeListBuilder.create().texOffs(0, 57).addBox(-8.0F, 0.0F, -8.0F, 16.0F, 10.0F, 16.0F, CubeDeformation.NONE), PartPose.offset(0.0F, -26.0F, 0.0F));
        addUpperMiddleFringe(upperMiddleBody, "east_fringe", r0);
        addUpperMiddleFringe(upperMiddleBody, "south_fringe", r90);
        addUpperMiddleFringe(upperMiddleBody, "west_fringe", r180);
        addUpperMiddleFringe(upperMiddleBody, "north_fringe", r270);

        PartDefinition lowerMiddleBody = body.addOrReplaceChild("lower_middle_body", CubeListBuilder.create().texOffs(64, 57).addBox(-5.0F, -16.0F, -5.0F, 10.0F, 8.0F, 10.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 0.0F, 0.0F));
        addLowerMiddleFringe(lowerMiddleBody, "east_fringe", r0);
        addLowerMiddleFringe(lowerMiddleBody, "south_fringe", r90);
        addLowerMiddleFringe(lowerMiddleBody, "west_fringe", r180);
        addLowerMiddleFringe(lowerMiddleBody, "north_fringe", r270);

        PartDefinition lowerBody = body.addOrReplaceChild("lower_body", CubeListBuilder.create().texOffs(104, 57).addBox(-3.0F, -8.0F, -3.0F, 6.0F, 8.0F, 6.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 0.0F, 0.0F));
        addLowerFringe(lowerBody, "east_fringe", r0);
        addLowerFringe(lowerBody, "south_fringe", r90);
        addLowerFringe(lowerBody, "west_fringe", r180);
        addLowerFringe(lowerBody, "north_fringe", r270);

        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-10.0F, -32.01F, -10.0F, 20.0F, 6.0F, 20.0F, CubeDeformation.NONE)
                .texOffs(80, 40).addBox(-6.0F, -26.0F, -6.0F, 12.0F, 4.0F, 12.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        addTeeth(head, "east_teeth", r0);
        addTeeth(head, "south_teeth", r90);
        addTeeth(head, "west_teeth", r180);
        addTeeth(head, "north_teeth", r270);

        PartDefinition arms = partdefinition.addOrReplaceChild("arms", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        addArms(arms, "east_arms", r0);
        addArms(arms, "south_arms", r90);
        addArms(arms, "west_arms", r180);
        addArms(arms, "north_arms", r270);

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    private static void addUpperFringe(PartDefinition root, String name, float yRot) {
        PartDefinition holder = root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, yRot, 0.0F));
        holder.addOrReplaceChild("fringe", CubeListBuilder.create().texOffs(0, 84).addBox(-12.0F, 0.0F, -4.0F, 24.0F, 1.0F, 5.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, -12.0F, -0.0436F, 0.0F, 0.0F));
    }

    private static void addUpperMiddleFringe(PartDefinition root, String name, float yRot) {
        PartDefinition holder = root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, yRot, 0.0F));
        holder.addOrReplaceChild("left_fringe", CubeListBuilder.create().texOffs(0, 89).addBox(-1.0F, -6.0F, -3.0F, 1.0F, 10.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(-5.0F, 0.0F, -8.0F));
        holder.addOrReplaceChild("middle_fringe", CubeListBuilder.create().texOffs(0, 89).addBox(-1.0F, -6.0F, -4.0F, 1.0F, 10.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 0.0F, -8.0F));
        holder.addOrReplaceChild("right_fringe", CubeListBuilder.create().texOffs(0, 89).addBox(-1.0F, -6.0F, -3.0F, 1.0F, 10.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(5.0F, 0.0F, -8.0F));
    }

    private static void addLowerMiddleFringe(PartDefinition root, String name, float yRot) {
        PartDefinition holder = root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.0F, yRot, 0.0F));
        holder.addOrReplaceChild("left_fringe", CubeListBuilder.create().texOffs(9, 89).addBox(-1.0F, -4.0F, -3.0F, 1.0F, 8.0F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.0F, 0.0F, -5.0F, 0.0F, -0.0436F, 0.0F));
        holder.addOrReplaceChild("middle_fringe", CubeListBuilder.create().texOffs(9, 89).addBox(-1.0F, -4.0F, -4.0F, 1.0F, 8.0F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, -5.0F, 0.0F, -0.0436F, 0.0F));
        holder.addOrReplaceChild("right_fringe", CubeListBuilder.create().texOffs(9, 89).addBox(-1.0F, -4.0F, -3.0F, 1.0F, 8.0F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(3.0F, 0.0F, -5.0F, 0.0F, -0.0436F, 0.0F));
    }

    private static void addLowerFringe(PartDefinition root, String name, float yRot) {
        PartDefinition holder = root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, yRot, 0.0F));
        holder.addOrReplaceChild("fringe", CubeListBuilder.create().texOffs(9, 89).addBox(-1.0F, -4.0F, -3.0F, 1.0F, 8.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(0.0F, -4.0F, -3.0F));
    }

    private static void addTeeth(PartDefinition root, String name, float yRot) {
        PartDefinition teeth = root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -30.0F, 0.0F, 0.0F, yRot, 0.0F));
        teeth.addOrReplaceChild("tooth1", CubeListBuilder.create().texOffs(61, 31).addBox(0.0F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.0F, 0.0F, 8.5F, -0.5672F, -0.1309F, -2.0944F));
        teeth.addOrReplaceChild("tooth2", CubeListBuilder.create().texOffs(61, 31).addBox(0.0F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.0F, 0.0F, 6.0F, -0.4363F, -0.0873F, -2.0944F));
        teeth.addOrReplaceChild("tooth3", CubeListBuilder.create().texOffs(61, 31).addBox(0.0F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.0F, 0.0F, 3.5F, -0.2618F, 0.2182F, -2.0944F));
        teeth.addOrReplaceChild("tooth4", CubeListBuilder.create().texOffs(61, 31).addBox(0.0F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.0F, 0.0F, 0.5F, -0.0436F, -0.1309F, -2.0944F));
        teeth.addOrReplaceChild("tooth5", CubeListBuilder.create().texOffs(61, 31).addBox(0.0F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.0F, 0.0F, -2.5F, 0.2618F, 0.1745F, -2.0944F));
        teeth.addOrReplaceChild("tooth6", CubeListBuilder.create().texOffs(61, 31).addBox(0.0F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.0F, 0.0F, -5.0F, 0.4363F, 0.1309F, -2.0944F));
        teeth.addOrReplaceChild("tooth7", CubeListBuilder.create().texOffs(61, 31).addBox(0.0F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.0F, 0.0F, -7.5F, 0.5672F, -0.0873F, -2.0944F));
        teeth.addOrReplaceChild("tooth8", CubeListBuilder.create().texOffs(61, 31).addBox(0.0F, -0.5F, 0.0F, 1.0F, 5.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-9.0F, -0.5F, -10.0F, 0.7854F, 0.0873F, -2.0944F));
    }

    private static void addArms(PartDefinition root, String name, float yRot) {
        PartDefinition arms = root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, yRot, 0.0F));
        addArm(arms, "left_arm", -12.0F, -8.0F, 0.3491F);
        addArm(arms, "middle_arm", -12.0F, 0.0F, 0.0F);
        addArm(arms, "right_arm", -12.0F, 8.0F, -0.3491F);
    }

    private static void addArm(PartDefinition arms, String name, float x, float z, float xRot) {
        PartDefinition holder = arms.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offsetAndRotation(x, -1.0F, z, xRot, 0.0F, -1.2217F));
        PartDefinition lower = holder.addOrReplaceChild("lower_arm", CubeListBuilder.create().texOffs(73, 0).addBox(-1.0F, -5.0F, -1.5F, 3.0F, 6.0F, 3.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition middle = lower.addOrReplaceChild("middle_arm", CubeListBuilder.create().texOffs(86, 0).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 6.0F, 2.0F, CubeDeformation.NONE), PartPose.offset(0.5F, -5.0F, 0.0F));
        middle.addOrReplaceChild("upper_arm", CubeListBuilder.create().texOffs(95, 0).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 6.0F, 1.0F, CubeDeformation.NONE)
                .texOffs(73, 10).addBox(-1.0F, -8.0F, -2.5F, 1.0F, 8.0F, 5.0F, CubeDeformation.NONE), PartPose.offset(0.0F, -5.0F, 0.0F));
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return ImmutableList.of(this.head);
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(this.body, this.arms);
    }

    @Override
    public void setupAnim(Charybdis entity, float limbSwing, float limbSwingAmount, float ageInTicks, float rotationYaw, float rotationPitch) {
        setupArmAnim(entity, ageInTicks);
        final float idleCos = Mth.cos(ageInTicks * 0.064F);
        float cosRot = idleCos * 0.44F;
        for (ModelPart part : upperFringes) part.xRot = cosRot;
        cosRot = idleCos * 0.62F;
        for (ModelPart part : upperMiddleFringes) part.yRot = cosRot;
        cosRot = idleCos * 0.58F;
        for (ModelPart part : lowerMiddleFringes) part.yRot = cosRot;
        cosRot = idleCos * 0.54F;
        for (ModelPart part : lowerFringes) part.yRot = cosRot;
    }

    public void setupArmAnim(Charybdis entity, float ageInTicks) {
        final float partialTick = ageInTicks - entity.tickCount;
        final float swirlingTime = entity.isSwirling() ? entity.getSwirlPercent(partialTick) : 0;
        final float throwingTime = entity.isThrowing() ? entity.getThrowPercent(partialTick) : 0;
        final float throwingTimeLeft = 1.0F - throwingTime;
        final float throwingZ = 0.9F - 2F * Math.abs(throwingTime - 0.5F);
        final float armAmplitude = 0.25F + swirlingTime * 0.6F;
        for (int i = 0, n = armList.size(); i < n; i++) {
            Arm arm = armList.get(i);
            float idleSwing = Mth.cos(ageInTicks * 0.08F + i * 1.62F) * armAmplitude;
            arm.lower.xRot = (idleSwing * 0.14F) * throwingTimeLeft;
            arm.lower.zRot = idleSwing * 0.09F * throwingTimeLeft + 1.15F * throwingZ;
            arm.middle.zRot = idleSwing * 0.14F * throwingTimeLeft + 0.26F * throwingZ;
            arm.upper.zRot = idleSwing * 0.14F * throwingTimeLeft + 0.36F * throwingZ;
        }
    }

    static class Arm {
        final ModelPart lower;
        final ModelPart middle;
        final ModelPart upper;

        Arm(ModelPart lower, ModelPart middle, ModelPart upper) {
            this.lower = lower;
            this.middle = middle;
            this.upper = upper;
        }
    }
}

package com.skd.hellasbestiary.client.entity.model;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;

public class SpellModel extends EntityModel<EntityRenderState> {

    public static final ModelLayerLocation SPELL_MODEL_RESOURCE = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "spell"), "spell");

    private final ModelPart outerCube;
    private final ModelPart innerCube;

    public SpellModel(final ModelPart root) {
        super(root);
        this.outerCube = root.getChild("outer_cube");
        this.innerCube = root.getChild("inner_cube");
    }

    public static LayerDefinition createLayer() {
        final MeshDefinition meshdefinition = new MeshDefinition();
        final PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("outer_cube", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 2.0F, 0.0F));
        partdefinition.addOrReplaceChild("inner_cube", CubeListBuilder.create().texOffs(0, 12)
                .addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 2.0F, 0.0F));
        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    @Override
    public void setupAnim(final EntityRenderState state) {
        super.setupAnim(state);
        final float ageInTicks = state.ageInTicks;
        outerCube.xRot = (ageInTicks + 5) * 0.122F;
        innerCube.xRot = -outerCube.xRot;
        outerCube.zRot = ageInTicks * 0.14F;
        innerCube.zRot = -outerCube.zRot;
    }
}

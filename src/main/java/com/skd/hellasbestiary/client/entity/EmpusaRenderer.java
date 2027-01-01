package com.skd.hellasbestiary.client.entity;

import com.skd.hellasbestiary.client.entity.state.HBRenderState;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.entity.layer.EmpusaHairLayer;
import com.skd.hellasbestiary.client.entity.model.EmpusaModel;
import com.skd.hellasbestiary.entity.monster.Empusa;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class EmpusaRenderer<T extends Empusa> extends HBHumanoidMobRenderer<T, EmpusaModel<T>> {
    private static final Identifier TEXTURE_IDLE = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/empusa/empusa.png");
    private static final Identifier TEXTURE_ATTACKING = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/empusa/empusa_attacking.png");

    public EmpusaRenderer(final EntityRendererProvider.Context context) {
        super(context, new EmpusaModel<>(context.bakeLayer(EmpusaModel.EMPUSA_MODEL_RESOURCE)), 0.5F);
        this.addLayer(new EmpusaHairLayer<>(this));
    }

    @Override
    public Identifier getTextureLocation(final HBRenderState<T> state) {
        final T entity = state.entity;
        return entity.isDraining() ? TEXTURE_ATTACKING : TEXTURE_IDLE;
    }
}

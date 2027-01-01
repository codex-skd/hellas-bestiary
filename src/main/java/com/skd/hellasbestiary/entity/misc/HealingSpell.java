package com.skd.hellasbestiary.entity.misc;

import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;

public class HealingSpell extends MobEffectProjectile {

    public HealingSpell(final EntityType<? extends HealingSpell> entityType, final Level world) {
        super(entityType, world);
    }

    protected HealingSpell(final Level worldIn, final LivingEntity thrower) {
        this(HBRegistry.EntityReg.HEALING_SPELL.get(), worldIn);
        this.setOwner(thrower);
        this.setPos(thrower.getX(), thrower.getEyeY() - 0.1D, thrower.getZ());
        this.shootFromRotation(thrower, thrower.getXRot(), thrower.getYRot(), 0.0F, 0.78F, 0.4F);
        this.markHurt();
    }

    public static HealingSpell create(final Level worldIn, final LivingEntity thrower) {
        return new HealingSpell(worldIn, thrower);
    }

    @Override
    protected List<MobEffectInstance> getMobEffects(final LivingEntity entity) {
        return List.of(new MobEffectInstance(MobEffects.INSTANT_HEALTH, 1, 1));
    }

    @Override
    protected ParticleOptions getImpactParticle(final LivingEntity entity) {
        return entity.isInvertedHealAndHarm() ? ParticleTypes.DAMAGE_INDICATOR : ParticleTypes.HEART;
    }

    @Override
    protected ParticleOptions getTrailParticle() {
        return ParticleTypes.HAPPY_VILLAGER;
    }

    @Override
    protected float getImpactDamage(final LivingEntity entity) {
        return 0.0F;
    }
}

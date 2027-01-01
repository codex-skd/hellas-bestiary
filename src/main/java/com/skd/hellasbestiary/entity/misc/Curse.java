package com.skd.hellasbestiary.entity.misc;

import com.google.common.collect.ImmutableList;
import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;

public class Curse extends MobEffectProjectile {

    private static final List<Holder<MobEffect>> CURSES = ImmutableList.of(
            MobEffects.BLINDNESS, MobEffects.SLOWNESS, MobEffects.POISON, MobEffects.INSTANT_DAMAGE, MobEffects.WEAKNESS,
            MobEffects.WITHER, MobEffects.LEVITATION, MobEffects.GLOWING, MobEffects.MINING_FATIGUE, MobEffects.HUNGER,
            MobEffects.NAUSEA, MobEffects.UNLUCK
    );

    public Curse(final EntityType<? extends Curse> entityType, final Level world) {
        super(entityType, world);
    }

    protected Curse(final Level worldIn, final LivingEntity thrower) {
        this(HBRegistry.EntityReg.CURSE.get(), worldIn);
        this.lifespan = 90;
        this.setOwner(thrower);
        this.setPos(thrower.getX(), thrower.getEyeY() - 0.1D, thrower.getZ());
        this.shootFromRotation(thrower, thrower.getXRot(), thrower.getYRot(), 0.0F, 0.78F, 0.4F);
        this.markHurt();
    }

    public static Curse create(final Level worldIn, final LivingEntity thrower) {
        return new Curse(worldIn, thrower);
    }

    @Override
    protected List<MobEffectInstance> getMobEffects(final LivingEntity entity) {
        final Holder<MobEffect> mobEffect = CURSES.get(entity.getRandom().nextInt(CURSES.size()));
        return ImmutableList.of(new MobEffectInstance(mobEffect, 200, entity.getRandom().nextInt(2)));
    }

    @Override
    protected ParticleOptions getImpactParticle(final LivingEntity entity) {
        return ParticleTypes.DAMAGE_INDICATOR;
    }

    @Override
    protected ParticleOptions getTrailParticle() {
        return ParticleTypes.SMOKE;
    }

    @Override
    protected float getImpactDamage(final LivingEntity entity) {
        return 0.5F;
    }
}

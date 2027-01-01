package com.skd.hellasbestiary.entity.misc;

import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class WaterSpell extends MobEffectProjectile {

    public WaterSpell(final EntityType<? extends WaterSpell> entityType, final Level world) {
        super(entityType, world);
    }

    protected WaterSpell(final Level worldIn, final LivingEntity thrower) {
        this(HBRegistry.EntityReg.WATER_SPELL.get(), worldIn);
        this.lifespan = 400;
        this.setOwner(thrower);
        this.setPos(thrower.getX(), thrower.getEyeY() - 0.1D, thrower.getZ());
        this.shootFromRotation(thrower, thrower.getXRot(), thrower.getYRot(), 0.0F, 0.78F, 0.4F);
        this.markHurt();
    }

    public static WaterSpell create(final Level worldIn, final LivingEntity thrower) {
        return new WaterSpell(worldIn, thrower);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.08D;
    }

    @Override
    protected List<MobEffectInstance> getMobEffects(final LivingEntity entity) {
        final List<MobEffectInstance> list = new ArrayList<>();
        list.add(new MobEffectInstance(HBRegistry.MobEffectReg.SLOW_SWIM.getHolder().orElseThrow(), 180, 2));
        if (random.nextInt(15) < 1 + level().getDifficulty().getId() * 4) {
            list.add(new MobEffectInstance(MobEffects.POISON, 50, 0));
        }
        return list;
    }

    @Override
    protected ParticleOptions getImpactParticle(final LivingEntity entity) {
        return ParticleTypes.DAMAGE_INDICATOR;
    }

    @Override
    protected ParticleOptions getTrailParticle() {
        return ParticleTypes.SPLASH;
    }

    @Override
    protected float getImpactDamage(final LivingEntity entity) {
        return 4.0F;
    }
}

package com.skd.hellasbestiary.entity.misc;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.List;

public abstract class MobEffectProjectile extends Projectile {

    protected int lifespan = 300;

    public MobEffectProjectile(final EntityType<? extends MobEffectProjectile> entityType, final Level world) {
        super(entityType, world);
    }

    @Override
    protected void onHitEntity(final EntityHitResult raytrace) {
        super.onHitEntity(raytrace);
        final Entity thrower = getOwner();
        if (raytrace.getEntity() != thrower && raytrace.getEntity() instanceof final LivingEntity livingEntity) {
            for (final MobEffectInstance effect : getMobEffects(livingEntity)) {
                livingEntity.addEffect(effect);
            }
            final float damage = getImpactDamage(livingEntity);
            if (damage > 0.0F && thrower instanceof final LivingEntity livingThrower) {
                livingEntity.hurt(damageSources().thrown(this, livingThrower), damage);
            }
            addParticles(getImpactParticle(livingEntity), 6 + random.nextInt(6));
        }
    }

    @Override
    protected void onHit(final HitResult raytrace) {
        super.onHit(raytrace);
        if (this.isAlive()) {
            discard();
        }
    }

    @Override
    public void tick() {
        final Entity thrower = getOwner();
        if (thrower instanceof Player && !thrower.isAlive()) {
            discard();
            return;
        }
        if (this.tickCount > lifespan) {
            discard();
            return;
        }
        if (!this.level().isClientSide()) {
            final HitResult raytraceresult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (raytraceresult.getType() != HitResult.Type.MISS
                    && !ForgeEventFactory.onProjectileImpact(this, raytraceresult)) {
                this.onHit(raytraceresult);
            }
        }
        if (this.tickCount > 2) {
            addParticles(getTrailParticle(), 2);
        }
        final Vec3 motion = this.getDeltaMovement();
        this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);
        this.updateRotation();
        super.tick();
    }

    @Override
    protected void defineSynchedData(final net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }

    protected abstract List<MobEffectInstance> getMobEffects(final LivingEntity entity);

    protected abstract ParticleOptions getImpactParticle(final LivingEntity entity);

    protected abstract ParticleOptions getTrailParticle();

    protected abstract float getImpactDamage(final LivingEntity entity);

    protected void addParticles(final ParticleOptions type, final int count) {
        if (this.level().isClientSide()) {
            final double x = getX();
            final double y = getY() + 0.1D;
            final double z = getZ();
            final double motion = 0.08D;
            final double width = getBbWidth() / 2.0D;
            final double height = getBbHeight() / 2.0D;
            for (int i = 0; i < count; i++) {
                level().addParticle(type,
                        x + (level().random.nextDouble() - 0.5D) * width,
                        y + height,
                        z + (level().random.nextDouble() - 0.5D) * width,
                        (level().random.nextDouble() - 0.5D) * motion,
                        (level().random.nextDouble() - 0.5D) * motion,
                        (level().random.nextDouble() - 0.5D) * motion);
            }
        }
    }
}

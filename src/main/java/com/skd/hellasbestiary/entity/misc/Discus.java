package com.skd.hellasbestiary.entity.misc;

import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class Discus extends ThrowableItemProjectile {

    public Discus(final EntityType<? extends Discus> entityType, final Level level) {
        super(entityType, level);
    }

    private Discus(final Level level, final LivingEntity thrower) {
        super(HBRegistry.EntityReg.DISCUS.get(), thrower, level, new ItemStack(HBRegistry.ItemReg.DISCUS.get()));
    }

    private Discus(final Level level, final double x, final double y, final double z) {
        super(HBRegistry.EntityReg.DISCUS.get(), x, y, z, level, new ItemStack(HBRegistry.ItemReg.DISCUS.get()));
    }

    public static Discus create(final Level level, final double x, final double y, final double z) {
        return new Discus(level, x, y, z);
    }

    public static Discus create(final Level level, final LivingEntity thrower) {
        return new Discus(level, thrower);
    }

    @Override
    protected Item getDefaultItem() {
        return HBRegistry.ItemReg.DISCUS.get();
    }

    @Override
    protected void onHitEntity(final EntityHitResult raytrace) {
        super.onHitEntity(raytrace);
        final float damage = (float) (this.getDeltaMovement().horizontalDistanceSqr() * 3.2D);
        raytrace.getEntity().hurt(damageSources().thrown(this, getOwner()), damage);
    }

    @Override
    protected void onHit(final HitResult raytrace) {
        super.onHit(raytrace);
        if (random.nextFloat() < 0.028F && !(getOwner() instanceof final Player player && player.isCreative())) {
            final Vec3 vec = raytrace.getLocation();
            final ItemEntity item = new ItemEntity(this.level(), vec.x, vec.y + 0.25D, vec.z, new ItemStack(getDefaultItem()));
            this.level().addFreshEntity(item);
        } else {
            this.playSound(SoundEvents.ITEM_BREAK.value(), 1.0F, 1.0F + random.nextFloat() * 0.2F);
        }
        this.discard();
    }

    @Override
    public void tick() {
        final Entity entity = getOwner();
        if (entity instanceof Player && !entity.isAlive()) {
            discard();
        } else {
            super.tick();
        }
    }

    @Override
    protected double getDefaultGravity() {
        return 0.08D;
    }

    @Override
    public Entity teleport(final TeleportTransition transition) {
        final Entity entity = this.getOwner();
        if (entity != null && entity.level().dimension() != transition.newLevel().dimension()) {
            setOwner((Entity) null);
        }
        return super.teleport(transition);
    }
}

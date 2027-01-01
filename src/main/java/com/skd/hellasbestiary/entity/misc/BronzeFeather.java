package com.skd.hellasbestiary.entity.misc;

import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class BronzeFeather extends ThrowableItemProjectile {

    public BronzeFeather(final EntityType<? extends BronzeFeather> entityType, final Level level) {
        super(entityType, level);
    }

    private BronzeFeather(final Level level, final LivingEntity thrower) {
        super(HBRegistry.EntityReg.BRONZE_FEATHER.get(), thrower, level, new ItemStack(HBRegistry.ItemReg.BRONZE_FEATHER.get()));
    }

    private BronzeFeather(final Level level, final double x, final double y, final double z) {
        super(HBRegistry.EntityReg.BRONZE_FEATHER.get(), x, y, z, level, new ItemStack(HBRegistry.ItemReg.BRONZE_FEATHER.get()));
    }

    public static BronzeFeather create(final Level level, final double x, final double y, final double z) {
        return new BronzeFeather(level, x, y, z);
    }

    public static BronzeFeather create(final Level level, final LivingEntity thrower) {
        return new BronzeFeather(level, thrower);
    }

    @Override
    protected Item getDefaultItem() {
        return HBRegistry.ItemReg.BRONZE_FEATHER.get();
    }

    @Override
    protected void onHitEntity(final EntityHitResult raytrace) {
        super.onHitEntity(raytrace);
        raytrace.getEntity().hurt(damageSources().indirectMagic(this, getOwner()), 1.0F);
        discard();
    }

    @Override
    protected void onHit(final HitResult raytrace) {
        super.onHit(raytrace);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.02D;
    }

    @Override
    public Entity teleport(final TeleportTransition transition) {
        final Entity entity = getOwner();
        if (entity != null && entity.level().dimension() != transition.newLevel().dimension()) {
            setOwner((Entity) null);
        }
        return super.teleport(transition);
    }
}

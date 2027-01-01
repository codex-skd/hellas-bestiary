package com.skd.hellasbestiary.entity.misc;

import net.minecraft.server.level.ServerLevel;
import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.Sparti;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class DragonTooth extends ThrowableItemProjectile {

    public DragonTooth(final EntityType<? extends DragonTooth> entityType, final Level level) {
        super(entityType, level);
    }

    private DragonTooth(final Level level, final LivingEntity thrower) {
        super(HBRegistry.EntityReg.DRAGON_TOOTH.get(), thrower, level, new ItemStack(HBRegistry.ItemReg.DRAGON_TOOTH.get()));
    }

    private DragonTooth(final Level level, final double x, final double y, final double z) {
        super(HBRegistry.EntityReg.DRAGON_TOOTH.get(), x, y, z, level, new ItemStack(HBRegistry.ItemReg.DRAGON_TOOTH.get()));
    }

    public static DragonTooth create(final Level level, final double x, final double y, final double z) {
        return new DragonTooth(level, x, y, z);
    }

    public static DragonTooth create(final Level level, final LivingEntity thrower) {
        return new DragonTooth(level, thrower);
    }

    @Override
    protected Item getDefaultItem() {
        return HBRegistry.ItemReg.DRAGON_TOOTH.get();
    }

    @Override
    protected void onHitEntity(final EntityHitResult raytrace) {
        super.onHitEntity(raytrace);
        final float damage = HBConfig.CONFIG.DRAGON_TOOTH_SPARTI_COUNT.get() > 0 ? 0.0F : 1.5F;
        raytrace.getEntity().hurt(damageSources().thrown(this, getOwner()), damage);
    }

    @Override
    protected void onHit(final HitResult raytrace) {
        super.onHit(raytrace);
        if (!this.level().isClientSide() && this.isAlive()) {
            final Entity thrower = getOwner();
            for (int i = 0, n = HBConfig.CONFIG.DRAGON_TOOTH_SPARTI_COUNT.get(), life = 20 * HBConfig.CONFIG.DRAGON_TOOTH_SPARTI_LIFESPAN.get(); i < n; i++) {
                final Sparti sparti = HBRegistry.EntityReg.SPARTI.get().create(this.level(), EntitySpawnReason.TRIGGERED);
                if (sparti != null) {
                    sparti.snapTo(raytrace.getLocation().x, raytrace.getLocation().y, raytrace.getLocation().z, 0.0F, 0.0F);
                    this.level().addFreshEntity(sparti);
                    if (thrower instanceof Player player) {
                        sparti.yBodyRot = Mth.wrapDegrees(player.getYRot() + 180.0F);
                        sparti.tame(player);
                    }
                    sparti.setSpawning();
                    sparti.setLimitedLife(life);
                    sparti.finalizeSpawn((ServerLevelAccessor) this.level(), ((ServerLevel) this.level()).getCurrentDifficultyAt(BlockPos.containing(raytrace.getLocation())), EntitySpawnReason.MOB_SUMMONED, null);
                }
            }
            discard();
        }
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
    public Entity teleport(final TeleportTransition transition) {
        final Entity entity = this.getOwner();
        if (entity != null && entity.level().dimension() != transition.newLevel().dimension()) {
            setOwner((Entity) null);
        }
        return super.teleport(transition);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.11D;
    }
}

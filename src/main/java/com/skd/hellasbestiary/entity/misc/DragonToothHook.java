package com.skd.hellasbestiary.entity.misc;

import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class DragonToothHook extends Projectile {

    private int luckBonus;
    private int lureSpeed;
    @Nullable
    private Entity hookedEntity;
    private boolean retrieving;

    public DragonToothHook(final EntityType<? extends DragonToothHook> entityType, final Level level) {
        super(entityType, level);
    }

    public DragonToothHook(final Player player, final Level level, final int luckBonus, final int lureSpeed) {
        this(HBRegistry.EntityReg.DRAGON_TOOTH_HOOK.get(), level);
        this.luckBonus = luckBonus;
        this.lureSpeed = lureSpeed;
        this.setOwner(player);
        final float f = player.getXRot();
        final float f1 = player.getYRot();
        final float f2 = Mth.cos(-f1 * ((float) Math.PI / 180F) - (float) Math.PI);
        final float f3 = Mth.sin(-f1 * ((float) Math.PI / 180F) - (float) Math.PI);
        final float f4 = -Mth.cos(-f * ((float) Math.PI / 180F));
        final float f5 = Mth.sin(-f * ((float) Math.PI / 180F));
        final double d0 = player.getX() - (double) f3 * 0.3D;
        final double d1 = player.getEyeY();
        final double d2 = player.getZ() - (double) f2 * 0.3D;
        this.moveTo(d0, d1, d2, f1, f);
        Vec3 vec3 = new Vec3((double) (-f3), (double) Mth.clamp(-(f5 / f4), -5.0F, 5.0F), (double) (-f2));
        final double d3 = vec3.length();
        vec3 = vec3.multiply(0.6D / d3 + 0.5D + this.random.nextGaussian() * 0.0045D,
                0.6D / d3 + 0.5D + this.random.nextGaussian() * 0.0045D,
                0.6D / d3 + 0.5D + this.random.nextGaussian() * 0.0045D);
        this.setDeltaMovement(vec3);
        this.setYRot((float) (Mth.atan2(vec3.x, vec3.z) * (double) (180F / (float) Math.PI)));
        this.setXRot((float) (Mth.atan2(vec3.y, vec3.horizontalDistance()) * (double) (180F / (float) Math.PI)));
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }

    @Nullable
    public Player getPlayerOwner() {
        final Entity entity = this.getOwner();
        return entity instanceof Player player ? player : null;
    }

    @Override
    protected void defineSynchedData(final net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        final Player player = getPlayerOwner();
        if (player == null || !player.isAlive() || !isHoldingRod(player)) {
            this.discard();
            return;
        }

        super.tick();

        if (this.hookedEntity != null) {
            if (this.hookedEntity.isRemoved() || !this.hookedEntity.isAlive()) {
                this.hookedEntity = null;
            } else {
                this.setPos(this.hookedEntity.getX(), this.hookedEntity.getY(0.8D), this.hookedEntity.getZ());
            }
        } else if (!this.isNoGravity()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.03D, 0.0D));
        }

        if (this.level().isClientSide()) {
            return;
        }

        final HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS && !net.minecraftforge.event.ForgeEventFactory.onProjectileImpact(this, hit)) {
            this.onHit(hit);
        }
    }

    private boolean isHoldingRod(final Player player) {
        return player.getMainHandItem().is(HBRegistry.ItemReg.DRAGON_TOOTH_ROD.get())
                || player.getOffhandItem().is(HBRegistry.ItemReg.DRAGON_TOOTH_ROD.get());
    }

    @Override
    protected void onHitEntity(final EntityHitResult result) {
        super.onHitEntity(result);
        final Entity entity = result.getEntity();
        if (entity instanceof LivingEntity && !this.level().isClientSide()) {
            this.hookedEntity = entity;
            this.setDeltaMovement(Vec3.ZERO);
            this.setNoGravity(true);
        }
    }

    @Override
    protected void onHitBlock(final BlockHitResult result) {
        super.onHitBlock(result);
        this.setDeltaMovement(Vec3.ZERO);
    }

    public int retrieve(final ItemStack stack) {
        final Player player = getPlayerOwner();
        if (player == null || this.level().isClientSide()) {
            this.discard();
            return 0;
        }
        int damage = 0;
        if (this.hookedEntity instanceof final LivingEntity hooked) {
            final Vec3 pull = player.position().subtract(this.position());
            hooked.setDeltaMovement(hooked.getDeltaMovement().add(pull.normalize().scale(0.25D + 0.05D * this.lureSpeed)));
            hooked.hurt(this.damageSources().thrown(this, player), 1.0F + this.luckBonus);
            damage = Math.max(1, this.luckBonus);
        }
        this.discard();
        return damage;
    }

    @Override
    public Entity changeDimension(final DimensionTransition transition) {
        final Entity entity = getOwner();
        if (entity != null && entity.level().dimension() != transition.newLevel().dimension()) {
            setOwner(null);
        }
        return super.changeDimension(transition);
    }
}

package com.skd.hellasbestiary.entity.misc;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class ThrowingAxe extends ThrowableItemProjectile {

    protected static final EntityDataAccessor<Boolean> PICKUP = SynchedEntityData.defineId(ThrowingAxe.class, EntityDataSerializers.BOOLEAN);

    private static final String KEY_DAMAGE = "BaseDamage";

    protected double baseDamage = 2.0D;

    public ThrowingAxe(final EntityType<? extends ThrowingAxe> type, final Level world) {
        super(type, world);
    }

    public ThrowingAxe(final Level world, final LivingEntity thrower, final ItemStack item, final boolean pickup) {
        super(HBRegistry.EntityReg.THROWING_AXE.get(), thrower, world, new ItemStack(HBRegistry.ItemReg.THROWING_AXE.get()));
        setItem(item);
        setPickup(pickup);
    }

    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PICKUP, true);
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void setItem(final ItemStack itemStack) {
        super.setItem(itemStack);
        setBaseDamage(getAttackDamageFromItem(itemStack));
    }

    @Override
    protected Item getDefaultItem() {
        return HBRegistry.ItemReg.THROWING_AXE.get();
    }

    @Override
    protected void onHitEntity(final EntityHitResult raytrace) {
        final Entity entity = raytrace.getEntity();
        final Entity thrower = getOwner();
        final DamageSource source = damageSources().thrown(this, thrower == null ? this : thrower);
        final SoundEvent sound = SoundEvents.PLAYER_ATTACK_STRONG;

        if (entity.hurtOrSimulate(source, (float) this.getBaseDamage())) {
            if (entity.getType() == EntityTypes.ENDERMAN) {
                return;
            }
        }

        setDeltaMovement(getDeltaMovement().multiply(-0.01D, -0.1D, -0.01D));
        playSound(sound, 1.0F, 1.0F);
    }

    private static float getAttackDamageFromItem(final ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return 2.0F;
        }
        final net.minecraft.world.item.component.ItemAttributeModifiers modifiers =
                itemStack.getOrDefault(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS,
                        net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY);
        float damage = 1.0F; // base player attack damage
        for (final net.minecraft.world.item.component.ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (entry.attribute().is(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)
                    && entry.slot() == net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND) {
                damage += (float) entry.modifier().amount();
            }
        }
        return Math.max(0.0F, damage);
    }

    @Override
    protected void onHit(final HitResult hitResult) {
        super.onHit(hitResult);
        final ItemStack item = this.getItem();
        if (item.isDamageableItem()) {
            item.setDamageValue(item.getDamageValue() + 1);
        }
        if (canPickup()) {
            final ItemEntity itemEntity = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), item);
            level().addFreshEntity(itemEntity);
        }
        discard();
    }

    @Override
    public void playerTouch(final Player player) {
        final Entity thrower = getOwner();
        if (thrower != null && thrower.getUUID() != player.getUUID()) {
            return;
        }
        super.playerTouch(player);
    }

    @Override
    public void addAdditionalSaveData(final ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putDouble(KEY_DAMAGE, getBaseDamage());
    }

    @Override
    public void readAdditionalSaveData(final ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setBaseDamage(tag.getDoubleOr(KEY_DAMAGE, 0.0D));
    }

    @Override
    public boolean shouldRender(final double dX, final double dY, final double dZ) {
        return true;
    }

    public double getBaseDamage() {
        return baseDamage;
    }

    public void setBaseDamage(final double baseDamage) {
        this.baseDamage = baseDamage;
    }

    public void setPickup(final boolean canPickup) {
        this.getEntityData().set(PICKUP, canPickup);
    }

    public boolean canPickup() {
        return getEntityData().get(PICKUP);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.08D;
    }
}

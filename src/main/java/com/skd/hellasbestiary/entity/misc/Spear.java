package com.skd.hellasbestiary.entity.misc;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.item.SpearItem;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Optional;

public class Spear extends AbstractArrow {

    protected static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(Spear.class, EntityDataSerializers.ITEM_STACK);
    protected static final String KEY_ITEM = "Item";
    protected static final String KEY_DAMAGE = "DealtDamage";
    protected static final String KEY_SET_FIRE = "SetFire";
    protected boolean dealtDamage;
    protected boolean enchanted;
    protected int loyaltyLevel;
    protected int setFire;
    protected int returningTicks;

    protected Identifier texture = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/entity/spear/wooden_spear.png");

    public Spear(final EntityType<? extends Spear> type, final Level world) {
        super(type, world);
    }

    public Spear(final Level world, final LivingEntity thrower, final ItemStack item, final int setFire) {
        super(HBRegistry.EntityReg.SPEAR.get(), thrower, world, item.copy(), item.copy());
        setArrowStack(item);
        this.setFire = setFire;
    }

    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ITEM, ItemStack.EMPTY);
    }

    @Override
    public void tick() {
        if (this.inGroundTime > 4) {
            this.dealtDamage = true;
        }

        final Entity entity = this.getOwner();
        if ((this.dealtDamage || this.isNoPhysics()) && entity != null) {
            if (loyaltyLevel > 0 && !this.shouldReturnToThrower()) {
                if (!this.level().isClientSide() && this.pickup == AbstractArrow.Pickup.ALLOWED && this.level() instanceof ServerLevel serverLevel) {
                    this.spawnAtLocation(serverLevel, this.getPickupItem(), 0.1F);
                }
                this.discard();
            } else if (loyaltyLevel > 0) {
                this.setNoPhysics(true);
                final Vec3 vector3d = new Vec3(entity.getX() - this.getX(), entity.getEyeY() - this.getY(),
                        entity.getZ() - this.getZ());
                this.setPosRaw(this.getX(), this.getY() + vector3d.y * 0.015D * loyaltyLevel, this.getZ());
                if (this.level().isClientSide()) {
                    this.yOld = this.getY();
                }

                final double d0 = 0.05D * loyaltyLevel;
                this.setDeltaMovement(this.getDeltaMovement().scale(0.95D).add(vector3d.normalize().scale(d0)));
                if (this.returningTicks == 0) {
                    this.playSound(SoundEvents.TRIDENT_RETURN, 10.0F, 1.0F);
                }
                ++this.returningTicks;
            }
        }

        super.tick();
    }

    protected boolean shouldReturnToThrower() {
        final Entity entity = this.getOwner();
        return entity != null && entity.isAlive() && (!(entity instanceof ServerPlayer) || !entity.isSpectator());
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return ItemStack.EMPTY;
    }

    protected void setArrowStack(final ItemStack stack) {
        this.getEntityData().set(ITEM, stack.copy());
        this.setPickupItemStack(stack.copy());
        final Identifier name = BuiltInRegistries.ITEM.getKey(stack.getItem());
        this.texture = Identifier.fromNamespaceAndPath(name.getNamespace(), "textures/entity/spear/" + name.getPath() + ".png");
        this.loyaltyLevel = getEnchantmentLevel(stack, Enchantments.LOYALTY);
        this.enchanted = stack.hasFoil();
    }

    private int getEnchantmentLevel(final ItemStack stack, final ResourceKey<Enchantment> key) {
        final Holder<Enchantment> holder = level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
        return EnchantmentHelper.getItemEnchantmentLevel(holder, stack);
    }

    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key.equals(ITEM)) {
            final ItemStack stack = this.getEntityData().get(ITEM).copy();
            this.setPickupItemStack(stack);
            final Identifier name = BuiltInRegistries.ITEM.getKey(stack.getItem());
            this.texture = Identifier.fromNamespaceAndPath(name.getNamespace(), "textures/entity/spear/" + name.getPath() + ".png");
            this.loyaltyLevel = getEnchantmentLevel(stack, Enchantments.LOYALTY);
            this.enchanted = stack.hasFoil();
        }
    }

    @Override
    protected void onHitEntity(final EntityHitResult raytrace) {
        final Entity entity = raytrace.getEntity();
        dealtDamage = true;

        final Entity thrower = getOwner();
        final DamageSource source = damageSources().thrown(this, thrower == null ? this : thrower);
        final SoundEvent sound = SoundEvents.TRIDENT_HIT;
        if (setFire > 0) {
            entity.igniteForSeconds(setFire);
        }

        if (entity.hurtOrSimulate(source, (float) this.baseDamage)) {
            if (entity.getType() == EntityTypes.ENDERMAN) {
                return;
            }
            if (entity instanceof final LivingEntity living) {
                if (thrower instanceof final LivingEntity livingThrower) {
                    if (level() instanceof ServerLevel serverLevel) {
                        EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel, living, source, getPickupItem());
                    }
                }
                doPostHurtEffects(living);
            }
        }

        setDeltaMovement(getDeltaMovement().multiply(-0.01D, -0.1D, -0.01D));
        playSound(sound, 1.0F, 1.0F);
    }

    @Override
    protected void doPostHurtEffects(final LivingEntity living) {
        super.doPostHurtEffects(living);
        SpearItem.applyMobEffect(getPickupItem(), living);
    }

    @Nullable
    protected EntityHitResult findHitEntity(final Vec3 startVec, final Vec3 endVec) {
        return this.dealtDamage ? null : super.findHitEntity(startVec, endVec);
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
    public void readAdditionalSaveData(final ValueInput tag) {
        super.readAdditionalSaveData(tag);
        final Optional<ItemStack> storedItem = tag.read(KEY_ITEM, ItemStack.CODEC);
        if (storedItem.isPresent()) {
            setArrowStack(storedItem.get());
        } else {
            this.setPickupItemStack(ItemStack.EMPTY);
        }
        dealtDamage = tag.getBooleanOr(KEY_DAMAGE, false);
        setFire = tag.getIntOr(KEY_SET_FIRE, 0);
    }

    @Override
    public void addAdditionalSaveData(final ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        if (!getPickupItem().isEmpty()) {
            tag.store(KEY_ITEM, ItemStack.CODEC, getPickupItem());
        }
        tag.putBoolean(KEY_DAMAGE, dealtDamage);
        tag.putInt(KEY_SET_FIRE, setFire);
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    @Override
    public boolean shouldRender(final double dX, final double dY, final double dZ) {
        return true;
    }

    public Identifier getTexture() {
        return texture;
    }

    public boolean hasFoil() {
        return enchanted;
    }
}

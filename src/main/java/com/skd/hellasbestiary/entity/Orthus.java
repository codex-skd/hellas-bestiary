package com.skd.hellasbestiary.entity;

import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariants;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.ai.GFBegGoal;
import com.skd.hellasbestiary.entity.ai.ShootFireGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class Orthus extends TamableAnimal implements NeutralMob {

    private static final EntityDataAccessor<Boolean> INTERESTED = SynchedEntityData.defineId(Orthus.class, EntityDataSerializers.BOOLEAN);
    protected static final TagKey<Item> FOOD = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "orthus_food"));

    protected static final String KEY_LIFE_TICKS = "LifeTicks";

    private static final byte CLIENT_START_FIRE_EVENT = 11;
    private static final byte CLIENT_STOP_FIRE_EVENT = 12;

    protected static final double FIRE_RANGE = 4.5D;
    protected static final int MAX_FIRE_TIME = 52;

    protected static final UniformInt ANGER_RANGE = TimeUtil.rangeOfSeconds(20, 39);
    private long angerEndTime;
    @Nullable private EntityReference<LivingEntity> angerTarget;

    protected boolean limitedLifespan;
    protected int limitedLifeTicks;

    protected int fireTime;

    private float interestedAngle;
    private float interestedAngle0;

    public Orthus(final EntityType<? extends Orthus> type, final Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.29D)
                .add(Attributes.ATTACK_DAMAGE, 4.5D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(INTERESTED, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new Orthus.OrthusBegGoal(8.0D));
        this.goalSelector.addGoal(3, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(4, new Orthus.FireAttackGoal(MAX_FIRE_TIME, 165, FIRE_RANGE));
        this.goalSelector.addGoal(5, new LeapAtTargetGoal(this, 0.4F));
        this.goalSelector.addGoal(6, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(7, new FollowOwnerGoal(this, 1.0D, 10.0F, 4.0F));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(9, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(11, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (e, level) -> this.isAngryAt(e, level) || this.wantsToAttack(e, this.getOwner())));
        this.targetSelector.addGoal(5, new NonTameRandomTargetGoal<>(this, Animal.class, false, (e, level) -> e.getType() == EntityTypes.STRIDER));
        this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<>(this, AbstractSkeleton.class, false));
        this.targetSelector.addGoal(7, new ResetUniversalAngerTargetGoal<>(this, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.limitedLifespan && --this.limitedLifeTicks <= 0) {
            this.limitedLifeTicks = 40;
            this.hurt(this.damageSources().starve(), 1.0F);
        }
        if (!this.level().isClientSide()) {
            this.updatePersistentAnger((ServerLevel) this.level(), true);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isAlive()) {
            this.interestedAngle0 = this.interestedAngle;
            if (this.isInterested()) {
                this.interestedAngle += (1.0F - this.interestedAngle) * 0.4F;
            } else {
                this.interestedAngle += (0.0F - this.interestedAngle) * 0.4F;
            }
            if (level().isClientSide() && this.isFireAttack()) {
                spawnFireParticles();
            }
        }
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effectInstance) {
        return effectInstance.getEffect() != MobEffects.WITHER && super.canBeAffected(effectInstance);
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, @Nullable LivingEntity owner) {
        if (target instanceof Ghast) {
            return false;
        } else if (target instanceof TamableAnimal tamable) {
            return !tamable.isTame() || tamable.getOwner() != owner;
        } else if (target instanceof Player targetPlayer && owner instanceof Player ownerPlayer
                && !ownerPlayer.canHarmPlayer(targetPlayer)) {
            return false;
        } else if (target instanceof AbstractHorse horse && horse.isTamed()) {
            return false;
        }
        return true;
    }


    @Override
    public void startPersistentAngerTimer() {
        this.setTimeToRemainAngry(ANGER_RANGE.sample(this.random));
    }

    @Override
    public void setPersistentAngerEndTime(long time) {
        this.angerEndTime = time;
    }

    @Override
    public long getPersistentAngerEndTime() {
        return this.angerEndTime;
    }

    @Override
    public void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> target) {
        this.angerTarget = target;
    }

    @Override
    public EntityReference<LivingEntity> getPersistentAngerTarget() {
        return this.angerTarget;
    }

    public float getTailAngle() {
        if (this.isAngry()) {
            return 1.5393804F;
        } else {
            return this.isTame() ? (0.55F - (this.getMaxHealth() - this.getHealth()) * 0.02F) * (float) Math.PI : ((float) Math.PI / 5F);
        }
    }

    public void setLimitedLife(int life) {
        this.limitedLifespan = true;
        this.limitedLifeTicks = life;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (this.random.nextInt(3) == 0) {
            return SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.CLASSIC).adultSounds().ambientSound().value();
        } else if (this.random.nextInt(3) == 0) {
            return SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.CLASSIC).adultSounds().pantSound().value();
        } else {
            return SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.CLASSIC).adultSounds().growlSound().value();
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.CLASSIC).adultSounds().hurtSound().value();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.CLASSIC).adultSounds().deathSound().value();
    }

    @Override
    protected float getSoundVolume() {
        return 0.8F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(SoundEvents.WOLF_STEP.value(), 0.15F, 1.0F);
    }

    @Override
    protected boolean shouldDropLoot(final ServerLevel level) {
        return !limitedLifespan && super.shouldDropLoot(level);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        if (this.limitedLifespan) {
            compound.putInt(KEY_LIFE_TICKS, this.limitedLifeTicks);
        }
        this.addPersistentAngerSaveData(compound);
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        if (compound.getInt(KEY_LIFE_TICKS).isPresent()) {
            setLimitedLife(compound.getIntOr(KEY_LIFE_TICKS, 0));
        }
        this.readPersistentAngerSaveData(this.level(), compound);
    }

    public void spawnFireParticles() {
        if (!level().isClientSide()) {
            return;
        }
        Vec3 lookVec = this.getLookAngle();
        Vec3 pos = this.getEyePosition(1.0F);
        final double motion = 0.06D;
        final double radius = 0.75D;

        for (int i = 0; i < 5; i++) {
            level().addParticle(ParticleTypes.FLAME,
                    pos.x + (level().getRandom().nextDouble() - 0.5D) * radius,
                    pos.y + (level().getRandom().nextDouble() - 0.5D) * radius,
                    pos.z + (level().getRandom().nextDouble() - 0.5D) * radius,
                    lookVec.x * motion * FIRE_RANGE,
                    lookVec.y * motion * 0.5D,
                    lookVec.z * motion * FIRE_RANGE);
        }
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob parent) {
        Orthus baby = HBRegistry.EntityReg.ORTHUS.get().create(level, EntitySpawnReason.BREEDING);
        if (baby == null) return null;
        EntityReference<LivingEntity> owner = this.getOwnerReference();
        if (owner != null) {
            baby.setOwnerReference(owner);
            baby.setTame(true, true);
        }
        return baby;
    }

    @Override
    public void setTame(boolean tamed, boolean applyTamingSideEffects) {
        super.setTame(tamed, applyTamingSideEffects);
        if (tamed) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(36.0D);
            this.setHealth(36.0F);
        } else {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(24.0D);
        }
    }

    @Override
    public void tame(Player player) {
        super.tame(player);
        setFireAttack(false);
        setTarget(null);
        setLastHurtByMob(null);
        forgetCurrentTargetAndRefreshUniversalAnger();
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(FOOD);
    }

    @Override
    public boolean canMate(Animal otherAnimal) {
        if (otherAnimal == this) {
            return false;
        } else if (!this.isTame()) {
            return false;
        } else if (!(otherAnimal instanceof Orthus orthus)) {
            return false;
        } else {
            if (!orthus.isTame()) {
                return false;
            } else if (orthus.isInSittingPose()) {
                return false;
            } else {
                return this.isInLove() && orthus.isInLove();
            }
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);
        if (this.level().isClientSide()) {
            boolean flag = this.isOwnedBy(player) || this.isTame()
                    || heldItem.is(FOOD) && !this.isTame();
            return flag ? InteractionResult.CONSUME : InteractionResult.PASS;
        } else {
            if (this.isTame()) {
                if ((this.isFood(heldItem)) && this.getHealth() < this.getMaxHealth()) {
                    if (!player.isCreative()) {
                        heldItem.shrink(1);
                    }
                    var food = heldItem.get(net.minecraft.core.component.DataComponents.FOOD);
                    this.heal(food != null ? (float) food.nutrition() : 2.0F);
                    return InteractionResult.SUCCESS;
                }

                InteractionResult actionresulttype = super.mobInteract(player, hand);
                if ((!actionresulttype.consumesAction() || this.isBaby()) && this.isOwnedBy(player)) {
                    this.setOrderedToSit(!this.isOrderedToSit());
                    this.jumping = false;
                    this.navigation.stop();
                    this.setFireAttack(false);
                    this.setTarget(null);
                    this.setLastHurtByMob(null);
                    this.forgetCurrentTargetAndRefreshUniversalAnger();
                    return InteractionResult.SUCCESS;
                }
                return actionresulttype;

            } else if (heldItem.is(FOOD)) {
                if (this.isAngry()) {
                    this.setPersistentAngerTarget(null);
                }
                if (!player.isCreative()) {
                    heldItem.shrink(1);
                }
                if (this.random.nextInt(4) == 0 && !net.neoforged.neoforge.event.EventHooks.onAnimalTame(this, player)) {
                    this.tame(player);
                    this.setFireAttack(false);
                    this.setTarget(null);
                    this.setLastHurtByMob(null);
                    this.forgetCurrentTargetAndRefreshUniversalAnger();
                    this.navigation.stop();
                    this.setOrderedToSit(true);
                    this.level().broadcastEntityEvent(this, (byte) 7);
                } else {
                    this.level().broadcastEntityEvent(this, (byte) 6);
                }
                return InteractionResult.SUCCESS;
            }

            return super.mobInteract(player, hand);
        }
    }

    @Override
    public void handleEntityEvent(byte event) {
        switch (event) {
            case CLIENT_START_FIRE_EVENT -> setFireAttack(true);
            case CLIENT_STOP_FIRE_EVENT -> setFireAttack(false);
            default -> super.handleEntityEvent(event);
        }
    }

    public void setInterested(final boolean interested) {
        this.getEntityData().set(INTERESTED, interested);
    }

    public boolean isInterested() {
        return this.getEntityData().get(INTERESTED);
    }

    public float getHeadRollAngle(float partialTick) {
        return Mth.lerp(partialTick, this.interestedAngle0, this.interestedAngle) * 0.15F * (float) Math.PI;
    }

    public void setFireAttack(final boolean shooting) {
        if (shooting) {
            this.fireTime = MAX_FIRE_TIME;
            if (!level().isClientSide()) {
                level().broadcastEntityEvent(this, CLIENT_START_FIRE_EVENT);
            }
        } else {
            this.fireTime = 0;
            if (!level().isClientSide()) {
                level().broadcastEntityEvent(this, CLIENT_STOP_FIRE_EVENT);
            }
        }
    }

    public boolean isFireAttack() {
        return this.fireTime > 0;
    }

    class OrthusBegGoal extends GFBegGoal {

        protected OrthusBegGoal(final double rangeIn) {
            super(Orthus.this, rangeIn, 10, item -> item.is(FOOD));
        }

        @Override
        public void start() {
            super.start();
            if (Orthus.this.isFireAttack()) {
                Orthus.this.setFireAttack(false);
            }
            Orthus.this.setInterested(true);
        }

        @Override
        public void stop() {
            super.stop();
            Orthus.this.setInterested(false);
        }
    }

    class FireAttackGoal extends ShootFireGoal {

        protected FireAttackGoal(final int fireTimeIn, final int maxCooldownIn, final double fireRange) {
            super(Orthus.this, fireTimeIn, maxCooldownIn, fireRange);
        }

        @Override
        public boolean canUse() {
            return super.canUse() && !Orthus.this.isFireAttack() && !Orthus.this.isOrderedToSit() && !Orthus.this.isInSittingPose();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = Orthus.this.getTarget();
            return target != null && Orthus.this.wantsToAttack(target, Orthus.this.getOwner())
                    && !target.fireImmune()
                    && Orthus.this.isFireAttack() && super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            Orthus.this.setFireAttack(true);
        }

        @Override
        public void stop() {
            super.stop();
            Orthus.this.setFireAttack(false);
        }
    }
}

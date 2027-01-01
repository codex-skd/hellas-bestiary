package com.skd.hellasbestiary.entity.monster;

import net.minecraft.core.particles.SpellParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.cow.CowSoundVariants;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;

public class Minotaur extends Monster {
    protected static final EntityDataAccessor<Byte> STATE = SynchedEntityData.defineId(Minotaur.class, EntityDataSerializers.BYTE);
    protected static final String KEY_STATE = "MinotaurState";
    protected static final byte NONE = (byte) 0;
    protected static final byte CHARGING = (byte) 1;
    protected static final byte STUNNED = (byte) 2;

    protected static final int STUN_DURATION = 80;

    protected final AttributeModifier knockbackModifier = new AttributeModifier(
            Identifier.fromNamespaceAndPath("hellas_bestiary", "charge_knockback_bonus"), 2.25F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    protected final AttributeModifier knockbackResistanceModifier = new AttributeModifier(
            Identifier.fromNamespaceAndPath("hellas_bestiary", "charge_knockback_resistance_bonus"), 1.0F, AttributeModifier.Operation.ADD_VALUE);
    protected final AttributeModifier attackModifier = new AttributeModifier(
            Identifier.fromNamespaceAndPath("hellas_bestiary", "charge_attack_bonus"), 2.5F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    public Minotaur(final EntityType<? extends Minotaur> type, final Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 3.5D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.25D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.57D)
                .add(Attributes.ARMOR, 2.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, NONE);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new StunnedGoal());
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        registerChargeGoal();
    }

    protected void registerChargeGoal() {
        this.goalSelector.addGoal(2, new ChargeAttackGoal(2.78D));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() && this.isStunned()) {
            spawnStunnedParticles();
        }
    }

    @Override
    public boolean canAttack(final LivingEntity target) {
        return super.canAttack(target);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.COW_SOUNDS.get(CowSoundVariants.SoundSet.CLASSIC).ambientSound().value();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SoundEvents.COW_SOUNDS.get(CowSoundVariants.SoundSet.CLASSIC).hurtSound().value();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.COW_SOUNDS.get(CowSoundVariants.SoundSet.CLASSIC).deathSound().value();
    }

    @Override
    protected float getSoundVolume() {
        return 0.8F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(SoundEvents.COW_SOUNDS.get(CowSoundVariants.SoundSet.CLASSIC).stepSound().value(), 0.15F, 1.0F);
    }

    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float amount) {
        if (this.isEffectiveAi()) {
            this.setCharging(false);
            this.setStunned(false);
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putByte(KEY_STATE, this.getMinotaurState());
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.setMinotaurState(compound.getByteOr(KEY_STATE, (byte) 0));
    }

    public byte getMinotaurState() {
        return this.getEntityData().get(STATE);
    }

    public void setMinotaurState(final byte state) {
        this.getEntityData().set(STATE, state);
    }

    public boolean isNoneState() {
        return getMinotaurState() == NONE;
    }

    public boolean isCharging() {
        return getMinotaurState() == CHARGING;
    }

    public boolean isStunned() {
        return getMinotaurState() == STUNNED;
    }

    public void setCharging(final boolean charging) {
        setMinotaurState(charging ? CHARGING : NONE);
        if (!this.level().isClientSide()) {
            if (this.getAttribute(Attributes.KNOCKBACK_RESISTANCE) != null) {
                AttributeInstance knockbackResist = this.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
                boolean hasModifier = knockbackResist.hasModifier(knockbackResistanceModifier.id());
                if (!charging && hasModifier) {
                    knockbackResist.removeModifier(knockbackResistanceModifier.id());
                } else if (charging && !hasModifier) {
                    knockbackResist.addTransientModifier(knockbackResistanceModifier);
                }
            }
        }
    }

    public void setStunned(final boolean stunned) {
        setMinotaurState(stunned ? STUNNED : NONE);
    }

    public void spawnStunnedParticles() {
        final double motion = 0.09D;
        final double radius = 0.7D;
        for (int i = 0; i < 2; i++) {
            this.level().addParticle(SpellParticleOption.create(ParticleTypes.INSTANT_EFFECT, -1, 1.0F),
                    this.getX() + (this.random.nextDouble() - 0.5D) * radius,
                    this.getEyeY() + (this.random.nextDouble() - 0.5D) * radius * 0.75D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * radius,
                    (this.random.nextDouble() - 0.5D) * motion,
                    (this.random.nextDouble() - 0.5D) * motion * 0.5D,
                    (this.random.nextDouble() - 0.5D) * motion);
        }
    }

    public void applyChargeAttack(final LivingEntity target) {
        if (this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            this.getAttribute(Attributes.ATTACK_DAMAGE).addTransientModifier(attackModifier);
        }
        if (this.getAttribute(Attributes.ATTACK_KNOCKBACK) != null) {
            this.getAttribute(Attributes.ATTACK_KNOCKBACK).addTransientModifier(this.knockbackModifier);
        }
        this.doHurtTarget((ServerLevel) this.level(), target);
        if (this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            this.getAttribute(Attributes.ATTACK_DAMAGE).removeModifier(attackModifier.id());
        }
        if (this.getAttribute(Attributes.ATTACK_KNOCKBACK) != null) {
            this.getAttribute(Attributes.ATTACK_KNOCKBACK).removeModifier(this.knockbackModifier.id());
        }
    }

    class StunnedGoal extends Goal {
        private int stunnedTime;

        public StunnedGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return Minotaur.this.isStunned();
        }

        @Override
        public void start() {
            this.stunnedTime = 0;
            Minotaur.this.getNavigation().stop();
        }

        @Override
        public void tick() {
            this.stunnedTime++;
            if (this.stunnedTime >= STUN_DURATION) {
                Minotaur.this.setStunned(false);
            }
        }

        @Override
        public void stop() {
            Minotaur.this.setStunned(false);
        }
    }

    class ChargeAttackGoal extends Goal {
        private final double chargeSpeed;
        private LivingEntity chargeTarget;
        private int chargeTime;

        public ChargeAttackGoal(double chargeSpeed) {
            this.chargeSpeed = chargeSpeed;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = Minotaur.this.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }
            return Minotaur.this.isNoneState() && Minotaur.this.distanceToSqr(target) > 9.0D && Minotaur.this.distanceToSqr(target) < 256.0D && Minotaur.this.getRandom().nextInt(100) == 0;
        }

        @Override
        public void start() {
            this.chargeTarget = Minotaur.this.getTarget();
            this.chargeTime = 0;
            Minotaur.this.setCharging(true);
        }

        @Override
        public void tick() {
            if (this.chargeTarget == null) {
                return;
            }
            Minotaur.this.getLookControl().setLookAt(this.chargeTarget, 30.0F, 30.0F);
            Minotaur.this.getNavigation().moveTo(this.chargeTarget, this.chargeSpeed);
            this.chargeTime++;
            if (Minotaur.this.getBoundingBox().inflate(0.3D).intersects(this.chargeTarget.getBoundingBox())) {
                Minotaur.this.applyChargeAttack(this.chargeTarget);
                Minotaur.this.setCharging(false);
                Minotaur.this.setStunned(true);
                Minotaur.this.setDeltaMovement(Minotaur.this.getDeltaMovement().scale(-0.25D));
            } else if (this.chargeTime > 60) {
                Minotaur.this.setCharging(false);
            }
        }

        @Override
        public void stop() {
            this.chargeTarget = null;
            Minotaur.this.setCharging(false);
        }
    }
}
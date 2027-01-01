package com.skd.hellasbestiary.entity.monster;

import net.minecraft.server.level.ServerLevel;
import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.ai.GoToWaterGoal;
import com.skd.hellasbestiary.entity.ai.WaterAnimalMoveControl;
import com.skd.hellasbestiary.util.SpawnRulesUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;


import java.util.EnumSet;

public class Siren extends WaterAnimal implements Enemy {

    private static final EntityDataAccessor<Boolean> CHARMING = SynchedEntityData.defineId(Siren.class, EntityDataSerializers.BOOLEAN);
    private static final AttributeModifier ATTACK_MODIFIER = new AttributeModifier(Identifier.fromNamespaceAndPath("hellas_bestiary", "siren_charm"), 2.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    private static final int STUN_DURATION = 80;

    protected EntityDimensions swimmingDimensions;

    public Siren(final EntityType<? extends Siren> type, final Level worldIn) {
        super(type, worldIn);
        this.moveControl = new WaterAnimalMoveControl(this);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
        this.swimmingDimensions = EntityDimensions.scalable(0.6F, 0.6F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.STEP_HEIGHT, 1.2D);
    }

    public static boolean checkSirenSpawnRules(EntityType<? extends PathfinderMob> entityType, LevelAccessor level, EntitySpawnReason mobSpawnType, BlockPos pos, RandomSource rand) {
        return SpawnRulesUtil.checkSurfaceWaterMobSpawnRules(entityType, level, mobSpawnType, pos, rand);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new GoToWaterGoal(this, 1.0D, false));
        this.goalSelector.addGoal(2, new Siren.CharmAttackGoal(250, 100, 12));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.1D, false));
        this.goalSelector.addGoal(4, new AvoidEntityGoal<>(this, com.skd.hellasbestiary.entity.boss.Charybdis.class, 10.0F, 1.2D, 1.1D));
        this.goalSelector.addGoal(5, new AvoidEntityGoal<>(this, Pufferfish.class, 10.0F, 1.2D, 1.0D));
        this.goalSelector.addGoal(6, new RandomSwimmingGoal(this, 0.9D, 140));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CHARMING, Boolean.FALSE);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.isCharming() && random.nextInt(8) == 0) {
            final float color = 0.065F + random.nextFloat() * 0.025F;
            this.playSound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.8F, color * 15);
            level().addParticle(ParticleTypes.NOTE, this.getX(), this.getEyeY() + 0.15D, this.getZ(), color, 0.0D, 0.0D);
        }
    }

    @Override
    public void tick() {
        super.tick();
        boolean inWater = this.isInWaterOrRain();
        if (!inWater && this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().add((this.random.nextFloat() * 2.0F - 1.0F) * 0.2F, 0.5D, (this.random.nextFloat() * 2.0F - 1.0F) * 0.2F));
            this.setYRot(this.random.nextFloat() * 360.0F);
            this.setOnGround(false);
            this.needsSync = true;
        }
        if (!inWater || this.getDeltaMovement().horizontalDistanceSqr() > 0.0012D) {
            this.setPose(Pose.SWIMMING);
        } else if (this.getPose() == Pose.SWIMMING) {
            this.setPose(Pose.STANDING);
        }
    }

    @Override
    public MobCategory getClassification(boolean forSpawnCount) {
        return MobCategory.MONSTER;
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return (pose == Pose.SWIMMING) ? swimmingDimensions : super.getDefaultDimensions(pose);
    }

    @Override
    public void updateSwimming() {
        if (!this.level().isClientSide()) {
            this.setSwimming(true);
        }
    }

    @Override
    protected void handleAirSupply(final ServerLevel level, int air) {
    }

    @Override
    public boolean isPushedByFluid() {
        return !isSwimming();
    }

    public void setCharming(final boolean isCharming) {
        this.getEntityData().set(CHARMING, isCharming);
    }

    public boolean isCharming() {
        return this.getEntityData().get(CHARMING);
    }

    @Override
    public boolean doHurtTarget(final ServerLevel level, Entity target) {
        boolean charming = isCharming();
        var attr = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (charming && attr != null && !attr.hasModifier(ATTACK_MODIFIER.id())) {
            attr.addTransientModifier(ATTACK_MODIFIER);
        }
        boolean success = super.doHurtTarget(level, target);
        if (charming && attr != null) {
            attr.removeModifier(ATTACK_MODIFIER);
        }
        if (charming && success && target instanceof LivingEntity livingEntity) {
            if (HBConfig.CONFIG.STUNNED_NERF.get()) {
                livingEntity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, STUN_DURATION, 0));
                livingEntity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, STUN_DURATION, 0));
            } else {
                livingEntity.addEffect(new MobEffectInstance(HBRegistry.MobEffectReg.STUNNED, STUN_DURATION, 0));
            }
        }
        return success;
    }

    class CharmAttackGoal extends Goal {

        protected final int maxDuration;
        protected final int maxCooldown;
        protected final float range;

        protected int duration;
        protected int cooldown;

        public CharmAttackGoal(final int duration, final int cooldown, final int range) {
            this.setFlags(EnumSet.noneOf(Goal.Flag.class));
            this.duration = 0;
            this.maxDuration = duration;
            this.maxCooldown = cooldown;
            this.cooldown = 60;
            this.range = range;
        }

        @Override
        public boolean canUse() {
            if (cooldown > 0) {
                cooldown--;
            } else {
                return Siren.this.getTarget() != null && Siren.this.closerThan(Siren.this.getTarget(), range);
            }
            return false;
        }

        @Override
        public void start() {
            Siren.this.setCharming(true);
            this.duration = maxDuration;
        }

        @Override
        public boolean canContinueToUse() {
            return duration > 0 && Siren.this.getTarget() != null && Siren.this.closerThan(Siren.this.getTarget(), range + 2.0F);
        }

        @Override
        public void tick() {
            duration--;
            if (duration <= 0) {
                stop();
            }
        }

        @Override
        public void stop() {
            Siren.this.setCharming(false);
            this.cooldown = maxCooldown;
            this.duration = 0;
        }
    }
}

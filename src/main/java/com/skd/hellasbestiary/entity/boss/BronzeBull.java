package com.skd.hellasbestiary.entity.boss;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.ai.CooldownMeleeAttackGoal;
import com.skd.hellasbestiary.entity.ai.ShootFireGoal;
import com.skd.hellasbestiary.entity.util.HasCustomCooldown;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;

public class BronzeBull extends Monster implements HasCustomCooldown {

    private static final EntityDataAccessor<Byte> STATE = SynchedEntityData.defineId(BronzeBull.class, EntityDataSerializers.BYTE);
    private static final String KEY_STATE = "BullState";
    private static final String KEY_SPAWN = "SpawnTime";
    private static final byte NONE = (byte) 0;
    private static final byte SPAWNING = (byte) 1;
    private static final byte FIRING = (byte) 2;
    private static final byte GORING = (byte) 3;
    private static final byte SPAWN_EVENT = 8;
    private static final byte FIRING_EVENT = 9;
    private static final byte GORING_EVENT = 10;

    private static final double FIRE_RANGE = 10.0D;
    private static final int MAX_SPAWN_TIME = 90;
    private static final int MAX_FIRING_TIME = 89;
    private static final int MAX_GORING_TIME = 130;
    private static final int MELEE_COOLDOWN = 50;

    private final ServerBossEvent bossInfo = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);

    private int firingTime;
    private int spawnTime;
    private int goringTime0;
    private int goringTime;
    private int attackCooldown;

    public BronzeBull(final EntityType<? extends BronzeBull> type, final Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 230.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.125D)
                .add(Attributes.ARMOR, 12.0D)
                .add(Attributes.STEP_HEIGHT, 1.2D);
    }

    public static BronzeBull spawnBronzeBull(final Level level, final BlockPos pos, final float yaw) {
        BronzeBull entity = HBRegistry.EntityReg.BRONZE_BULL.get().create(level, EntitySpawnReason.TRIGGERED);
        if (entity == null) {
            return null;
        }
        entity.snapTo(pos.getX() + 0.5D, pos.getY() + 0.1D, pos.getZ() + 0.5D, yaw, 0.0F);
        entity.yBodyRot = yaw;
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.addFreshEntityWithPassengers(entity);
            entity.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(pos), EntitySpawnReason.MOB_SUMMONED, null);
            for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, entity.getBoundingBox().inflate(25.0D))) {
                CriteriaTriggers.SUMMONED_ENTITY.trigger(player, entity);
            }
        } else {
            level.addFreshEntity(entity);
        }
        entity.setSpawning(true);
        entity.playSound(SoundEvents.WITHER_SPAWN, 1.2F, 1.0F);
        return entity;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, NONE);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new BronzeBullSpawningGoal());
        this.goalSelector.addGoal(1, new BronzeBullFireAttackGoal(MAX_FIRING_TIME, 150));
        this.goalSelector.addGoal(3, new BronzeBull.BronzeBullMeleeAttackGoal(1.25D, false));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public void aiStep() {
        super.aiStep();

        this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());

        if (!level().isClientSide()) {
            this.tickCustomCooldown();
        }

        if (isSpawning() || spawnTime > 0) {
            if (--spawnTime <= 0) {
                setSpawning(false);
            }
        }

        goringTime0 = goringTime;
        if (isGoring() || goringTime > 0) {
            if (--goringTime <= 0) {
                setGoring(false);
            }
        }

        if (isFiring() || firingTime > 0) {
            if (--firingTime <= 0) {
                setFiring(false);
            }
        }

        if (this.isEffectiveAi() && (this.isFiring() || this.isGoring()) && this.getTarget() == null) {
            this.setFiring(false);
            this.setGoring(false);
        }

        if (level().isClientSide() && this.isFiring()) {
            spawnFireParticles();
        }

        if (this.level().isClientSide()) {
            final double x = this.getX();
            final double y = this.getY() + 1.25D;
            final double z = this.getZ();
            final double motion = 0.06D;
            final double radius = this.getBbWidth() * 1.15D;
            level().addParticle(ParticleTypes.LAVA,
                    x + (level().getRandom().nextDouble() - 0.5D) * radius,
                    y + (level().getRandom().nextDouble() - 0.5D) * radius,
                    z + (level().getRandom().nextDouble() - 0.5D) * radius,
                    (level().getRandom().nextDouble() - 0.5D) * motion,
                    (level().getRandom().nextDouble() - 0.5D) * 0.07D,
                    (level().getRandom().nextDouble() - 0.5D) * motion);
        }
    }

    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity entity) {
        if (!isGoring()) {
            setGoring(true);
        }
        if (super.doHurtTarget(level, entity)) {
            final double knockbackFactor = 0.82D;
            final Vec3 myPos = this.position();
            final Vec3 ePos = entity.position();
            final double dX = Math.signum(ePos.x - myPos.x) * knockbackFactor;
            final double dZ = Math.signum(ePos.z - myPos.z) * knockbackFactor;
            entity.push(dX, knockbackFactor / 2.0D, dZ);
            entity.syncVelocity = true;
            this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 0.6F + random.nextFloat() * 0.2F);
            return true;
        }
        return false;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType,
                                        @Nullable SpawnGroupData spawnDataIn) {
        final SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnDataIn);
        this.setSpawning(true);
        return data;
    }

    @Override
    protected float getJumpPower() {
        return 0.42F * this.getBlockJumpFactor();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(final double disToPlayer) {
        return false;
    }

    @Override
    protected boolean canRide(Entity entityIn) {
        return false;
    }

    @Override
    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource source) {
        return isSpawning() || source.is(net.minecraft.tags.DamageTypeTags.IS_DROWNING)
                || source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)
                || source.is(net.minecraft.world.damagesource.DamageTypes.WITHER)
                || source.getDirectEntity() instanceof AbstractArrow
                || super.isInvulnerableTo(level, source);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 280;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLAZE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 1.8F;
    }

    @Override
    public float getVoicePitch() {
        return 0.6F + random.nextFloat() * 0.25F;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putByte(KEY_STATE, this.getState());
        compound.putInt(KEY_SPAWN, spawnTime);
        saveCustomCooldown(compound);
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.setState(compound.getByteOr(KEY_STATE, (byte) 0));
        spawnTime = compound.getIntOr(KEY_SPAWN, 0);
        readCustomCooldown(compound);
    }

    public void spawnFireParticles() {
        if (!level().isClientSide()) {
            return;
        }
        Vec3 lookVec = this.getLookAngle();
        Vec3 pos = this.getEyePosition(1.0F).subtract(0.0D, 0.25D, 0.0D);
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

    public byte getState() {
        return this.getEntityData().get(STATE);
    }

    public void setState(final byte state) {
        this.getEntityData().set(STATE, state);
    }

    public boolean isNoneState() {
        return getState() == NONE;
    }

    public boolean isSpawning() {
        return spawnTime > 0 || getState() == SPAWNING;
    }

    public boolean isFiring() {
        return getState() == FIRING || firingTime > 0;
    }

    public boolean isGoring() {
        return getState() == GORING || goringTime > 0;
    }

    public void setFiring(final boolean firing) {
        firingTime = firing ? MAX_FIRING_TIME : 0;
        setState(firing ? FIRING : NONE);
        if (firing && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, FIRING_EVENT);
        }
    }

    public void setGoring(final boolean goring) {
        goringTime = goring ? MAX_GORING_TIME : 0;
        setState(goring ? GORING : NONE);
        if (goring && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, GORING_EVENT);
            destroyIntersectingBlocks(1.45F + 0.75F * random.nextFloat(), 2.0D);
        }
    }

    public void setSpawning(final boolean spawning) {
        spawnTime = spawning ? MAX_SPAWN_TIME : 0;
        setState(spawning ? SPAWNING : NONE);
        if (spawning && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, SPAWN_EVENT);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case SPAWN_EVENT:
                setSpawning(true);
                break;
            case FIRING_EVENT:
                setFiring(true);
                break;
            case GORING_EVENT:
                setGoring(true);
                break;
            default:
                super.handleEntityEvent(id);
                break;
        }
    }

    public float getSpawnPercent(final float partialTick) {
        return Math.max(0, spawnTime - partialTick) / (float) MAX_SPAWN_TIME;
    }

    public float getFiringPercent(final float partialTick) {
        return Math.max(0, firingTime - partialTick) / (float) MAX_FIRING_TIME;
    }

    public float getGoringPercent(final float partialTick) {
        return Mth.lerp(partialTick, goringTime0, goringTime) / (float) MAX_GORING_TIME;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossInfo.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossInfo.removePlayer(player);
    }

    private void destroyIntersectingBlocks(final float maxHardness, final double offset) {
        if (this.level() instanceof ServerLevel serverLevel && !serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)) {
            return;
        }
        final Vec3 facing = Vec3.directionFromRotation(this.getRotationVector());
        final AABB box = this.getBoundingBox().move(facing.normalize().scale(offset));
        BlockPos.betweenClosedStream(box).forEach(p -> {
            BlockState b = this.level().getBlockState(p);
            if ((b.canOcclude() || b.isSolid() && !b.is(Blocks.COBWEB)) && b.getDestroySpeed(level(), p) >= 0.0F && b.getDestroySpeed(level(), p) < maxHardness && !b.is(BlockTags.WITHER_IMMUNE)) {
                this.level().destroyBlock(p, true);
            }
        });
    }

    @Override
    public void setCustomCooldown(int cooldown) {
        this.attackCooldown = cooldown;
    }

    @Override
    public int getCustomCooldown() {
        return this.attackCooldown;
    }

    class BronzeBullMeleeAttackGoal extends CooldownMeleeAttackGoal<BronzeBull> {

        public BronzeBullMeleeAttackGoal(double speedIn, boolean useLongMemory) {
            super(BronzeBull.this, speedIn, useLongMemory, MELEE_COOLDOWN);
        }

        @Override
        protected boolean canPerformAttack(LivingEntity attackTarget) {
            // original reach: default reach squared minus 2
            final double reachSqr = this.mob.getBbWidth() * 2.0F * this.mob.getBbWidth() * 2.0F + attackTarget.getBbWidth() - 2.0D;
            return this.isTimeToAttack() && this.mob.distanceToSqr(attackTarget) <= reachSqr
                    && this.mob.getSensing().hasLineOfSight(attackTarget);
        }
    }

    class BronzeBullSpawningGoal extends Goal {

        public BronzeBullSpawningGoal() {
            setFlags(EnumSet.allOf(Goal.Flag.class));
        }

        @Override
        public boolean canUse() {
            return BronzeBull.this.isSpawning();
        }

        @Override
        public void tick() {
            BronzeBull.this.getNavigation().stop();
            BronzeBull.this.getLookControl().setLookAt(BronzeBull.this.getX(), BronzeBull.this.getY(), BronzeBull.this.getZ());
            BronzeBull.this.setYRot(0.0F);
            BronzeBull.this.setXRot(0.0F);
        }
    }

    class BronzeBullFireAttackGoal extends ShootFireGoal {

        protected BronzeBullFireAttackGoal(final int fireTimeIn, final int maxCooldownIn) {
            super(BronzeBull.this, fireTimeIn, maxCooldownIn, FIRE_RANGE);
        }

        @Override
        public boolean canUse() {
            return super.canUse() && BronzeBull.this.isNoneState();
        }

        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse() && BronzeBull.this.isFiring();
        }

        @Override
        public void start() {
            super.start();
            BronzeBull.this.setFiring(true);
        }

        @Override
        public void stop() {
            super.stop();
            BronzeBull.this.setFiring(false);
        }
    }
}

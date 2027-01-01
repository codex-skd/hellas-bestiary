package com.skd.hellasbestiary.entity.boss;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.Whirl;
import com.skd.hellasbestiary.entity.ai.SwirlGoal;
import com.skd.hellasbestiary.entity.misc.WaterSpell;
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
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;

public class Charybdis extends WaterAnimal implements Enemy {

    private static final EntityDataAccessor<Byte> STATE = SynchedEntityData.defineId(Charybdis.class, EntityDataSerializers.BYTE);
    private static final String KEY_STATE = "CharybdisState";
    private static final String KEY_SPAWN_TIME = "SpawnTime";
    private static final String KEY_SWIRL_TIME = "SwirlTime";
    private static final String KEY_THROW_TIME = "ThrowTime";

    private static final byte NONE = (byte) 0;
    private static final byte SPAWNING = (byte) 1;
    private static final byte SWIRLING = (byte) 2;
    private static final byte THROWING = (byte) 4;

    private static final byte NONE_CLIENT = 8;
    private static final byte SPAWN_CLIENT = 9;
    private static final byte SWIRL_CLIENT = 10;
    private static final byte THROW_CLIENT = 11;

    private static final double RANGE = 15.0D;
    private static final int SPAWN_TIME = 50;
    private static final int SWIRL_TIME = 240;
    private static final int THROW_TIME = 34;

    protected static final Predicate<Entity> CAN_TARGET = e -> e.isInWater()
            && !e.isSpectator() && !(e instanceof Player p && p.isCreative())
            && !(e.getType() == HBRegistry.EntityReg.SCYLLA.get()
            || e.getType() == HBRegistry.EntityReg.WHIRL.get()
            || e.getType() == HBRegistry.EntityReg.CHARYBDIS.get())
            && (e instanceof LivingEntity || e instanceof Boat || e instanceof ItemEntity);

    private final ServerBossEvent bossInfo = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);

    private int spawnTime0;
    private int spawnTime;
    private int swirlTime0;
    private int swirlTime;
    private int throwTime0;
    private int throwTime;

    public Charybdis(final EntityType<? extends Charybdis> type, final Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static Charybdis spawnCharybdis(final ServerLevel level, final Whirl whirl) {
        Charybdis entity = HBRegistry.EntityReg.CHARYBDIS.get().create(level, EntitySpawnReason.TRIGGERED);
        if (entity == null) {
            return null;
        }
        entity.snapTo(whirl.getX(), whirl.getY() - 2.8D, whirl.getZ(), whirl.getYRot(), whirl.getXRot());
        if (whirl.hasCustomName()) {
            entity.setCustomName(whirl.getCustomName());
            entity.setCustomNameVisible(whirl.isCustomNameVisible());
        }
        entity.setPersistenceRequired();
        entity.yBodyRot = whirl.yBodyRot;
        entity.setPortalCooldown();
        level.addFreshEntityWithPassengers(entity);
        entity.finalizeSpawn(level, level.getCurrentDifficultyAt(whirl.blockPosition()), EntitySpawnReason.CONVERSION, null);
        entity.setState(SPAWNING);
        whirl.discard();
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, entity.getBoundingBox().inflate(16.0D))) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(player, entity);
        }
        entity.playSound(SoundEvents.WITHER_SPAWN, 1.2F, 1.0F);
        if (level.getRandom().nextFloat() * 100.0F < HBConfig.CONFIG.SCYLLA_SPAWN_CHANCE.get()) {
            entity.spawnScylla(level);
        }
        return entity;
    }

    protected Scylla spawnScylla(final ServerLevel level) {
        final Scylla entity = HBRegistry.EntityReg.SCYLLA.get().create(level, EntitySpawnReason.TRIGGERED);
        if (entity == null) {
            return null;
        }
        final BlockPos entityPos = BlockPos.containing(position());
        final BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        final int radius = Mth.ceil(getBbWidth() * 1.5F);
        AABB aabb;
        for (int tries = 0, maxTries = 24; tries < maxTries; tries++) {
            blockPos.setWithOffset(entityPos,
                    level.getRandom().nextInt(radius * 2) - radius,
                    level.getRandom().nextInt(4) - 2,
                    level.getRandom().nextInt(radius * 2) - radius);
            aabb = HBRegistry.EntityReg.SCYLLA.get().getDimensions().makeBoundingBox(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            if (level.isWaterAt(blockPos) && level.noCollision(entity, aabb)) {
                entity.snapTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 0, 0);
                entity.setPersistenceRequired();
                entity.setPortalCooldown();
                level.addFreshEntityWithPassengers(entity);
                entity.finalizeSpawn(level, level.getCurrentDifficultyAt(blockPos), EntitySpawnReason.MOB_SUMMONED, null);
                entity.playSound(SoundEvents.GHAST_SCREAM, 1.2F, 1.0F);
                return entity;
            }
        }
        entity.discard();
        return null;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 180.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.10D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.STEP_HEIGHT, 1.2D);
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, NONE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new Charybdis.CharybdisSwirlGoal(this, SWIRL_TIME, 90, RANGE));
        this.goalSelector.addGoal(3, new Charybdis.ThrowGoal(THROW_TIME, 130, RANGE * 0.75D));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
        this.bossInfo.setVisible(HBConfig.CONFIG.showScyllaBossBar());
        spawnTime0 = spawnTime;
        if (isSpawning()) {
            spawnTime = Math.max(spawnTime - 1, 0);
            if (spawnTime <= 0) {
                setState(NONE);
            }
        }
        swirlTime0 = swirlTime;
        if (isSwirling()) {
            swirlTime = Math.min(swirlTime + 1, SWIRL_TIME);
            this.setYBodyRot(this.yBodyRot + 5);
        } else if (swirlTime > 0) {
            swirlTime--;
        }
        throwTime0 = throwTime;
        if (isThrowing()) {
            throwTime = Math.min(throwTime + 1, THROW_TIME);
        } else if (throwTime > 0) {
            throwTime--;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && tickCount % 3 == 0 && this.isInWater()) {
            getEntitiesInRange(RANGE).forEach(e -> bubbles(e.getX(), e.getY(), e.getZ(), e.getBbWidth(), 5));
            final float spawnPercent = this.getSpawnPercent(0.0F);
            float maxY = this.getBbHeight() * spawnPercent * 1.65F;
            float y = 0;
            float nY = 120.0F * spawnPercent;
            float dY = maxY / Math.max(1.0F, nY);
            double posX = this.getX();
            double posY = this.getY();
            double posZ = this.getZ();
            for (float a = 0, nA = 28 + random.nextInt(4), dA = (2 * (float) Math.PI) / nA; y < maxY; a += dA) {
                float radius = y * 0.5F;
                float cosA = Mth.cos(a) * radius;
                float sinA = Mth.sin(a) * radius;
                level().addParticle(ParticleTypes.BUBBLE, posX + cosA, posY + y - (maxY * 0.4), posZ + sinA, 0.0D, 0.085D, 0.0D);
                y += dY;
            }
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType,
                                        @Nullable SpawnGroupData spawnDataIn) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnDataIn);
        this.setState(SPAWNING);
        return data;
    }

    @Override
    public MobCategory getClassification(boolean forSpawnCount) {
        return MobCategory.MONSTER;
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
        return isSpawning() || source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)
                || source.is(net.minecraft.world.damagesource.DamageTypes.WITHER)
                || source.getDirectEntity() instanceof AbstractArrow
                || source.getDirectEntity() instanceof WaterSpell
                || super.isInvulnerableTo(level, source);
    }

    @Override
    protected void handleAirSupply(final ServerLevel level, int air) {
    }

    @Override
    public double getFluidJumpThreshold() {
        return getBbHeight() - 0.2D;
    }

    @Override
    protected float getWaterSlowDown() {
        return 0.89F;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossInfo.addPlayer(player);
        this.bossInfo.setVisible(HBConfig.CONFIG.showScyllaBossBar());
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossInfo.removePlayer(player);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.HOSTILE_SPLASH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SoundEvents.ELDER_GUARDIAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ELDER_GUARDIAN_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 1.4F;
    }

    @Override
    public float getVoicePitch() {
        return 0.6F + random.nextFloat() * 0.2F;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putByte(KEY_STATE, this.getState());
        compound.putInt(KEY_SPAWN_TIME, spawnTime);
        compound.putInt(KEY_SWIRL_TIME, swirlTime);
        compound.putInt(KEY_THROW_TIME, throwTime);
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.setState(compound.getByteOr(KEY_STATE, (byte) 0));
        spawnTime0 = spawnTime = compound.getIntOr(KEY_SPAWN_TIME, 0);
        swirlTime0 = swirlTime = compound.getIntOr(KEY_SWIRL_TIME, 0);
        throwTime0 = throwTime = compound.getIntOr(KEY_THROW_TIME, 0);
    }

    @Override
    public void travel(final Vec3 vec) {
        if (isEffectiveAi() && isInWater() && !this.isEyeInFluid(FluidTags.WATER)) {
            moveRelative(-0.02F, vec);
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.9D));
        } else {
            super.travel(vec);
        }
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    public void setState(final byte state) {
        this.getEntityData().set(STATE, state);
        byte clientFlag = NONE_CLIENT;
        switch (state) {
            case NONE -> { }
            case SPAWNING -> {
                spawnTime = SPAWN_TIME;
                clientFlag = SPAWN_CLIENT;
            }
            case SWIRLING -> clientFlag = SWIRL_CLIENT;
            case THROWING -> clientFlag = THROW_CLIENT;
            default -> { }
        }
        if (!level().isClientSide()) {
            level().broadcastEntityEvent(this, clientFlag);
        }
    }

    public byte getState() {
        return this.getEntityData().get(STATE);
    }

    public boolean isNoneState() {
        return getState() == NONE;
    }

    public boolean isSpawning() {
        return getState() == SPAWNING;
    }

    public boolean isSwirling() {
        return getState() == SWIRLING;
    }

    public boolean isThrowing() {
        return getState() == THROWING;
    }

    public float getSpawnPercent(final float partialTick) {
        return 1.0F - Mth.lerp(partialTick, spawnTime0, spawnTime) / (float) SPAWN_TIME;
    }

    public float getSwirlPercent(final float partialTick) {
        return Mth.clamp(Mth.lerp(partialTick, swirlTime0, swirlTime) / 50.0F, 0.0F, 1.0F);
    }

    public float getThrowPercent(final float partialTick) {
        return Mth.lerp(partialTick, throwTime0, throwTime) / (float) THROW_TIME;
    }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case NONE_CLIENT -> setState(NONE);
            case SPAWN_CLIENT -> setState(SPAWNING);
            case SWIRL_CLIENT -> setState(SWIRLING);
            case THROW_CLIENT -> setState(THROWING);
            default -> super.handleEntityEvent(id);
        }
    }

    public List<Entity> getEntitiesInRange(final double range) {
        return level().getEntities(this, getBoundingBox().inflate(range, range / 2, range), CAN_TARGET);
    }

    public void bubbles(final double posX, final double posY, final double posZ, final double radius, final int count) {
        final double motion = 0.08D;
        for (int i = 0; i < count; i++) {
            level().addParticle(ParticleTypes.BUBBLE,
                    posX + (level().getRandom().nextDouble() - 0.5D) * radius,
                    posY,
                    posZ + (level().getRandom().nextDouble() - 0.5D) * radius,
                    (level().getRandom().nextDouble() - 0.5D) * motion,
                    0.5D,
                    (level().getRandom().nextDouble() - 0.5D) * motion);
        }
    }

    private static class CharybdisSwirlGoal extends SwirlGoal {
        private final Charybdis entity;

        public CharybdisSwirlGoal(final Charybdis entity, final int duration, final int cooldown, final double range) {
            super(entity, duration, cooldown, range, 0.12F, true, e ->
                    !(e.getType() == HBRegistry.EntityReg.WHIRL.get()
                            || e.getType() == HBRegistry.EntityReg.CHARYBDIS.get()
                            || e.getType() == HBRegistry.EntityReg.SCYLLA.get()));
            this.entity = entity;
        }

        @Override
        public boolean canUse() {
            return super.canUse() && (entity.isNoneState() || entity.isSwirling());
        }

        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse() && entity.isSwirling();
        }

        @Override
        public void start() {
            super.start();
            entity.setState(SWIRLING);
        }

        @Override
        public void tick() {
            super.tick();
            final float attack = (float) entity.getAttribute(Attributes.ATTACK_DAMAGE).getValue() * 0.25F;
            for (Entity e : trackedEntities) {
                if (e instanceof LivingEntity livingEntity) {
                    livingEntity.addEffect(new MobEffectInstance(HBRegistry.MobEffectReg.SLOW_SWIM, 10, 0));
                    if (livingEntity.hurtTime == 0 && livingEntity.tickCount % 20 == 0) {
                        livingEntity.hurt(entity.damageSources().mobAttack(entity), attack);
                    }
                }
            }
        }

        @Override
        public void stop() {
            super.stop();
            entity.setState(NONE);
        }

        @Override
        protected void onCollideWith(Entity e) {
            final float attack = (float) entity.getAttribute(Attributes.ATTACK_DAMAGE).getValue();
            if (e.hurtOrSimulate(entity.damageSources().mobAttack(entity), attack)) {
                entity.heal(Math.abs(attack * 0.25F));
            }
        }
    }

    class ThrowGoal extends Goal {

        protected final int duration;
        protected final int cooldown;
        protected final double range;

        protected List<Entity> trackedEntities = new ArrayList<>();
        protected int progressTime;
        protected int cooldownTime;

        public ThrowGoal(final int duration, final int cooldown, final double range) {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
            this.duration = duration;
            this.cooldown = cooldown;
            this.range = range;
            this.cooldownTime = 50;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public boolean canUse() {
            if (cooldownTime > 0) {
                cooldownTime--;
            } else if (Charybdis.this.isNoneState() || Charybdis.this.isThrowing()) {
                trackedEntities = Charybdis.this.getEntitiesInRange(range);
                return !trackedEntities.isEmpty();
            }
            return false;
        }

        @Override
        public void start() {
            Charybdis.this.setState(THROWING);
            Charybdis.this.throwTime = 1;
            progressTime = 1;
        }

        @Override
        public boolean canContinueToUse() {
            return progressTime > 0 && Charybdis.this.isThrowing();
        }

        @Override
        public void tick() {
            if (progressTime++ >= duration) {
                final double widthSq = Charybdis.this.getBbWidth() * Charybdis.this.getBbWidth();
                trackedEntities = Charybdis.this.getEntitiesInRange(range);
                for (final Entity target : trackedEntities) {
                    double dx = Charybdis.this.getX() - target.position().x;
                    double dz = Charybdis.this.getZ() - target.position().z;
                    final double horizDisSq = dx * dx + dz * dz;
                    if (horizDisSq > widthSq) {
                        final double motion = 1.08D + 0.31D * (1.0D - (horizDisSq / (range * range)));
                        target.push(0, motion, 0);
                        target.syncVelocity = true;
                        if (target instanceof Boat || !target.getPassengers().isEmpty()) {
                            target.hurt(Charybdis.this.damageSources().mobAttack(Charybdis.this), 6.0F);
                        }
                    }
                }
                stop();
            }
        }

        @Override
        public void stop() {
            Charybdis.this.setState(NONE);
            Charybdis.this.throwTime = 0;
            progressTime = 0;
            cooldownTime = cooldown;
            trackedEntities.clear();
        }
    }
}

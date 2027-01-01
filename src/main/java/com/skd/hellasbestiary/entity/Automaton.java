package com.skd.hellasbestiary.entity;

import net.minecraft.core.particles.SpellParticleOption;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.ai.CooldownMeleeAttackGoal;
import com.skd.hellasbestiary.entity.ai.CooldownRangedAttackGoal;
import com.skd.hellasbestiary.entity.util.HasCustomCooldown;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;

public class Automaton extends AbstractGolem implements RangedAttackMob, HasCustomCooldown {
    protected static final TagKey<Item> BRONZE_INGOT = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "ingots/bronze"));
    protected static final TagKey<EntityType<?>> BOSSES = TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("c", "bosses"));

    protected static final EntityDataAccessor<Byte> STATE = SynchedEntityData.defineId(Automaton.class, EntityDataSerializers.BYTE);
    protected static final String KEY_STATE = "AutomatonState";
    protected static final String KEY_SPAWN = "SpawnTime";
    protected static final String KEY_SHOOT = "ShootTime";

    protected static final byte NONE = (byte) 0;
    protected static final byte SPAWNING = (byte) 1;
    protected static final byte SHOOT = (byte) 2;

    protected static final byte SPAWN_EVENT = 8;
    protected static final byte SHOOT_EVENT = 9;
    protected static final byte ATTACK_EVENT = 10;

    protected int spawnTime0;
    protected int spawnTime;
    protected int shootTime;
    protected float shootAngle0;
    protected float shootAngle;
    protected int attackCooldown;
    protected static final int MAX_ATTACK_TIMER = 10;
    protected int attackTimer;
    protected int crackiness;

    public Automaton(final EntityType<? extends Automaton> type, final Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 160.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.20D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 9.5D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.35D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.STEP_HEIGHT, 0.7D)
                .add(Attributes.TEMPT_RANGE, 10.0D);
    }

    public static Automaton spawnAutomaton(final Level level, final BlockPos pos, final float yaw) {
        Automaton entity = HBRegistry.EntityReg.AUTOMATON.get().create(level, EntitySpawnReason.TRIGGERED);
        if (entity == null) {
            return null;
        }
        entity.snapTo(pos.getX() + 0.5D, pos.getY() + 0.1D, pos.getZ() + 0.5D, yaw, 0.0F);
        entity.yBodyRot = yaw;
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.addFreshEntityWithPassengers(entity);
            entity.setSpawning(true);
            entity.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(pos), EntitySpawnReason.MOB_SUMMONED, null);
            for (ServerPlayer player : serverLevel.getEntitiesOfClass(ServerPlayer.class, entity.getBoundingBox().inflate(15.0D))) {
                CriteriaTriggers.SUMMONED_ENTITY.trigger(player, entity);
            }
        } else {
            entity.setSpawning(true);
            level.addFreshEntity(entity);
        }
        return entity;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, NONE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new Automaton.SpawningGoal());
        this.goalSelector.addGoal(3, new Automaton.AutomatonRangedAttackGoal(4, 25.0F, getRangedAttackCooldown()));
        this.goalSelector.addGoal(4, new CooldownMeleeAttackGoal<>(this, 1.0D, false, getMeleeAttackCooldown()));
        this.goalSelector.addGoal(5, new TemptGoal(this, 1.1D, stack -> stack.is(BRONZE_INGOT), false));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        registerAutomatonGoals();
    }

    protected void registerAutomatonGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, false, false,
                (e, level) -> e instanceof Enemy && e.canUsePortal(false) && !e.typeHolder().is(BOSSES)));
    }

    protected int getRangedAttackCooldown() {
        return 188;
    }

    protected int getMeleeAttackCooldown() {
        return 0;
    }

    protected double getBonusAttackKnockback() {
        return 0.45D;
    }

    protected int getMaxSpawnTime() {
        return 70;
    }

    protected int getMaxShootTime() {
        return 16;
    }

    public float getMaxShootingAngle() {
        return -1.4708F;
    }

    protected boolean isHealItem(final ItemStack itemStack) {
        return itemStack.is(BRONZE_INGOT);
    }

    @Override
    public void travel(final Vec3 vec) {
        Vec3 travelVec = vec;
        if (!this.isInWater() && this.level().isRainingAt(this.blockPosition())) {
            travelVec = vec.multiply(0.9D, 1.0D, 0.9D);
        }
        super.travel(travelVec);
    }

    @Override
    public boolean canAttack(LivingEntity entity) {
        if (this.getType() == HBRegistry.EntityReg.AUTOMATON.get() && entity instanceof Player) {
            return false;
        }
        return super.canAttack(entity);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        this.crackiness = Mth.floor(this.getHealth() / this.getMaxHealth() * 4.0D);
        tickCustomCooldown();

        this.spawnTime0 = this.spawnTime;
        if (isSpawning() || this.spawnTime > 0) {
            if (--this.spawnTime <= 0) {
                setSpawning(false);
            }
        }

        if (this.attackTimer > 0 && ++this.attackTimer >= MAX_ATTACK_TIMER) {
            this.attackTimer = 0;
        }

        this.shootAngle0 = this.shootAngle;
        if (isShooting() || this.shootTime > 0) {
            this.shootAngle = Math.min(1.0F, this.shootAngle + 0.08F);
            if (this.shootTime++ >= getMaxShootTime()) {
                setShooting(false);
                this.shootTime = 0;
            }
        } else {
            this.shootAngle = Math.max(0.0F, this.shootAngle - 0.08F);
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide() && this.getDeltaMovement().horizontalDistanceSqr() > (double) 2.5000003E-7F && this.random.nextInt(3) == 0) {
            int i = Mth.floor(this.getX());
            int j = Mth.floor(this.getY() - (double) 0.2F);
            int k = Mth.floor(this.getZ());
            BlockPos pos = new BlockPos(i, j, k);
            BlockState blockstate = this.level().getBlockState(pos);
            if (!this.level().isEmptyBlock(pos)) {
                final BlockParticleOption data = new BlockParticleOption(ParticleTypes.BLOCK, blockstate);
                final double radius = this.getBbWidth() * 0.8F;
                final double motion = 4.0D;
                this.level().addParticle(data,
                        this.getX() + (this.random.nextDouble() - 0.5D) * radius * 2,
                        this.getY() + 0.1D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * radius * 2,
                        motion * (this.random.nextDouble() - 0.5D), 0.45D, (this.random.nextDouble() - 0.5D) * motion);
            }
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (this.getHealth() < this.getMaxHealth() && isHealItem(itemstack)) {
            if (!this.level().isClientSide()) {
                this.heal(this.getMaxHealth() * 0.5F);
                if (!player.isCreative()) {
                    itemstack.shrink(1);
                }
                this.playSound(SoundEvents.IRON_GOLEM_REPAIR, 1.0F, 1.0F);
                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(SpellParticleOption.create(ParticleTypes.INSTANT_EFFECT, -1, 1.0F), this.getX(), this.getEyeY(), this.getZ(), 8, 0.5D, 0.5D, 0.5D, 0.5D);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity entityIn) {
        if (super.doHurtTarget(level, entityIn)) {
            final double knockbackFactor = getBonusAttackKnockback();
            final Vec3 myPos = this.position();
            final Vec3 ePos = entityIn.position();
            final double dX = Math.signum(ePos.x - myPos.x) * knockbackFactor;
            final double dZ = Math.signum(ePos.z - myPos.z) * knockbackFactor;
            entityIn.push(dX, knockbackFactor / 2.0D, dZ);
            entityIn.syncVelocity = true;
            this.attackTimer = 1;
            this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 0.6F + random.nextFloat() * 0.2F);
            this.level().broadcastEntityEvent(this, ATTACK_EVENT);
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
    protected int decreaseAirSupply(int air) {
        return air;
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
        return isSpawning() || source == this.damageSources().drown() || source == this.damageSources().inWall()
                || source == this.damageSources().wither() || super.isInvulnerableTo(level, source);
    }

    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float amount) {
        float hurtAmount = amount;
        if (source.getDirectEntity() instanceof AbstractArrow) {
            hurtAmount = amount * 0.1F;
        }
        return super.hurtServer(level, source, hurtAmount);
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
    public float getVoicePitch() {
        return 0.6F + random.nextFloat() * 0.25F;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putByte(KEY_STATE, this.getState());
        compound.putInt(KEY_SPAWN, this.spawnTime);
        compound.putInt(KEY_SHOOT, this.shootTime);
        saveCustomCooldown(compound);
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.setState(compound.getByteOr(KEY_STATE, (byte) 0));
        this.spawnTime = compound.getIntOr(KEY_SPAWN, 0);
        this.shootTime = compound.getIntOr(KEY_SHOOT, 0);
        readCustomCooldown(compound);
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
        return this.spawnTime > 0 || getState() == SPAWNING;
    }

    public void setShooting(final boolean shoot) {
        setState(shoot ? SHOOT : NONE);
    }

    public boolean isShooting() {
        return getState() == SHOOT;
    }

    public void setSpawning(final boolean spawning) {
        this.spawnTime = spawning ? getMaxSpawnTime() : 0;
        setState(spawning ? SPAWNING : NONE);
        if (spawning && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, SPAWN_EVENT);
        }
    }

    public int getCrackiness() {
        return this.crackiness;
    }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case SPAWN_EVENT:
                setSpawning(true);
                break;
            case SHOOT_EVENT:
                this.shootTime = 1;
                this.playSound(SoundEvents.STONE_PRESSURE_PLATE_CLICK_ON, 1.1F, 1.0F);
                break;
            case ATTACK_EVENT:
                this.attackTimer = 1;
                this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 0.6F + random.nextFloat() * 0.2F);
                break;
            default:
                super.handleEntityEvent(id);
                break;
        }
    }

    public float getSpawnPercent(final float partialTick) {
        if (getMaxSpawnTime() <= 0) return 1.0F;
        return 1.0F - Mth.lerp(partialTick, this.spawnTime0, this.spawnTime) / (float) getMaxSpawnTime();
    }

    public float getShootAnglePercent(final float partialTick) {
        return Mth.lerp(partialTick, this.shootAngle0, this.shootAngle);
    }

    public int getAttackTimer() {
        return this.attackTimer;
    }

    public float getAttackPercent(final float partialTick) {
        if (this.attackTimer <= 0) {
            return 0.0F;
        }
        return Mth.lerp(partialTick, this.attackTimer - 1, this.attackTimer) / (float) MAX_ATTACK_TIMER;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        if (this.level().isClientSide() || !this.isShooting() || this.shootTime < (getMaxShootTime() / 4)) {
            return;
        }
        ItemStack itemstack = new ItemStack(Items.ARROW);
        AbstractArrow arrow = ProjectileUtil.getMobArrow(this, itemstack, distanceFactor, Items.BOW.getDefaultInstance());
        arrow.setPos(this.getX() - (this.getBbWidth()) * 0.85D * Mth.sin(this.yBodyRot * 0.017453292F + 1.0F), this.getEyeY() - 0.74D, this.getZ() + (this.getBbWidth()) * 0.85D * Mth.cos(this.yBodyRot * 0.017453292F + 1.0F));
        double dx = target.getX() - arrow.getX();
        double dy = target.getY(0.67D) - arrow.getY();
        double dz = target.getZ() - arrow.getZ();
        double dis = Math.sqrt(dx * dx + dz * dz);
        arrow.shoot(dx, dy + dis * (double) 0.2F, dz, 1.6F, (float) (14 - this.level().getDifficulty().getId() * 4));
        arrow.setBaseDamage(1.0D + this.level().getDifficulty().getId() * 0.25D);
        arrow.setOwner(this);
        this.playSound(SoundEvents.ARROW_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.level().addFreshEntity(arrow);
    }

    @Override
    public void setCustomCooldown(int cooldown) {
        this.attackCooldown = cooldown;
    }

    @Override
    public int getCustomCooldown() {
        return this.attackCooldown;
    }

    class SpawningGoal extends Goal {

        public SpawningGoal() {
            setFlags(EnumSet.allOf(Goal.Flag.class));
        }

        @Override
        public boolean canUse() {
            return Automaton.this.isSpawning();
        }

        @Override
        public void tick() {
            Automaton.this.getNavigation().stop();
            Automaton.this.getLookControl().setLookAt(Automaton.this.getX(), Automaton.this.getY(), Automaton.this.getZ());
            Automaton.this.setRot(0, 0);
            Automaton.this.setTarget(null);
        }
    }

    class AutomatonRangedAttackGoal extends CooldownRangedAttackGoal<Automaton> {

        public AutomatonRangedAttackGoal(int interval, float attackDistance, int cooldown) {
            super(Automaton.this, interval, attackDistance, cooldown);
        }

        @Override
        public boolean canUse() {
            return Automaton.this.isNoneState() && super.canUse();
        }

        @Override
        public void start() {
            super.start();
            Automaton.this.setShooting(true);
            Automaton.this.level().broadcastEntityEvent(Automaton.this, SHOOT_EVENT);
            Automaton.this.shootTime = 1;
        }

        @Override
        public boolean canContinueToUse() {
            return Automaton.this.shootTime > 0 && Automaton.this.isShooting();
        }

        @Override
        public void stop() {
            Automaton.this.setState(NONE);
            Automaton.this.shootTime = 0;
            super.stop();
        }
    }
}

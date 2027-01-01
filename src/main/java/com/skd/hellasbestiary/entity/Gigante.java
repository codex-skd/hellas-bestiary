package com.skd.hellasbestiary.entity;

import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.ai.MoveToStructureGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class Gigante extends PathfinderMob implements NeutralMob {
    private static final int ATTACK_COOLDOWN = 32;
    private int attackCooldown;
    private static final UniformInt ANGER_RANGE = TimeUtil.rangeOfSeconds(20, 39);
    private long angerEndTime;
    @Nullable
    private EntityReference<LivingEntity> angerTarget;

    public Gigante(final EntityType<? extends Gigante> type, final Level level) {
        super(type, level);
        this.xpReward = 10;
        this.setPathfindingMalus(PathType.WATER, -1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ATTACK_DAMAGE, 5.5D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5D * 0.65D)
                .add(Attributes.ARMOR, 5.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(3, new GiganteAttackGoal(1.0D, false));
        if (HBConfig.CONFIG.GIGANTE_SEEK_CAMP.get()) {
            this.goalSelector.addGoal(4, new MoveToStructureGoal(this, 1.0D, 6, 15, 10,
                    Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "gigante_camp"),
                    (mob, x, y, z) -> DefaultRandomPos.getPos(mob, 10, 7)));
        }
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(3, new ResetUniversalAngerTargetGoal<>(this, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        attackCooldown = Math.max(attackCooldown - 1, 0);
        if (level().isClientSide() && this.getDeltaMovement().horizontalDistanceSqr() > 2.5000003E-7F && this.random.nextInt(5) == 0) {
            int i = Mth.floor(this.getX());
            int j = Mth.floor(this.getY() - 0.2F);
            int k = Mth.floor(this.getZ());
            BlockPos pos = new BlockPos(i, j, k);
            BlockState blockstate = this.level().getBlockState(pos);
            if (!blockstate.isAir()) {
                this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, blockstate, pos),
                        this.getX() + ((double) this.random.nextFloat() - 0.5D) * (double) this.getBbWidth(),
                        this.getY() + 0.1D,
                        this.getZ() + ((double) this.random.nextFloat() - 0.5D) * (double) this.getBbWidth(),
                        4.0D * ((double) this.random.nextFloat() - 0.5D), 0.5D, ((double) this.random.nextFloat() - 0.5D) * 4.0D);
            }
        }
        if (!this.level().isClientSide()) {
            this.updatePersistentAnger((ServerLevel) this.level(), true);
        }
    }

    @Override
    protected float getJumpPower() {
        return 1.2F * super.getJumpPower();
    }

    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity entityIn) {
        if (super.doHurtTarget(level, entityIn)) {
            final double knockbackFactor = 0.2D;
            final Vec3 myPos = this.position();
            final Vec3 ePos = entityIn.position();
            final double dX = Math.signum(ePos.x - myPos.x) * knockbackFactor;
            final double dZ = Math.signum(ePos.z - myPos.z) * knockbackFactor;
            entityIn.push(dX, knockbackFactor / 2.0D, dZ);
            entityIn.syncVelocity = true;
            return true;
        }
        return false;
    }

    @Override
    protected void dropEquipment(final ServerLevel level) {
        ItemStack mainhand = this.getMainHandItem();
        if (mainhand.isDamageableItem()) {
            int damage = Mth.floor((0.30F + 0.20F * random.nextFloat()) * mainhand.getMaxDamage());
            mainhand.setDamageValue(damage);
        }
        super.dropEquipment(level);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        if (random.nextBoolean()) {
            Item club = random.nextBoolean() ? HBRegistry.ItemReg.STONE_CLUB.get() : HBRegistry.ItemReg.WOODEN_CLUB.get();
            ItemStack itemStack = new ItemStack(club);
            this.setItemInHand(InteractionHand.MAIN_HAND, itemStack);
            this.setDropChance(EquipmentSlot.MAINHAND, 0.165F);
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason mobType,
                                        @Nullable SpawnGroupData spawnDataIn) {
        populateDefaultEquipmentSlots(getRandom(), difficulty);
        return super.finalizeSpawn(level, difficulty, mobType, spawnDataIn);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.8F;
    }

    @Override
    public float getVoicePitch() {
        return 0.12F;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        this.addPersistentAngerSaveData(compound);
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.readPersistentAngerSaveData(this.level(), compound);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(Entity entityIn) {
        if (this.isPushable()) {
            super.push(entityIn);
        }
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
    @Nullable
    public EntityReference<LivingEntity> getPersistentAngerTarget() {
        return this.angerTarget;
    }

    public void setAttackCooldown() {
        attackCooldown = ATTACK_COOLDOWN;
    }

    public boolean hasNoCooldown() {
        return attackCooldown <= 0;
    }

    class GiganteAttackGoal extends MeleeAttackGoal {

        public GiganteAttackGoal(double speedIn, boolean useLongMemory) {
            super(Gigante.this, speedIn, useLongMemory);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity enemy) {
            if (Gigante.this.hasNoCooldown()) {
                if (this.canPerformAttack(enemy)) {
                    super.checkAndPerformAttack(enemy);
                }
            }
        }

        @Override
        protected boolean canPerformAttack(LivingEntity entity) {
            return this.mob.isWithinMeleeAttackRange(entity);
        }

        @Override
        protected void resetAttackCooldown() {
            super.resetAttackCooldown();
            Gigante.this.setAttackCooldown();
        }
    }
}

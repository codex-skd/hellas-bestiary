package com.skd.hellasbestiary.entity.boss;

import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.Cerastes;
import com.skd.hellasbestiary.entity.ai.MoveToStructureGoal;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

import javax.annotation.Nullable;

public class Hydra extends Monster {

    private static final EntityDataAccessor<Byte> HEADS = SynchedEntityData.defineId(Hydra.class, EntityDataSerializers.BYTE);
    private static final String KEY_HEADS = "Heads";

    public static final int MAX_HEADS = 11;

    private final ServerBossEvent bossInfo = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);

    public Hydra(final EntityType<? extends Hydra> type, final Level worldIn) {
        super(type, worldIn);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 200.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.66D)
                .add(Attributes.ARMOR, 14.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.STEP_HEIGHT, 1.2D);
    }

    public static Hydra spawnHydra(final ServerLevel level, final Cerastes cerastes) {
        Hydra entity = HBRegistry.EntityReg.HYDRA.get().create(level, EntitySpawnReason.TRIGGERED);
        if (entity == null) {
            return null;
        }
        entity.copyPosition(cerastes);
        entity.yBodyRot = cerastes.yBodyRot;
        if (cerastes.hasCustomName()) {
            entity.setCustomName(cerastes.getCustomName());
            entity.setCustomNameVisible(cerastes.isCustomNameVisible());
        }
        entity.setPersistenceRequired();
        entity.setPortalCooldown();
        level.addFreshEntity(entity);
        entity.finalizeSpawn(level, level.getCurrentDifficultyAt(cerastes.blockPosition()), EntitySpawnReason.CONVERSION, null);
        cerastes.discard();
        entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60));
        entity.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60));
        entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60));
        entity.playSound(SoundEvents.WITHER_SPAWN, 1.2F, 1.0F);
        return entity;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HEADS, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new Hydra.MoveToTargetGoal(this, 1.0D, false));
        this.goalSelector.addGoal(4, new MoveToStructureGoal(this, 1.0D, 4, 8, 4,
                Identifier.fromNamespaceAndPath("hellas_bestiary", "hydra_lair"),
                (mob, x, y, z) -> DefaultRandomPos.getPosTowards(mob, 10, 7, Vec3.atBottomCenterOf(new net.minecraft.core.BlockPos(x, y, z)), Math.PI / 2.0D)));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8D) {
            @Override
            public boolean canUse() {
                return Hydra.this.random.nextInt(400) == 0 && super.canUse();
            }
        });
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, false));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Animal.class, false, false));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false, false));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());

        if (!getPassengers().isEmpty() && !level().isClientSide()) {
            int charred = 0;
            for (final Entity entity : getPassengers()) {
                if (entity instanceof HydraHead head && head.isCharred()) {
                    charred++;
                }
            }
            if (charred == getHeads()) {
                DamageSource source = this.getLastDamageSource();
                this.hurt(source != null ? source : this.damageSources().starve(), getMaxHealth() * 2.0F);
                for (Entity e : this.getPassengers().stream().toList()) {
                    e.discard();
                }
            } else if (getHealth() < getMaxHealth() && random.nextFloat() < 0.125F) {
                heal(1.25F * (getHeads() - charred));
            }
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor worldIn, DifficultyInstance difficulty, EntitySpawnReason spawnType,
                                        @Nullable SpawnGroupData spawnDataIn) {
        SpawnGroupData data = super.finalizeSpawn(worldIn, difficulty, spawnType, spawnDataIn);
        int existingHeads = 0;
        for (final Entity entity : getPassengers()) {
            if (entity instanceof HydraHead) {
                existingHeads++;
            }
        }
        setHeads(existingHeads);
        if (existingHeads == 0) {
            addHead(0);
            addHead(1);
            addHead(2);
        }
        setBaby(false);
        return data;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance potioneffectIn) {
        if (potioneffectIn.is(MobEffects.POISON)) {
            MobEffectEvent.Applicable event = new MobEffectEvent.Applicable(this, potioneffectIn, null);
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
            return event.getResult() == MobEffectEvent.Applicable.Result.APPLY;
        }
        return super.canBeAffected(potioneffectIn);
    }

    @Override
    public boolean requiresCustomPersistence() {
        return this.getHeads() != 3 || super.requiresCustomPersistence();
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossInfo.addPlayer(player);
        if (this.hasCustomName()) {
            bossInfo.setName(this.getCustomName());
        }
        bossInfo.setVisible(HBConfig.CONFIG.showNemeanLionBossBar());
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossInfo.removePlayer(player);
    }

    public int getHeads() {
        return this.getEntityData().get(HEADS);
    }

    public void setHeads(final int heads) {
        this.getEntityData().set(HEADS, (byte) heads);
    }

    public HydraHead addHead(final int id) {
        if (!level().isClientSide() && level() instanceof ServerLevel serverLevel) {
            HydraHead head = HBRegistry.EntityReg.HYDRA_HEAD.get().create(serverLevel, EntitySpawnReason.TRIGGERED);
            if (head == null) {
                return null;
            }
            head.snapTo(getX(), getY(), getZ(), 0, 0);
            head.setPartId(id);
            boolean mounted;
            if (this.isAddedToLevel()) {
                serverLevel.addFreshEntity(head);
                mounted = head.startRiding(this);
            } else {
                mounted = head.startRiding(this, false, false);
            }
            if (mounted) {
                setHeads(getHeads() + 1);
            } else {
                head.discard();
            }
            return head;
        }
        return null;
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        setHeads(Math.max(0, getHeads() - 1));
    }

    @Override
    public void ejectPassengers() {
        super.ejectPassengers();
        setHeads(0);
    }

    @Override
    public void remove(RemovalReason reason) {
        for (final Entity e : getPassengers().stream().toList()) {
            if (e.getType() == HBRegistry.EntityReg.HYDRA_HEAD.get()) {
                e.remove(reason);
            }
        }
        super.remove(reason);
    }

    @Override
    protected boolean canRide(Entity entity) {
        return false;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < MAX_HEADS;
    }

    public void updatePassenger(Entity passenger, int id, Entity.MoveFunction callback) {
        if (this.hasPassenger(passenger)) {
            int headsPerRow = MAX_HEADS / 2;
            int row = id / headsPerRow;
            double heads = getHeads();
            double radius = 0.08D + 0.3D * getBbWidth() + 0.35D * row;
            double index = ((double) (id % headsPerRow)) - 0.92D * getBbWidth();
            double angleOff = Math.toRadians(this.getYRot() + (heads / headsPerRow) * 6.0F) + Math.PI / 2.0D;
            double dx = this.getX() + radius * Math.cos(index / Math.PI + angleOff);
            double dy = this.getY() + 0.32D;
            double dz = this.getZ() + radius * Math.sin(index / Math.PI + angleOff);
            callback.accept(passenger, dx, dy, dz);
        }
    }

    protected double getPassengersRidingOffset() {
        return 0.32D;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLAZE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SoundEvents.GENERIC_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GENERIC_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 1.2F;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putByte(KEY_HEADS, (byte) getHeads());
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        setHeads(compound.getByteOr(KEY_HEADS, (byte) 0));
    }

    class MoveToTargetGoal extends MeleeAttackGoal {

        public MoveToTargetGoal(net.minecraft.world.entity.PathfinderMob creature, double speedIn, boolean useLongMemoryIn) {
            super(creature, speedIn, useLongMemoryIn);
        }

        @Override
        protected void checkAndPerformAttack(net.minecraft.world.entity.LivingEntity enemy) {
            if (this.canPerformAttack(enemy)) {
                this.resetAttackCooldown();
                Hydra.this.setLastHurtMob(enemy);
            }
        }
    }
}

package com.skd.hellasbestiary.entity.boss;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.entity.ai.CooldownMeleeAttackGoal;
import com.skd.hellasbestiary.entity.ai.MoveToStructureGoal;
import com.skd.hellasbestiary.entity.util.HasCustomCooldown;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class NemeanLion extends Monster implements HasCustomCooldown {

    private static final TagKey<EntityType<?>> BOSSES = TagKey.create(Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath("forge", "bosses"));

    private static final EntityDataAccessor<Byte> STATE = SynchedEntityData.defineId(NemeanLion.class, EntityDataSerializers.BYTE);
    private static final String KEY_STATE = "NemeanState";
    private static final String KEY_ATTACK_TIME = "AttackTime";
    private static final String KEY_SITTING_TIME = "SittingTime";

    private static final byte NONE = (byte) 0;
    private static final byte SPAWNING = (byte) 1;
    private static final byte ROARING = (byte) 2;
    private static final byte ATTACKING = (byte) 3;
    private static final byte SITTING = (byte) 4;

    private static final byte SITTING_START_EVENT = 8;
    private static final byte SITTING_END_EVENT = 9;

    private final ServerBossEvent bossInfo = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
    private static final int ATTACK_COOLDOWN = 45;
    private int attackCooldown;

    private static final int MAX_ATTACK_TIME = 6;
    private int attackTime0;
    private int attackTime;

    private static final int MAX_SITTING_TIME = 10;
    private int sittingTime0;
    private int sittingTime;

    public NemeanLion(final EntityType<? extends NemeanLion> type, final Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.92D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ARMOR, 5.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.2D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, NONE);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new NemeanLion.RunAroundLikeCrazyGoal(1.0D));
        this.goalSelector.addGoal(2, new NemeanLion.SitGoal());
        this.goalSelector.addGoal(3, new NemeanLion.NemeanLionAttackGoal(1.15D, true, ATTACK_COOLDOWN));
        this.goalSelector.addGoal(4, new MoveToStructureGoal(this, 1.0D, 3, 8, 4,
                Identifier.fromNamespaceAndPath("hellas_bestiary", "lion_den"),
                (mob, x, y, z) -> DefaultRandomPos.getPosTowards(mob, 10, 7, Vec3.atBottomCenterOf(new net.minecraft.core.BlockPos(x, y, z)), Math.PI / 2.0D)));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.86D) {
            @Override
            public boolean canUse() {
                return !NemeanLion.this.isSitting() && NemeanLion.this.random.nextInt(400) == 0 && super.canUse();
            }
        });
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false, (e, level) -> !NemeanLion.this.isVehicle()));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Animal.class, 10, false, false,
                (e, level) -> !e.typeHolder().is(BOSSES) && !e.isInWater() && !NemeanLion.this.isVehicle()));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, 10, false, false, (e, level) -> !NemeanLion.this.isVehicle()));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
        tickCustomCooldown();

        attackTime0 = attackTime;
        if (this.isAttacking()) {
            if (attackTime++ >= MAX_ATTACK_TIME) {
                this.setAttacking(false);
            }
        } else {
            attackTime = Math.max(0, attackTime - 1);
        }

        boolean sitting = isSitting();
        sittingTime0 = sittingTime;
        if (sitting) {
            sittingTime = Math.min(sittingTime + 1, MAX_SITTING_TIME);
        } else {
            sittingTime = Math.max(sittingTime - 1, 0);
        }

        if (!this.level().isClientSide()) {
            if (sitting && (this.isAggressive() || this.getTarget() != null || !getPassengers().isEmpty())) {
                setSitting(false);
            } else if (random.nextFloat() < 0.0009F) {
                setSitting(!sitting);
            }
        }

        if (isVehicle() && getPassengers().get(0) instanceof Player player) {
            this.setRot(player.getYRot(), player.getXRot() * 0.5F);
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
            if (this.hurtTime == 0 && !level().isClientSide()) {
                this.hurt(this.damageSources().playerAttack(player), 1.0F + random.nextFloat());
                if (this.getEffect(MobEffects.REGENERATION) != null) {
                    this.removeEffect(MobEffects.REGENERATION);
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity entity) {
        if (super.doHurtTarget(level, entity)) {
            setAttacking(true);
            return true;
        }
        return false;
    }

    @Override
    protected void actuallyHurt(final ServerLevel level, final DamageSource source, final float amountIn) {
        float damageAmount = amountIn;
        if (!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_EFFECTS) && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR) && !source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)) {
            damageAmount = Math.min(2.0F, amountIn);
        }
        if (!this.level().isClientSide() && this.isSitting()) {
            this.setSitting(false);
        }
        super.actuallyHurt(level, source, damageAmount);
    }

    @Override
    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource source) {
        return source == this.damageSources().inWall() || source == this.damageSources().wither()
                || source == this.damageSources().cactus() || source == this.damageSources().sweetBerryBush()
                || source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE) || super.isInvulnerableTo(level, source);
    }

    @Override
    protected void doPush(final Entity entityIn) {
        if (entityIn instanceof LivingEntity && !this.level().isClientSide() && this.isSitting()) {
            this.setSitting(false);
        }
        super.doPush(entityIn);
    }

    @Override
    public boolean onClimbable() {
        return false;
    }

    protected double getPassengersRidingOffset() {
        return 0.805D;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.isVehicle() && !player.isSecondaryUseActive()) {
            if (!this.level().isClientSide() && this.canAddPassenger(player)) {
                player.startRiding(this);
                if (isSitting()) {
                    setSitting(false);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return false;
    }

    @Override
    protected boolean canRide(Entity entityIn) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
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

    public byte getNemeanState() {
        return this.getEntityData().get(STATE);
    }

    public void setNemeanState(final byte state) {
        this.getEntityData().set(STATE, state);
    }

    public boolean isNoneState() {
        return getNemeanState() == NONE;
    }

    public boolean isAttacking() {
        return getNemeanState() == ATTACKING;
    }

    public void setAttacking(boolean attacking) {
        if (attacking) {
            setNemeanState(ATTACKING);
        } else {
            setNemeanState(NONE);
        }
    }

    public boolean isSitting() {
        return getNemeanState() == SITTING;
    }

    public void setSitting(final boolean sitting) {
        if (sitting) {
            setNemeanState(SITTING);
            this.level().broadcastEntityEvent(this, SITTING_START_EVENT);
        } else {
            setNemeanState(NONE);
            this.level().broadcastEntityEvent(this, SITTING_END_EVENT);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case SITTING_START_EVENT -> setSitting(true);
            case SITTING_END_EVENT -> setSitting(false);
            default -> super.handleEntityEvent(id);
        }
    }

    public float getAttackPercent(final float partialTick) {
        return Mth.lerp(partialTick, attackTime0, attackTime) / (float) MAX_ATTACK_TIME;
    }

    public float getSittingPercent(final float partialTick) {
        return Mth.lerp(partialTick, sittingTime0, sittingTime) / (float) MAX_SITTING_TIME;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putByte(KEY_STATE, this.getNemeanState());
        compound.putInt(KEY_ATTACK_TIME, this.attackTime);
        compound.putInt(KEY_SITTING_TIME, this.sittingTime);
        saveCustomCooldown(compound);
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.setNemeanState(compound.getByteOr(KEY_STATE, (byte) 0));
        this.attackTime = compound.getIntOr(KEY_ATTACK_TIME, 0);
        this.sittingTime = compound.getIntOr(KEY_SITTING_TIME, 0);
        readCustomCooldown(compound);
    }

    @Override
    public void setCustomCooldown(int cooldown) {
        attackCooldown = cooldown;
    }

    @Override
    public int getCustomCooldown() {
        return attackCooldown;
    }

    class SitGoal extends Goal {

        public SitGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public boolean canUse() {
            return NemeanLion.this.isSitting();
        }

        @Override
        public void start() {
            super.start();
            NemeanLion.this.setPose(Pose.CROUCHING);
        }

        @Override
        public void tick() {
            NemeanLion.this.getNavigation().stop();
        }

        @Override
        public void stop() {
            super.stop();
            if (NemeanLion.this.getPose() == Pose.CROUCHING) {
                NemeanLion.this.setPose(Pose.STANDING);
            }
        }
    }

    class NemeanLionAttackGoal extends CooldownMeleeAttackGoal<NemeanLion> {

        public NemeanLionAttackGoal(double speedIn, boolean useLongMemory, int cooldown) {
            super(NemeanLion.this, speedIn, useLongMemory, cooldown);
        }

        @Override
        protected boolean canPerformAttack(LivingEntity attackTarget) {
            final double reachSqr = this.mob.getBbWidth() * this.mob.getBbWidth() + attackTarget.getBbWidth() + 1.0D;
            return this.isTimeToAttack() && this.mob.distanceToSqr(attackTarget) <= reachSqr
                    && this.mob.getSensing().hasLineOfSight(attackTarget);
        }
    }

    class RunAroundLikeCrazyGoal extends Goal {

        private final NemeanLion lion;
        private final double speed;
        private double targetX;
        private double targetY;
        private double targetZ;

        public RunAroundLikeCrazyGoal(double speedIn) {
            this.lion = NemeanLion.this;
            this.speed = speedIn;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public boolean canUse() {
            if (this.lion.isVehicle()) {
                Vec3 vector3d = DefaultRandomPos.getPos(this.lion, 5, 4);
                if (vector3d == null) {
                    return false;
                } else {
                    this.targetX = vector3d.x;
                    this.targetY = vector3d.y;
                    this.targetZ = vector3d.z;
                    return true;
                }
            } else {
                return false;
            }
        }

        @Override
        public void start() {
            this.lion.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, this.speed);
        }

        @Override
        public boolean canContinueToUse() {
            return !this.lion.getNavigation().isDone() && this.lion.isVehicle();
        }

        @Override
        public void tick() {
            if (this.lion.getRandom().nextInt(42) == 0 && !this.lion.getPassengers().isEmpty()) {
                Entity e = this.lion.getPassengers().get(0);
                this.lion.ejectPassengers();
                if (e instanceof LivingEntity passenger) {
                    passenger.knockback(random.nextDouble() * 2.0F - 0.5D, random.nextDouble() * 2.0D - 0.75D, random.nextDouble() * 2.0D - 0.5D, this.lion.damageSources().mobAttack(this.lion), 0.0F);
                    passenger.syncVelocity = true;
                }
            }
        }
    }
}

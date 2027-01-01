package com.skd.hellasbestiary.entity;

import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.ai.GoToWaterGoal;
import com.skd.hellasbestiary.entity.ai.MoveToStructureGoal;
import com.skd.hellasbestiary.entity.ai.TradeWithPlayerGoal;
import com.skd.hellasbestiary.entity.ai.TridentRangedAttackGoal;
import com.skd.hellasbestiary.entity.ai.WaterAnimalMoveControl;
import com.skd.hellasbestiary.entity.util.TradingMob;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;

public class Triton extends PathfinderMob implements RangedAttackMob, NeutralMob, TradingMob {

    protected static final EntityDataAccessor<Boolean> SLIM = SynchedEntityData.defineId(Triton.class, EntityDataSerializers.BOOLEAN);
    protected static final String KEY_SLIM = "Slim";
    protected static final TagKey<Item> TRITON_TRADE = ItemTags.create(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "triton_trade"));
    protected static final ResourceKey<LootTable> TRADE_LOOT_TABLE = ResourceKey.create(Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "gameplay/triton_trade"));
    private static final byte FINISH_TRADE_EVENT = 9;

    protected static final UniformInt ANGER_RANGE = TimeUtil.rangeOfSeconds(4, 10);
    private long angerEndTime;
    @Nullable private EntityReference<LivingEntity> angerTarget;

    protected EntityDimensions swimmingDimensions;
    @Nullable protected Component description;
    @Nullable protected Player tradingPlayer = null;

    public Triton(final EntityType<? extends Triton> type, final Level level) {
        super(type, level);
        this.moveControl = new WaterAnimalMoveControl(this);
        this.swimmingDimensions = EntityDimensions.scalable(0.48F, 0.48F);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.ARMOR, 1.0D)
                .add(Attributes.STEP_HEIGHT, 1.2D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SLIM, true);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new GoToWaterGoal(this, 1.0D, false));
        this.goalSelector.addGoal(2, new TridentRangedAttackGoal(this, 1.0D, 40, 10.0F));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.1D, false));
        this.goalSelector.addGoal(4, new AvoidEntityGoal<>(this, com.skd.hellasbestiary.entity.boss.Charybdis.class, 12.0F, 1.2D, 1.1D));
        this.goalSelector.addGoal(4, new AvoidEntityGoal<>(this, com.skd.hellasbestiary.entity.boss.Scylla.class, 12.0F, 1.2D, 1.1D));
        this.goalSelector.addGoal(5, new TradeWithPlayerGoal<>(this, 50 + random.nextInt(20)));
        this.goalSelector.addGoal(6, new FeedDolphinGoal(this, 0.9D, 180, 840, 500));
        if (HBConfig.CONFIG.TRITON_SEEK_OCEAN_VILLAGE.get()) {
            this.goalSelector.addGoal(6, new MoveToStructureGoal(this, 1.0D, 6, 4, 10,
                    Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "ocean_village"),
                    (mob, x, y, z) -> Vec3.atBottomCenterOf(new net.minecraft.core.BlockPos(x, y, z))));
        }
        this.goalSelector.addGoal(7, new RandomSwimmingGoal(this, 0.8D, 120));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 5.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Dolphin.class, 6.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Guardian.class, 6.0F));
        this.goalSelector.addGoal(11, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Drowned.class, false));
        this.targetSelector.addGoal(4, new ResetUniversalAngerTargetGoal<>(this, true));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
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
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return (pose == Pose.SWIMMING) ? swimmingDimensions : super.getDefaultDimensions(pose);
    }

    public boolean isSlim() {
        return getEntityData().get(SLIM);
    }

    public void setSlim(final boolean slim) {
        getEntityData().set(SLIM, slim);
        this.description = null;
    }

    @Override
    protected Component getTypeName() {
        if (null == description) {
            String descriptionId = this.getType().getDescriptionId();
            if (isSlim()) {
                descriptionId += ".slim";
            }
            this.description = Component.translatable(descriptionId);
        }
        return description;
    }

    @Override
    public boolean isPushedByFluid() {
        return !this.isSwimming();
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor worldIn, DifficultyInstance difficultyIn, EntitySpawnReason mobType,
                                        @Nullable SpawnGroupData spawnDataIn) {
        SpawnGroupData data = super.finalizeSpawn(worldIn, difficultyIn, mobType, spawnDataIn);
        setSlim(getRandom().nextBoolean());
        populateDefaultEquipmentSlots(getRandom(), difficultyIn);
        return data;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        ThrownTrident thrownTrident = new ThrownTrident(this.level(), this, new ItemStack(Items.TRIDENT));
        double d0 = target.getX() - this.getX();
        double d1 = target.getY(0.33D) - thrownTrident.getY();
        double d2 = target.getZ() - this.getZ();
        double d3 = Math.sqrt(d0 * d0 + d2 * d2);
        thrownTrident.shoot(d0, d1 + d3 * 0.2D, d2, 1.6F, (float) (14 - this.level().getDifficulty().getId() * 4));
        this.playSound(SoundEvents.TRIDENT_THROW.value(), 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.level().addFreshEntity(thrownTrident);
    }

    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity entity) {
        if (super.doHurtTarget(level, entity)) {
            if (this.getPersistentAngerTarget() != null && this.getPersistentAngerTarget().getUUID().equals(entity.getUUID())) {
                this.setPersistentAngerTarget(null);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource source) {
        if (source.getDirectEntity() instanceof ThrownTrident && source.getEntity() != null && source.getEntity().getType() == this.getType()) {
            return true;
        }
        return super.isInvulnerableTo(level, source);
    }

    @Override public void startPersistentAngerTimer() { this.setTimeToRemainAngry(ANGER_RANGE.sample(this.random)); }
    @Override public void setPersistentAngerEndTime(long time) { this.angerEndTime = time; }
    @Override public long getPersistentAngerEndTime() { return this.angerEndTime; }
    @Override public void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> target) { this.angerTarget = target; }
    @Nullable @Override public EntityReference<LivingEntity> getPersistentAngerTarget() { return this.angerTarget; }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return this.tickCount > 4800;
    }

    @Override
    protected InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        InteractionResult tradeResult = startTrading(this, player, hand);
        if (tradeResult != InteractionResult.PASS) {
            return tradeResult;
        }
        return super.mobInteract(player, hand);
    }

    @Override public Player getTradingPlayer() { return tradingPlayer; }
    @Override public void setTradingPlayer(@Nullable final Player player) { this.tradingPlayer = player; }
    @Override public TagKey<Item> getTradeTag() { return TRITON_TRADE; }
    @Override public ResourceKey<LootTable> getTradeLootTable() { return TRADE_LOOT_TABLE; }

    @Override
    public void trade(PathfinderMob self, @Nullable final Player player, final ItemStack tradeItem) {
        TradingMob.super.trade(self, player, tradeItem);
        this.level().broadcastEntityEvent(this, FINISH_TRADE_EVENT);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == FINISH_TRADE_EVENT) {
            this.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
            for (int i = 0; i < 4; i++) {
                this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getX() + 0.5D * (random.nextDouble() - 0.5D), this.getEyeY() + 0.5D * (random.nextDouble() - 0.5D), this.getZ() + 0.5D * (random.nextDouble() - 0.5D), 0, 0, 0);
            }
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean(KEY_SLIM, this.isSlim());
        this.addPersistentAngerSaveData(compound);
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.setSlim(compound.getBooleanOr(KEY_SLIM, false));
        this.readPersistentAngerSaveData(this.level(), compound);
    }

    static class FeedDolphinGoal extends Goal {
        protected final Triton entity;
        protected final double speedModifier;
        protected final int maxDuration;
        protected final int interval;
        protected final int maxCooldown;
        protected int duration;
        protected int cooldown;
        @Nullable protected Dolphin dolphin;

        public FeedDolphinGoal(final Triton entity, final double speedModifier, final int maxDuration, final int interval, final int cooldown) {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
            this.entity = entity;
            this.speedModifier = speedModifier;
            this.maxDuration = maxDuration;
            this.interval = interval;
            this.maxCooldown = cooldown;
            this.cooldown = maxCooldown / 2;
        }

        @Override
        public boolean canUse() {
            if (cooldown-- > 0) {
                return false;
            }
            if (!entity.isInWater() || entity.getTarget() != null) {
                return false;
            }
            if (entity.getOffhandItem().isEmpty() || !entity.getOffhandItem().is(ItemTags.FISHES)) {
                entity.setItemInHand(InteractionHand.OFF_HAND, entity.getRandom().nextBoolean() ? new ItemStack(Items.COD) : new ItemStack(Items.SALMON));
            }
            dolphin = getServerLevel(entity).getNearestEntity(Dolphin.class, TargetingConditions.forNonCombat()
                            .selector((e, level) -> e.getAirSupply() > 200 && e.isInWater()),
                    entity, entity.getX(), entity.getY(), entity.getZ(), entity.getBoundingBox().inflate(10.0D));
            return dolphin != null && dolphin.getTarget() == null;
        }

        @Override
        public boolean canContinueToUse() {
            if (!entity.isInWater() || entity.getTarget() != null) {
                return false;
            }
            return dolphin != null && dolphin.isAlive() && dolphin.isInWater() && dolphin.getTarget() == null;
        }

        @Override
        public void start() {
            duration = 1;
            if (entity.getOffhandItem().isEmpty() || !entity.getOffhandItem().is(ItemTags.FISHES)) {
                entity.setItemInHand(InteractionHand.OFF_HAND, entity.getRandom().nextBoolean() ? new ItemStack(Items.COD) : new ItemStack(Items.SALMON));
            }
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (null == dolphin) {
                stop();
                return;
            }
            double disSq = entity.distanceToSqr(dolphin);
            if (disSq > 5.5D) {
                entity.getNavigation().moveTo(dolphin, speedModifier);
            } else {
                entity.getNavigation().stop();
            }
            entity.getLookControl().setLookAt(dolphin, 100.0F, 100.0F);
            duration++;
            if (duration >= maxDuration) {
                if (disSq < 6.25D) {
                    dolphin.playSound(SoundEvents.DOLPHIN_EAT, 1.0F, 1.0F);
                    if (entity.level() instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.HEART, dolphin.getX(), dolphin.getY(), dolphin.getZ(), 2, 0.5D, 0.5D, 0.5D, 0.0D);
                    }
                }
                stop();
            }
        }

        @Override
        public void stop() {
            if (entity.getOffhandItem().is(ItemTags.FISHES)) {
                entity.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            }
            entity.getNavigation().stop();
            duration = 0;
            cooldown = maxCooldown + entity.getRandom().nextInt(maxCooldown) / 4;
            dolphin = null;
        }
    }
}

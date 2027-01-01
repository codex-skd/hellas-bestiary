package com.skd.hellasbestiary.entity;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.ai.GFBegGoal;
import com.skd.hellasbestiary.entity.boss.Hydra;
import com.skd.hellasbestiary.entity.misc.Curse;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;

import javax.annotation.Nullable;
import java.util.EnumSet;

public class Cerastes extends TamableAnimal {

    protected static final TagKey<Item> FOOD = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "cerastes_food"));

    private static final byte STANDING_START_EVENT = 4;
    private static final byte STANDING_END_EVENT = 5;
    private static final byte HIDING_START_EVENT = 6;
    private static final byte HIDING_END_EVENT = 7;

    private final EntityDimensions hiddenSize;

    private static final int MAX_TONGUE_TIME = 10;
    private int tongueTime0;
    private int tongueTime;
    private static final int MAX_STANDING_TIME = 8;
    private int standingTime0;
    private int standingTime;
    private static final int MAX_HIDING_TIME = 10;
    private int hidingTime0;
    private int hidingTime;

    private boolean isHiding;
    private boolean isStanding;
    private boolean isGoingToSand;

    public Cerastes(final EntityType<? extends Cerastes> type, final Level worldIn) {
        super(type, worldIn);
        this.hiddenSize = EntityDimensions.scalable(0.8F, 0.2F);
        this.setPathfindingMalus(PathType.DAMAGING_IN_NEIGHBOR, -0.5F);
        this.setPathfindingMalus(PathType.WATER, -1.0F);
    }

    public static boolean checkCerastesSpawnRules(EntityType<? extends PathfinderMob> entityType, ServerLevelAccessor level, EntitySpawnReason mobSpawnType, BlockPos pos, RandomSource rand) {
        return Mob.checkMobSpawnRules(entityType, level, mobSpawnType, pos, rand) && level.getBlockState(pos.below()).is(BlockTags.SAND);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.31D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 5.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new Cerastes.CerastesBegGoal(6.0F));
        this.goalSelector.addGoal(2, new Cerastes.HideGoal(this));
        this.goalSelector.addGoal(3, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.1D, false));
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.0D, 8.0F, 2.0F));
        this.goalSelector.addGoal(6, new Cerastes.GoToSandGoal(10, 0.8F));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D) {
            @Override
            public boolean canUse() {
                return !Cerastes.this.isHiding() && !Cerastes.this.isGoingToSand
                        && Cerastes.this.random.nextInt(600) == 0 && super.canUse();
            }
        });
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 4.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false,
                (e, level) -> !isOwnedBy(e) && !(e.getMainHandItem().is(FOOD) || e.getOffhandItem().is(FOOD))));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Rabbit.class, 10, false, false, (e, level) -> !this.isHiding() || this.distanceToSqr(e) < 5.0D));
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob parent) {
        return null;
    }

    @Override
    public boolean canMate(Animal animal) {
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(FOOD);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.isEffectiveAi()) {
            if (!this.isHiding && (this.getTarget() != null || this.random.nextInt(600) == 0)) {
                this.setStanding(true);
            } else if (this.isStanding() && this.standingTime > 0.9F && this.random.nextInt(60) == 0) {
                this.setStanding(false);
            }
        }
        if (this.getTarget() != null) {
            this.isGoingToSand = false;
        }
    }

    @Override
    public void tick() {
        super.tick();

        tongueTime0 = tongueTime;
        if (this.tongueTime == 0) {
            if (!this.isStanding() && this.random.nextInt(100) == 0) {
                this.tongueTime = 1;
            }
        } else if (++this.tongueTime > MAX_TONGUE_TIME) {
            this.tongueTime0 = 0;
            this.tongueTime = 0;
        }

        standingTime0 = standingTime;
        if (this.isStanding()) {
            this.standingTime = Math.min(this.standingTime + 1, MAX_STANDING_TIME);
        } else if (this.standingTime > 0) {
            this.standingTime = Math.max(0, this.standingTime - 1);
        }

        hidingTime0 = hidingTime;
        if (this.isHiding()) {
            this.hidingTime = Math.min(this.hidingTime + 1, MAX_HIDING_TIME);
        } else if (this.hidingTime > 0) {
            this.hidingTime = Math.max(0, this.hidingTime - 1);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case STANDING_START_EVENT:
                this.isStanding = true;
                this.isHiding = false;
                break;
            case STANDING_END_EVENT:
                this.isStanding = false;
                break;
            case HIDING_START_EVENT:
                this.isHiding = true;
                this.isStanding = false;
                this.refreshDimensions();
                break;
            case HIDING_END_EVENT:
                this.isHiding = false;
                this.refreshDimensions();
                break;
            default:
                super.handleEntityEvent(id);
                break;
        }
    }

    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        this.setHiding(false);
        this.setStanding(true);
        this.setOrderedToSit(false);
        this.setInSittingPose(false);
        if (hurt && source.getDirectEntity() instanceof Curse && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.explode(this, this.getX(), this.getY(), this.getZ(), 2.5F, Level.ExplosionInteraction.MOB);
            Hydra.spawnHydra(serverLevel, this);
        }
        return hurt;
    }

    @Override
    protected void doPush(final Entity entityIn) {
        if (entityIn instanceof LivingEntity) {
            if (!this.level().isClientSide() && this.random.nextInt(10) == 0) {
                this.setHiding(false);
                this.setStanding(true);
            }
        }
        super.doPush(entityIn);
    }

    @Override
    public boolean canAttack(final LivingEntity target) {
        if (target.getType() == this.getType() || target.getType() == EntityTypes.CREEPER) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity entity) {
        if (super.doHurtTarget(level, entity)) {
            if (entity instanceof LivingEntity livingEntity) {
                livingEntity.addEffect(new MobEffectInstance(MobEffects.POISON, 6 * 20, 0));
                if (this.random.nextFloat() < 0.15D) {
                    livingEntity.addEffect(new MobEffectInstance(HBRegistry.MobEffectReg.STUNNED, 2 * 20, 0));
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean onClimbable() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SoundEvents.SPIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SPIDER_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.8F;
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions base = super.getDefaultDimensions(pose);
        if (this.isHiding()) {
            return this.hiddenSize.withEyeHeight(this.hiddenSize.height() * 0.85F);
        }
        return base;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (this.level().isClientSide()) {
            boolean consume = this.isOwnedBy(player) || this.isTame() || (this.isFood(itemstack) && !this.isTame());
            return consume ? InteractionResult.CONSUME : InteractionResult.PASS;
        } else {
            if (this.isTame()) {
                if (this.isFood(itemstack) && this.getHealth() < this.getMaxHealth()) {
                    if (!player.isCreative()) {
                        itemstack.shrink(1);
                    }
                    this.heal(2.0F);
                    this.gameEvent(GameEvent.EAT);
                    return InteractionResult.SUCCESS;
                }

                InteractionResult interactionresult = super.mobInteract(player, hand);
                if ((!interactionresult.consumesAction() || this.isBaby()) && this.isOwnedBy(player)) {
                    this.setOrderedToSit(!this.isOrderedToSit());
                    this.jumping = false;
                    this.navigation.stop();
                    this.setTarget(null);
                    return InteractionResult.SUCCESS;
                }

                return interactionresult;

            } else if (this.isFood(itemstack)) {
                if (!player.isCreative()) {
                    itemstack.shrink(1);
                }

                if (this.random.nextInt(3) == 0 && !net.neoforged.neoforge.event.EventHooks.onAnimalTame(this, player)) {
                    this.tame(player);
                    this.navigation.stop();
                    this.setTarget(null);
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

    public void setStanding(final boolean standing) {
        this.isStanding = standing;
        if (standing) {
            this.isHiding = false;
        }
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, standing ? STANDING_START_EVENT : STANDING_END_EVENT);
        }
    }

    public boolean isStanding() {
        return this.isStanding;
    }

    public float getTonguePercent(final float partialTick) {
        return Mth.lerp(partialTick, this.tongueTime0, this.tongueTime) / (float) MAX_TONGUE_TIME;
    }

    public float getStandingPercent(final float partialTick) {
        return Mth.lerp(partialTick, this.standingTime0, this.standingTime) / (float) MAX_STANDING_TIME;
    }

    public void setHiding(final boolean hiding) {
        this.isHiding = hiding;
        if (hiding) {
            this.isStanding = false;
        }
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, hiding ? HIDING_START_EVENT : HIDING_END_EVENT);
        }
        this.refreshDimensions();
    }

    public boolean isHiding() {
        return this.isHiding;
    }

    public float getHidingPercent(final float partialTick) {
        return Mth.lerp(partialTick, this.hidingTime0, this.hidingTime) / (float) MAX_HIDING_TIME;
    }

    public boolean isGoingToSand() {
        return this.isGoingToSand;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("IsHiding", this.isHiding);
        compound.putBoolean("IsStanding", this.isStanding);
        compound.putBoolean("IsGoingToSand", this.isGoingToSand);
        compound.putInt("TongueTime", this.tongueTime);
        compound.putInt("StandingTime", this.standingTime);
        compound.putInt("HidingTime", this.hidingTime);
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.isHiding = compound.getBooleanOr("IsHiding", false);
        this.isStanding = compound.getBooleanOr("IsStanding", false);
        this.isGoingToSand = compound.getBooleanOr("IsGoingToSand", false);
        this.tongueTime = compound.getIntOr("TongueTime", 0);
        this.standingTime = compound.getIntOr("StandingTime", 0);
        this.hidingTime = compound.getIntOr("HidingTime", 0);
    }

    class CerastesBegGoal extends GFBegGoal {

        public CerastesBegGoal(float minDistance) {
            super(Cerastes.this, minDistance, 10, item -> item.is(FOOD), true);
        }

        @Override
        public void start() {
            super.start();
            Cerastes.this.setStanding(false);
            Cerastes.this.setHiding(false);
        }
    }

    class GoToSandGoal extends MoveToBlockGoal {

        public GoToSandGoal(final int radiusIn, final double speedIn) {
            super(Cerastes.this, speedIn, radiusIn);
        }

        @Override
        public boolean canUse() {
            return !Cerastes.this.isHiding() && !Cerastes.this.isOrderedToSit()
                    && Cerastes.this.getTarget() == null && super.canUse();
        }

        @Override
        public void tick() {
            super.tick();
            if (this.isReachedTarget()) {
                Cerastes.this.isGoingToSand = false;
            }
        }

        @Override
        protected boolean isValidTarget(LevelReader worldIn, BlockPos pos) {
            if (!worldIn.getBlockState(pos).isSolid() && worldIn.getBlockState(pos.below()).is(BlockTags.SAND)) {
                Cerastes.this.isGoingToSand = true;
                return true;
            }
            return false;
        }
    }

    static class HideGoal extends Goal {

        final Cerastes entity;
        final int maxHideTime = 600;
        final int maxCooldown = 500;
        int cooldown;

        public HideGoal(final Cerastes entityIn) {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
            this.entity = entityIn;
            this.cooldown = entityIn.getRandom().nextInt(this.maxCooldown);
        }

        @Override
        public boolean canUse() {
            if (this.cooldown > 0) {
                this.cooldown--;
            } else if (this.entity.getTarget() != null || !this.entity.getNavigation().isDone() || this.entity.isHiding()) {
                return false;
            } else if (this.entity.getRandom().nextInt(10) == 0) {
                BlockPos blockpos = BlockPos.containing(this.entity.getX(), this.entity.getY() - 0.5D, this.entity.getZ());
                BlockState blockstate = this.entity.level().getBlockState(blockpos);
                return blockstate.is(BlockTags.SAND);
            }
            return false;
        }

        @Override
        public void start() {
            this.entity.setHiding(true);
            this.entity.isGoingToSand = false;
        }

        @Override
        public void tick() {
            super.tick();
            if (this.entity.getTarget() != null || this.entity.getRandom().nextInt(this.maxHideTime) == 0) {
                this.stop();
                return;
            }
            this.entity.getNavigation().stop();
        }

        @Override
        public boolean canContinueToUse() {
            return this.entity.isHiding();
        }

        @Override
        public void stop() {
            super.stop();
            this.entity.setHiding(false);
            this.cooldown = this.maxCooldown;
        }
    }
}

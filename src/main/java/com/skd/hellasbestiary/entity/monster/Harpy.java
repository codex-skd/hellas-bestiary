package com.skd.hellasbestiary.entity.monster;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.ai.FindBlockGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.Optional;

public class Harpy extends Monster implements FlyingAnimal {

    private static final EntityDataAccessor<Optional<BlockPos>> DATA_NEST = SynchedEntityData.defineId(Harpy.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final String KEY_NEST = "Nest";

    private float flyingTime0;
    private float flyingTime;
    public float flap;
    public float flapSpeed;
    public float oFlapSpeed;
    public float oFlap;
    private float flapping = 1.0F;
    private float nextFlap = 1.0F;
    private boolean isGoingToNest;

    public Harpy(final EntityType<? extends Harpy> type, final Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, false);
        this.setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, -1.0F);
        this.setPathfindingMalus(PathType.FIRE, -1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.FLYING_SPEED, 1.875D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.32D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_NEST, Optional.empty());
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(2, new Harpy.FindNestGoal(6, 10, 60));
        this.goalSelector.addGoal(3, new Harpy.GoToNestGoal(0.9D, 120));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.9D) {
            @Override
            public boolean canUse() {
                return !Harpy.this.isGoingToNest && Harpy.this.getRandom().nextInt(200) == 0 && super.canUse();
            }
        });
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, com.skd.hellasbestiary.entity.Dryad.class, true));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation flyingpathnavigator = new FlyingPathNavigation(this, level);
        flyingpathnavigator.setCanOpenDoors(false);
        flyingpathnavigator.setCanFloat(true);
        return flyingpathnavigator;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        Vec3 m = getDeltaMovement();
        if (this.isEffectiveAi() && !this.onGround() && m.y < 0.0D) {
            final double multY = this.getTarget() != null ? 0.9D : 0.6D;
            setDeltaMovement(m.multiply(1.0D, multY, 1.0D));
        }
        this.flyingTime0 = flyingTime;
        if (this.isFlying()) {
            flyingTime = Math.min(1.0F, flyingTime + 0.09F);
        } else {
            flyingTime = Math.max(0.0F, flyingTime - 0.09F);
        }
        this.calculateFlapping();
        if (this.tickCount % 90 == 0) {
            final Optional<BlockPos> nestPos = Harpy.this.getNestPos();
            if (nestPos.isPresent() && !level().getBlockState(nestPos.get()).is(HBRegistry.BlockReg.NEST.get())) {
                this.setNestPos(Optional.empty());
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return random.nextFloat() < 0.18F ? SoundEvents.WITCH_AMBIENT : SoundEvents.PARROT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return random.nextFloat() < 0.09F ? SoundEvents.WITCH_HURT : SoundEvents.PARROT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GHAST_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.8F;
    }

    @Override
    public float getVoicePitch() {
        return 0.7F + random.nextFloat() * 0.2F;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        final Optional<BlockPos> nestPos = this.getNestPos();
        if (nestPos.isPresent()) {
            compound.putInt(KEY_NEST + ".x", nestPos.get().getX());
            compound.putInt(KEY_NEST + ".y", nestPos.get().getY());
            compound.putInt(KEY_NEST + ".z", nestPos.get().getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        if (compound.getInt(KEY_NEST + ".x").isPresent()) {
            final int x = compound.getIntOr(KEY_NEST + ".x", 0);
            final int y = compound.getIntOr(KEY_NEST + ".y", 0);
            final int z = compound.getIntOr(KEY_NEST + ".z", 0);
            this.setNestPos(Optional.of(new BlockPos(x, y, z)));
        }
    }

    @Override
    public boolean causeFallDamage(double distance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGroundIn, BlockState state, BlockPos pos) {
    }

    @Override
    protected boolean isFlapping() {
        return this.flyDist > this.nextFlap;
    }

    @Override
    protected void onFlap() {
        this.playSound(SoundEvents.PARROT_FLY, 0.25F, 0.9F);
        this.nextFlap = this.flyDist + this.flapSpeed / 2.0F;
    }

    @Override
    public boolean isFlying() {
        return !this.onGround() || this.getDeltaMovement().lengthSqr() > 0.06D;
    }

    public float getFlyingTime(final float partialTick) {
        return Mth.lerp(partialTick, flyingTime0, flyingTime);
    }

    private void calculateFlapping() {
        this.oFlap = this.flap;
        this.oFlapSpeed = this.flapSpeed;
        this.flapSpeed += (float) (!this.onGround() && !this.isPassenger() ? 4 : -1) * 0.3F;
        this.flapSpeed = Mth.clamp(this.flapSpeed, 0.0F, 1.0F);
        if (!this.onGround() && this.flapping < 1.0F) {
            this.flapping = 1.0F;
        }
        this.flapping *= 0.9F;
        Vec3 vec3 = this.getDeltaMovement();
        if (!this.onGround() && vec3.y < 0.0D) {
            this.setDeltaMovement(vec3.multiply(1.0D, 0.6D, 1.0D));
        }
        this.flap += this.flapping * 2.0F;
    }

    public void setNestPos(final Optional<BlockPos> pos) {
        this.getEntityData().set(DATA_NEST, pos);
        if (pos.isPresent()) {
            this.setHomeTo(pos.get(), (int) Math.ceil(this.getAttribute(Attributes.FOLLOW_RANGE).getBaseValue() * 1.75D));
        } else {
            this.clearHome();
        }
    }

    public Optional<BlockPos> getNestPos() {
        return this.getEntityData().get(DATA_NEST);
    }

    class FindNestGoal extends FindBlockGoal {

        public FindNestGoal(final int radiusXZ, final int radiusY, final int cooldown) {
            super(Harpy.this, radiusXZ, radiusY, cooldown);
        }

        @Override
        public boolean canUse() {
            if (Harpy.this.getNestPos().isPresent()) {
                final BlockPos pos = Harpy.this.getNestPos().get();
                if (isTargetBlock(Harpy.this.level(), pos)) {
                    this.targetPos = pos;
                    return Harpy.this.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) > 2.5D * 2.5D;
                }
            }
            return super.canUse();
        }

        @Override
        public boolean isTargetBlock(LevelReader level, BlockPos pos) {
            return level.getBlockState(pos).is(HBRegistry.BlockReg.NEST.get());
        }

        @Override
        public void onFoundBlock(final LevelReader level, final BlockPos pos) {
            Harpy.this.setNestPos(Optional.of(pos));
        }
    }

    class GoToNestGoal extends Goal {

        private final double speed;
        private final int chance;

        public GoToNestGoal(final double speedIn, final int chanceIn) {
            setFlags(EnumSet.of(Goal.Flag.MOVE));
            speed = speedIn;
            chance = chanceIn;
        }

        @Override
        public boolean canUse() {
            return Harpy.this.getNestPos().isPresent() && !isNearNest(4.0D)
                    && Harpy.this.getTarget() == null && Harpy.this.getRandom().nextInt(chance) == 0;
        }

        @Override
        public void start() {
            final Optional<BlockPos> nestPos = Harpy.this.getNestPos();
            if (nestPos.isPresent()) {
                final Vec3 vec = new Vec3(nestPos.get().getX() + 0.5D, nestPos.get().getY(), nestPos.get().getZ() + 0.5D);
                Harpy.this.getNavigation().moveTo(vec.x(), vec.y(), vec.z(), this.speed);
                Harpy.this.isGoingToNest = true;
            }
        }

        @Override
        public boolean canContinueToUse() {
            return Harpy.this.getNestPos().isPresent() && !Harpy.this.getNavigation().isDone() && Harpy.this.getTarget() == null;
        }

        @Override
        public void stop() {
            Harpy.this.getNavigation().stop();
            Harpy.this.isGoingToNest = false;
        }

        protected boolean isNearNest(final double distance) {
            final Optional<BlockPos> nestPos = Harpy.this.getNestPos();
            return nestPos.isPresent() && nestPos.get().closerToCenterThan(Harpy.this.position(), distance);
        }
    }
}

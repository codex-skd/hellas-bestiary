package com.skd.hellasbestiary.entity;

import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.ai.MoveToStructureGoal;
import com.skd.hellasbestiary.entity.ai.SummonMobGoal;
import com.skd.hellasbestiary.entity.util.HasHorseVariant;
import com.skd.hellasbestiary.item.InstrumentItem;
import com.skd.hellasbestiary.util.SongManager;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariants;
import net.minecraft.util.Mth;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.equine.Markings;
import net.minecraft.world.entity.animal.equine.Variant;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;
import java.util.function.BiPredicate;

public class Satyr extends PathfinderMob implements NeutralMob, HasHorseVariant {

    private static final EntityDataAccessor<Byte> DATA_STATE = SynchedEntityData.defineId(Satyr.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> DATA_SHAMAN = SynchedEntityData.defineId(Satyr.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(Satyr.class, EntityDataSerializers.INT);
    public static final String KEY_SHAMAN = "Shaman";
    public static final String KEY_VARIANT = "Variant";

    protected static final byte NONE = 0;
    protected static final byte DANCING = 1;
    protected static final byte SUMMONING = 2;
    protected static final byte PLAY_SUMMON_SOUND = 12;

    protected static final int MAX_SUMMON_TIME = 160;
    protected static final int MAX_PANFLUTE_TIME = 10;

    private static final Identifier SUMMONING_SONG = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "sarias_song");

    public int holdingPanfluteTime;
    public int summonTime;
    public boolean hasShamanTexture;

    protected static final UniformInt ANGER_RANGE = TimeUtil.rangeOfSeconds(20, 39);
    private long angerEndTime;
    @Nullable private EntityReference<LivingEntity> angerTarget;

    public static final BiPredicate<BlockState, Boolean> IS_CAMPFIRE = (state, lit) ->
            state.is(BlockTags.CAMPFIRES) && state.hasProperty(CampfireBlock.LIT)
                    && state.getValue(CampfireBlock.LIT) == lit
                    && (!state.hasProperty(BlockStateProperties.WATERLOGGED) || !state.getValue(BlockStateProperties.WATERLOGGED));

    @Nullable protected BlockPos dancingAround = null;

    protected final Goal meleeAttackGoal;
    protected final Goal summonAnimalsGoal;

    public Satyr(final EntityType<? extends Satyr> type, final Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, -1.0F);
        this.setPathfindingMalus(PathType.FIRE, -1.0F);
        meleeAttackGoal = new MeleeAttackGoal(this, 1.0D, false);
        summonAnimalsGoal = new SummonWolfGoal(MAX_SUMMON_TIME, 480);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 28.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 2.5D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, NONE);
        builder.define(DATA_SHAMAN, Boolean.FALSE);
        builder.define(DATA_VARIANT, 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new DancingGoal(0.75D, 880));
        this.goalSelector.addGoal(3, new PanicGoal(1.3D));
        this.goalSelector.addGoal(4, new StartDancingGoal(0.9D, 22, 12, 420));
        this.goalSelector.addGoal(5, new LightCampfireGoal(0.9D, 12, 10, 60, 500));
        if (HBConfig.CONFIG.SATYR_SEEK_CAMP.get()) {
            this.goalSelector.addGoal(6, new MoveToStructureGoal(this, 1.0D, 2, 8, 4,
                    Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "satyr_camp"),
                    (mob, x, y, z) -> DefaultRandomPos.getPos(mob, 10, 7)));
        }
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D, 160) {
            @Override
            public boolean canUse() {
                return Satyr.this.isIdleState() && Satyr.this.getTarget() == null && super.canUse();
            }
        });
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new SatyrHurtByTargetGoal());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(3, new ResetUniversalAngerTargetGoal<>(this, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide()) {
            // play music
            if (isSummoning()) {
                SongManager.playMusic(this, (InstrumentItem) HBRegistry.ItemReg.PANFLUTE.get(), SUMMONING_SONG, summonTime, 0.92F, 0.34F);
            } else if (isDancing()) {
                SongManager.playMusic(this, (InstrumentItem) HBRegistry.ItemReg.PANFLUTE.get(), HBConfig.CONFIG.getSatyrSong(), level().getGameTime(), 0.84F, 0.28F);
            }
        } else {
            this.updatePersistentAnger((ServerLevel) this.level(), true);
        }
        if (isDancing() || isSummoning()) {
            this.holdingPanfluteTime = Math.min(this.holdingPanfluteTime + 1, MAX_PANFLUTE_TIME);
        } else {
            this.holdingPanfluteTime = Math.max(this.holdingPanfluteTime - 1, 0);
        }
        if (summonTime > 0) {
            summonTime = Math.min(summonTime + 1, MAX_SUMMON_TIME);
        }
    }

    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float amount) {
        final boolean attackEntityFrom = super.hurtServer(level, source, amount);
        if (attackEntityFrom && source.getDirectEntity() instanceof LivingEntity living) {
            final List<Satyr> shamans = this.level().getEntitiesOfClass(Satyr.class, this.getBoundingBox().inflate(10.0D), Satyr::isShaman);
            for (final Satyr shaman : shamans) {
                if (shaman.getTarget() == null) {
                    shaman.setLastHurtByMob(living);
                    shaman.setPersistentAngerTarget(EntityReference.of(living));
                    shaman.startPersistentAngerTimer();
                }
            }
        }
        return attackEntityFrom;
    }

    @Override
    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource source) {
        if (super.isInvulnerableTo(level, source)) {
            return true;
        }
        return source == this.damageSources().inFire();
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor worldIn, DifficultyInstance difficulty, EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnDataIn) {
        if (spawnType != EntitySpawnReason.STRUCTURE) {
            Variant color;
            if (spawnDataIn instanceof Satyr.GroupData groupData) {
                color = groupData.variant;
            } else {
                color = Util.getRandom(Variant.values(), getRandom());
                spawnDataIn = new Satyr.GroupData(color);
            }
            this.setVariant(color);
        }
        this.setShaman(getRandom().nextFloat() * 100.0F < 15.0F);
        return super.finalizeSpawn(worldIn, difficulty, spawnType, spawnDataIn);
    }

    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key == DATA_SHAMAN) {
            updateCombatAI();
            this.hasShamanTexture = this.isShaman();
        } else if (key == DATA_STATE) {
            this.summonTime = this.isSummoning() ? 1 : 0;
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == PLAY_SUMMON_SOUND) {
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.CLASSIC).adultSounds().ambientSound().value(), this.getSoundSource(), 1.1F, 0.9F + this.getRandom().nextFloat() * 0.2F, false);
            this.summonTime = 1;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean(KEY_SHAMAN, this.isShaman());
        compound.putByte(KEY_VARIANT, (byte) this.getVariant().getId());
        this.addPersistentAngerSaveData(compound);
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.setShaman(compound.getBooleanOr(KEY_SHAMAN, false));
        this.setVariant(Variant.byId(compound.getByteOr(KEY_VARIANT, (byte) 0)));
        this.readPersistentAngerSaveData(this.level(), compound);
    }

    @Override public void startPersistentAngerTimer() { this.setTimeToRemainAngry(ANGER_RANGE.sample(this.random)); }
    @Override public void setPersistentAngerEndTime(long time) { this.angerEndTime = time; }
    @Override public long getPersistentAngerEndTime() { return this.angerEndTime; }
    @Override public void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> target) { this.angerTarget = target; }
    @Nullable @Override public EntityReference<LivingEntity> getPersistentAngerTarget() { return this.angerTarget; }

    public byte getSatyrState() { return this.getEntityData().get(DATA_STATE); }
    public boolean isIdleState() { return getSatyrState() == NONE; }
    public void setIdleState() { this.getEntityData().set(DATA_STATE, NONE); }
    public boolean isDancing() { return getSatyrState() == DANCING; }
    public void setDancing(final boolean dancing) { this.getEntityData().set(DATA_STATE, dancing ? DANCING : NONE); }
    public boolean isSummoning() { return getSatyrState() == SUMMONING; }
    public void setSummoning(final boolean summoning) { this.getEntityData().set(DATA_STATE, summoning ? SUMMONING : NONE); }

    public boolean isShaman() { return this.getEntityData().get(DATA_SHAMAN); }
    public void setShaman(final boolean shaman) { this.hasShamanTexture = shaman; this.getEntityData().set(DATA_SHAMAN, shaman); updateCombatAI(); }
    @Override public void setPackedVariant(int packedColorsTypes) { this.getEntityData().set(DATA_VARIANT, packedColorsTypes); }
    @Override public int getPackedVariant() { return getEntityData().get(DATA_VARIANT); }
    @Override public Markings getMarkings() { return Markings.NONE; }

    protected void updateCombatAI() {
        if (this.isEffectiveAi()) {
            if (this.isShaman()) {
                this.goalSelector.addGoal(1, summonAnimalsGoal);
                this.goalSelector.removeGoal(meleeAttackGoal);
            } else {
                this.goalSelector.addGoal(1, meleeAttackGoal);
                this.goalSelector.removeGoal(summonAnimalsGoal);
            }
        }
    }

    public boolean hasShamanTexture() { return this.hasShamanTexture; }

    public float getArmMovementPercent(final float partialTick) {
        final float time = Mth.lerp(partialTick, (float) this.holdingPanfluteTime, (float) (this.holdingPanfluteTime + 1));
        return Math.min(1.0F, time / (float) MAX_PANFLUTE_TIME);
    }

    protected boolean wantsToDanceAround(@Nullable final BlockPos pos) {
        if (null == pos) return false;
        final BlockState target = level().getBlockState(pos);
        if (!IS_CAMPFIRE.test(target, true)) return false;
        BlockPos p;
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (x == 0 && z == 0) continue;
                p = pos.offset(x, 0, z);
                if (cannotStandAt(p.below()) && cannotStandAt(p) && cannotStandAt(p.above())) {
                    return false;
                }
            }
        }
        return true;
    }

    protected boolean cannotStandAt(final BlockPos pos) {
        BlockState state1 = level().getBlockState(pos);
        BlockState state2 = level().getBlockState(pos.above());
        if (state1.isSolid() || !state1.getFluidState().is(Fluids.EMPTY) || state2.isSolid() || !state2.getFluidState().is(Fluids.EMPTY)) {
            return true;
        }
        if (!level().getBlockState(pos.below(1)).entityCanStandOn(level(), pos.below(1), this)) {
            return true;
        }
        return false;
    }

    class SatyrHurtByTargetGoal extends HurtByTargetGoal {
        public SatyrHurtByTargetGoal() { super(Satyr.this); }
        @Override public void start() { super.start(); alertShamans(); }
        protected void alertShamans() {
            double range = Satyr.this.getAttributeValue(Attributes.FOLLOW_RANGE);
            final LivingEntity target = Satyr.this.getLastHurtByMob();
            final List<Satyr> shamans = Satyr.this.level().getEntitiesOfClass(Satyr.class, Satyr.this.getBoundingBox().inflate(range), Satyr::isShaman);
            for (final Satyr shaman : shamans) this.alertOther(shaman, target);
        }
    }

    class SummonWolfGoal extends SummonMobGoal<Wolf> {
        public SummonWolfGoal(final int duration, final int cooldown) { super(Satyr.this, duration, cooldown, EntityTypes.WOLF, 3); }
        @Override public void start() { super.start(); Satyr.this.setSummoning(true); }
        @Override public void stop() { super.stop(); Satyr.this.setSummoning(false); Satyr.this.level().broadcastEntityEvent(Satyr.this, PLAY_SUMMON_SOUND); }
        @Override protected void onSummonMob(final Wolf mobEntity) {
            mobEntity.setTimeToRemainAngry(800);
            LivingEntity target = Satyr.this.getTarget();
            if (target != null) mobEntity.setPersistentAngerTarget(EntityReference.of(target));
        }
    }

    class PanicGoal extends net.minecraft.world.entity.ai.goal.PanicGoal {
        public PanicGoal(double speed) { super(Satyr.this, speed); }
        @Override public boolean canUse() { return null == Satyr.this.getLastHurtByMob() && super.canUse(); }
        @Override public void tick() { Satyr.this.setIdleState(); super.tick(); }
    }

    class DancingGoal extends Goal {
        private final int obstructedTimeout = 100;
        private final int dancingTimeout;
        private Vec3 targetPos;
        private Direction targetDirection;
        protected final double moveSpeed;
        private int dancingTime;
        private int obstructedTime;

        public DancingGoal(final double speedIn, final int maxDancingTime) {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
            this.moveSpeed = speedIn;
            this.dancingTimeout = maxDancingTime;
            this.dancingTime = maxDancingTime;
        }

        @Override
        public boolean canUse() {
            if (Satyr.this.isDancing() && Satyr.this.dancingAround != null) {
                this.targetDirection = getClosestDirection();
                this.targetPos = Vec3.atBottomCenterOf(dancingAround.relative(this.targetDirection));
                return true;
            }
            return false;
        }

        @Override
        public void start() {
            super.start();
            if (targetPos != null) {
                Satyr.this.getNavigation().moveTo(targetPos.x, targetPos.y, targetPos.z, moveSpeed);
                dancingTime = dancingTimeout;
                obstructedTime = obstructedTimeout;
            }
        }

        @Override
        public boolean canContinueToUse() {
            boolean isCampfireValid = true;
            if (Satyr.this.tickCount % 15 == 1) {
                isCampfireValid = Satyr.this.wantsToDanceAround(Satyr.this.dancingAround);
            }
            return isCampfireValid && this.targetPos != null && Satyr.this.getTarget() == null && Satyr.this.hurtTime == 0;
        }

        @Override
        public void tick() {
            super.tick();
            if (this.dancingTime-- > 0 && this.obstructedTime-- > 0) {
                if (isNearTarget(1.26D)) {
                    this.updateTarget();
                    if (Satyr.this.onGround()) Satyr.this.jumpFromGround();
                    Satyr.this.getNavigation().moveTo(targetPos.x, targetPos.y, targetPos.z, moveSpeed);
                    this.obstructedTime = obstructedTimeout;
                }
            } else {
                stop();
            }
        }

        @Override
        public void stop() {
            if (Satyr.this.dancingAround != null && dancingAround.closerThan(Satyr.this.blockPosition(), 4.0D)) {
                final Vec3 vec = LandRandomPos.getPosAway(Satyr.this, 4, 4, Vec3.atBottomCenterOf(Satyr.this.dancingAround));
                if (vec != null) Satyr.this.getNavigation().moveTo(vec.x(), vec.y(), vec.z(), this.moveSpeed);
            } else {
                Satyr.this.getNavigation().stop();
            }
            Satyr.this.dancingAround = null;
            this.targetPos = null;
            this.dancingTime = dancingTimeout;
            this.obstructedTime = obstructedTimeout;
            Satyr.this.setDancing(false);
        }

        private boolean updateTarget() {
            if (Satyr.this.dancingAround != null) {
                this.targetDirection = this.targetDirection.getClockWise();
                this.targetPos = Vec3.atBottomCenterOf(dancingAround.relative(this.targetDirection));
                return true;
            }
            return false;
        }

        private Direction getClosestDirection() {
            Direction dClosest = Direction.NORTH;
            final Vec3 curPos = Satyr.this.position();
            double dMin = 100.0D;
            if (Satyr.this.dancingAround != null) {
                for (final Direction dir : Direction.Plane.HORIZONTAL) {
                    final Vec3 dVec = Vec3.atBottomCenterOf(dancingAround.relative(dir));
                    final double dSq = curPos.distanceToSqr(dVec);
                    if (dSq < dMin) { dClosest = dir; dMin = dSq; }
                }
            }
            return dClosest;
        }

        private boolean isNearTarget(final double distance) {
            Vec3 position = Satyr.this.position();
            return this.targetPos != null && this.targetPos.distanceToSqr(position.x(), targetPos.y(), position.z()) < distance * distance;
        }
    }

    class StartDancingGoal extends MoveToBlockGoal {
        protected final int chance;
        public StartDancingGoal(final double speed, final int searchRange, final int verticalSearchRange, final int chanceIn) {
            super(Satyr.this, speed, searchRange, verticalSearchRange);
            chance = chanceIn;
        }
        @Override public boolean canUse() { return Satyr.this.getTarget() == null && Satyr.this.isIdleState() && super.canUse(); }
        @Override protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            for (final Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos p = pos.relative(d, 1);
                if (Satyr.this.wantsToDanceAround(p)) { Satyr.this.dancingAround = p; return true; }
            }
            return false;
        }
        @Override public double acceptedDistance() { return 2.1D; }
        @Override public void tick() {
            if (this.isReachedTarget()) {
                if (Satyr.this.dancingAround != null && Satyr.this.wantsToDanceAround(Satyr.this.dancingAround)) {
                    Satyr.this.setDancing(true);
                } else {
                    Satyr.this.dancingAround = null;
                    this.nextStartTick = reducedTickDelay(chance);
                }
            }
            super.tick();
        }
    }

    class LightCampfireGoal extends MoveToBlockGoal {
        protected final int maxLightCampfireTime;
        protected final int chance;
        protected int lightCampfireTimer;
        @Nullable protected BlockPos lightingFireAt = null;

        public LightCampfireGoal(double speed, int searchLength, int radius, int maxLightTime, int chanceIn) {
            super(Satyr.this, speed, searchLength, radius);
            this.maxLightCampfireTime = maxLightTime;
            this.chance = chanceIn;
        }

        @Override
        public boolean canUse() {
            return Satyr.this.getTarget() == null && Satyr.this.isIdleState() && Satyr.this.level().isDarkOutside() && super.canUse();
        }

        @Override
        protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            final BlockState state = level.getBlockState(pos);
            if (IS_CAMPFIRE.test(state, false)) {
                this.lightingFireAt = pos;
                return true;
            }
            return false;
        }

        @Override
        public void tick() {
            if (this.isReachedTarget() && lightingFireAt != null) {
                lightCampfireTimer++;
                if (lightCampfireTimer > maxLightCampfireTime) {
                    BlockState state = Satyr.this.level().getBlockState(lightingFireAt);
                    if (state.hasProperty(CampfireBlock.LIT)) {
                        Satyr.this.level().setBlock(lightingFireAt, state.setValue(CampfireBlock.LIT, true), 3);
                    }
                    lightCampfireTimer = 0;
                }
            }
            super.tick();
        }
    }

    public static class GroupData implements SpawnGroupData {
        public final Variant variant;
        public GroupData(Variant variant) { this.variant = variant; }
    }
}

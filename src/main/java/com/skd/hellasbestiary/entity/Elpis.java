package com.skd.hellasbestiary.entity;

import net.minecraft.core.particles.SpellParticleOption;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.HoverRandomPos;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.core.registries.Registries;

import java.util.EnumSet;
import java.util.function.Supplier;

public class Elpis extends PathfinderMob implements FlyingAnimal {
    private static final EntityDataAccessor<Byte> STATE = SynchedEntityData.defineId(Elpis.class, EntityDataSerializers.BYTE);
    private static final String KEY_STATE = "ElpisState";
    private static final String KEY_AGE = "ElpisAge";
    private static final String KEY_DESPAWN_TIMER = "DespawnTimer";

    protected static final TagKey<Item> ELPIS_TRADE = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "elpis_trade"));
    protected static final Supplier<ItemStack> TRADE_RESULT = () -> new ItemStack(HBRegistry.ItemReg.ICHOR.get());

    private static final int maxAge = 4800;
    private static final int maxDespawnTime = 40;

    protected static final byte STATE_NONE = 5;
    protected static final byte STATE_TRADING = 6;
    protected static final byte STATE_DESPAWNING = 7;
    private static final byte DESPAWN_EVENT = 10;
    private static final byte TRADE_SUCCESS_EVENT = 11;

    private int despawnTime;
    private int age;

    public Elpis(final EntityType<? extends Elpis> type, final Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, -1.0F);
        this.setPathfindingMalus(PathType.FIRE, -1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.15D)
                .add(Attributes.ATTACK_DAMAGE, 0.5D)
                .add(Attributes.FLYING_SPEED, 0.4D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, STATE_NONE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new DoNothingGoal());
        this.goalSelector.addGoal(2, new TradeGoal(TRADE_RESULT, 80));
        this.goalSelector.addGoal(3, new PanicGoal(1.0D));
        this.goalSelector.addGoal(4, new ElpisWanderGoal(20, 0.75D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        ++age;
        if (!this.level().isClientSide() && age > maxAge && this.isNoneState()) {
            this.startDespawn();
        }
        if (despawnTime > 0) {
            if (despawnTime++ >= maxDespawnTime) {
                this.discard();
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);
        if (this.level().isClientSide() && random.nextInt(9) == 0) {
            final double radius = 0.25D;
            if (isTrading()) {
                this.level().addParticle(SpellParticleOption.create(ParticleTypes.INSTANT_EFFECT, -1, 1.0F),
                        this.getX() + (level().getRandom().nextDouble() - 0.5D) * radius,
                        this.getEyeY() + (level().getRandom().nextDouble() - 0.5D) * radius * 0.75D,
                        this.getZ() + (level().getRandom().nextDouble() - 0.5D) * radius,
                        0, 0, 0);
            } else {
                this.level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 1.0F, 0.60F, 0.92F),
                        this.getX() + (level().getRandom().nextDouble() - 0.5D) * radius,
                        this.getEyeY() + (level().getRandom().nextDouble() - 0.5D) * radius * 0.75D,
                        this.getZ() + (level().getRandom().nextDouble() - 0.5D) * radius,
                        0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.isNoneState() && stack.is(ELPIS_TRADE)) {
            this.setState(STATE_TRADING);
            this.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(stack.getItem()));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            player.setItemInHand(hand, stack);
            return InteractionResult.CONSUME;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean isFlying() {
        return !this.onGround();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.NOTE_BLOCK_CHIME.value();
    }

    @Override
    protected float getSoundVolume() {
        return 0.8F;
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.NEUTRAL;
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0F;
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return level.isEmptyBlock(pos) ? 10.0F : 0.0F;
    }

    @Override
    public boolean causeFallDamage(double distance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putByte(KEY_STATE, getState());
        compound.putInt(KEY_AGE, age);
        compound.putInt(KEY_DESPAWN_TIMER, despawnTime);
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.setState(compound.getByteOr(KEY_STATE, (byte) 0));
        this.age = compound.getIntOr(KEY_AGE, 0);
        this.despawnTime = compound.getIntOr(KEY_DESPAWN_TIMER, 0);
    }

    public float getAlpha(final float partialTick) {
        if (isDespawning()) {
            return 1.0F - ((despawnTime - 1.0F + partialTick) / (float) maxDespawnTime);
        }
        return 1.0F;
    }

    public byte getState() { return this.getEntityData().get(STATE); }
    public void setState(final byte state) { this.getEntityData().set(STATE, state); }
    public boolean isNoneState() { return getState() == STATE_NONE; }
    public boolean isTrading() { return getState() == STATE_TRADING; }
    public boolean isDespawning() { return getState() == STATE_DESPAWNING; }

    public void startDespawn() {
        if (!isDespawning()) {
            setState(STATE_DESPAWNING);
            this.despawnTime = 1;
            this.level().broadcastEntityEvent(this, DESPAWN_EVENT);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case DESPAWN_EVENT:
                setState(STATE_DESPAWNING);
                this.despawnTime = 1;
                break;
            case TRADE_SUCCESS_EVENT:
                setState(STATE_NONE);
                for (int i = 0; i < 6; i++) {
                    this.level().addParticle(ParticleTypes.HAPPY_VILLAGER,
                            this.getX() + (random.nextDouble() - 0.5D) * 0.5D,
                            this.getY() + 0.25D + (random.nextDouble() - 0.5D) * 0.5D,
                            this.getZ() + (random.nextDouble() - 0.5D) * 0.5D, 0, 0, 0);
                }
                break;
            default:
                super.handleEntityEvent(id);
                break;
        }
    }

    class DoNothingGoal extends Goal {
        public DoNothingGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP)); }
        @Override public boolean canUse() { return Elpis.this.isDespawning(); }
    }

    class TradeGoal extends Goal {
        private final Supplier<ItemStack> tradeResult;
        private final int tradeDuration;
        private int tradeTimer;

        public TradeGoal(final Supplier<ItemStack> result, final int duration) {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
            this.tradeResult = result;
            this.tradeDuration = duration;
        }

        @Override
        public boolean canUse() {
            return Elpis.this.isTrading() && !Elpis.this.getMainHandItem().isEmpty();
        }

        @Override
        public void start() {
            this.tradeTimer = 0;
            Elpis.this.getNavigation().stop();
        }

        @Override
        public boolean canContinueToUse() {
            return this.tradeTimer < this.tradeDuration && Elpis.this.isTrading();
        }

        @Override
        public void tick() {
            Elpis.this.getNavigation().stop();
            if (++tradeTimer >= tradeDuration) {
                final ItemStack result = this.tradeResult.get().copy();
                Elpis.this.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                net.minecraft.world.entity.item.ItemEntity itemEntity = new net.minecraft.world.entity.item.ItemEntity(Elpis.this.level(), Elpis.this.getX(), Elpis.this.getY() + 0.25D, Elpis.this.getZ(), result);
                itemEntity.setDefaultPickUpDelay();
                Elpis.this.level().addFreshEntity(itemEntity);
                Elpis.this.level().broadcastEntityEvent(Elpis.this, TRADE_SUCCESS_EVENT);
                Elpis.this.setState(STATE_NONE);
            }
        }

        @Override
        public void stop() {
            if (Elpis.this.isTrading()) {
                Elpis.this.setState(STATE_NONE);
            }
        }
    }

    class PanicGoal extends net.minecraft.world.entity.ai.goal.PanicGoal {
        public PanicGoal(double speed) { super(Elpis.this, speed); }
        @Override public boolean canUse() { return Elpis.this.isNoneState() && super.canUse(); }
    }

    class ElpisWanderGoal extends Goal {
        private final int interval;
        private final double speedModifier;

        public ElpisWanderGoal(int interval, double speedModifier) {
            this.interval = interval;
            this.speedModifier = speedModifier;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return Elpis.this.isNoneState() && Elpis.this.getNavigation().isDone() && Elpis.this.getRandom().nextInt(interval) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return Elpis.this.isNoneState() && Elpis.this.getNavigation().isInProgress();
        }

        @Override
        public void start() {
            Vec3 view = Elpis.this.getViewVector(0.0F);
            Vec3 target = HoverRandomPos.getPos(Elpis.this, 8, 7, view.x, view.z, (float) Math.PI / 2.0F, 3, 1);
            if (target == null) {
                target = AirAndWaterRandomPos.getPos(Elpis.this, 8, 4, -2, view.x, view.z, (float) Math.PI / 2.0F);
            }
            if (target != null) {
                Elpis.this.getNavigation().moveTo(target.x, target.y, target.z, this.speedModifier);
            }
        }
    }
}

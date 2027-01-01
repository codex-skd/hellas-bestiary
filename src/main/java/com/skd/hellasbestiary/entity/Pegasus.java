package com.skd.hellasbestiary.entity;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.util.HasHorseVariant;
import net.minecraft.util.Util;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.equine.Markings;
import net.minecraft.world.entity.animal.equine.Variant;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.SoundType;

import javax.annotation.Nullable;

public class Pegasus extends AbstractHorse implements HasHorseVariant {

    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(Pegasus.class, EntityDataSerializers.INT);
    private static final String KEY_VARIANT = "Variant";

    private static final int FLYING_INTERVAL = 8;
    protected int flyingTime;
    protected boolean isFlying;

    protected GroundPathNavigation groundNavigation;
    protected FlyingPathNavigation flyingNavigation;

    public Pegasus(EntityType<? extends Pegasus> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractHorse.createBaseHorseAttributes()
                .add(Attributes.ARMOR, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 1024.0D)
                .add(Attributes.GRAVITY, 0.04D)
                .add(Attributes.FLYING_SPEED, 1.32F);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        groundNavigation = new GroundPathNavigation(this, level);
        flyingNavigation = new FlyingPathNavigation(this, level);
        return groundNavigation;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(4, new Pegasus.AvoidPlayersGoal(this));
    }

    @Override
    public PathNavigation getNavigation() {
        if (this.isPassenger() && this.getVehicle() instanceof Mob mob) {
            return mob.getNavigation();
        } else if (this.isFlying()) {
            return this.flyingNavigation;
        } else {
            return this.groundNavigation;
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (flyingTime > 0) {
            flyingTime--;
        }
        if (!isVehicle()) {
            isFlying = false;
        }
        this.setOnGround(true);
        if (isVehicle() && this.getDeltaMovement().y < -0.1D) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.95D, 1.0));
        }
        if (this.position().y > this.level().getMaxY() + 17) {
            this.hurt(this.damageSources().fellOutOfWorld(), 2.0F);
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !this.isTamed() && super.removeWhenFarAway(distanceToClosestPlayer);
    }

    @Override
    protected void randomizeAttributes(RandomSource random) {
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) health.setBaseValue(15.0F + (float) random.nextInt(8) + (float) random.nextInt(9) + 10.0F);
        AttributeInstance jump = this.getAttribute(Attributes.JUMP_STRENGTH);
        if (jump != null) jump.setBaseValue(0.4D + random.nextDouble() * 0.2D + random.nextDouble() * 0.2D + random.nextDouble() * 0.2D + 0.20F);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        double spd = (0.45D + random.nextDouble() * 0.3D + random.nextDouble() * 0.3D + random.nextDouble() * 0.3D) * 0.25D;
        if (speed != null) speed.setBaseValue(spd);
        AttributeInstance fly = this.getAttribute(Attributes.FLYING_SPEED);
        if (fly != null) fly.setBaseValue((speed != null ? speed.getBaseValue() : spd) + 1.15D);
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor worldIn, DifficultyInstance difficulty, EntitySpawnReason mobSpawnType,
                                        @Nullable SpawnGroupData spawnDataIn) {
        Variant color;
        if (spawnDataIn instanceof Horse.HorseGroupData horseData) {
            color = horseData.variant;
        } else {
            color = Util.getRandom(Variant.values(), getRandom());
            spawnDataIn = new Horse.HorseGroupData(color);
        }
        this.setVariant(color, Util.getRandom(Markings.values(), getRandom()));
        return super.finalizeSpawn(worldIn, difficulty, mobSpawnType, spawnDataIn);
    }

    @Override
    public boolean canJump() {
        return super.canJump() && flyingTime <= 0;
    }

    @Override
    public void onPlayerJump(int jumpPowerIn) {
    }

    public void flyingJump() {
        if (flyingTime <= 0 && canJump()) {
            double jump = this.getAttributeValue(Attributes.JUMP_STRENGTH);
            float jumpMotion = (float) (jump + 0.82F);
            this.push(0, jumpMotion, 0);
            this.needsSync = true;
            this.setOnGround(true);
            flyingTime = FLYING_INTERVAL;
            isFlying = true;
        }
    }

    @Override
    public void handleStartJump(int jumpPower) {
        if (!this.onGround()) {
            this.clearStanding();
        }
    }

    @Override
    public boolean isJumping() {
        return false;
    }

    public boolean isFlying() {
        final double flyingMotion = isBaby() ? 0.02D : 0.06D;
        return !this.onGround() || this.getDeltaMovement().lengthSqr() > flyingMotion;
    }

    @Override
    protected boolean omnidirectionalAirMover() {
        return true;
    }

    @Override
    protected int calculateFallDamage(double distance, float damageMultiplier) {
        return 0;
    }

    @Override
    protected void playGallopSound(SoundType sound) {
        super.playGallopSound(sound);
        if (this.random.nextInt(10) == 0) {
            this.playSound(SoundEvents.HORSE_BREATHE, sound.getVolume() * 0.6F, sound.getPitch());
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        super.getAmbientSound();
        return SoundEvents.HORSE_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        super.getDeathSound();
        return SoundEvents.HORSE_DEATH;
    }

    @Override
    protected SoundEvent getEatingSound() {
        return SoundEvents.HORSE_EAT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        super.getHurtSound(damageSourceIn);
        return SoundEvents.HORSE_HURT;
    }

    @Override
    protected SoundEvent getAngrySound() {
        super.getAngrySound();
        return SoundEvents.HORSE_ANGRY;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (!this.isBaby()) {
            if (this.isTamed() && player.isSecondaryUseActive()) {
                this.openCustomInventoryScreen(player);
                return InteractionResult.SUCCESS;
            }

            if (this.isVehicle()) {
                return super.mobInteract(player, hand);
            }

            if ((itemstack.isEmpty() && this.isTamed()) || itemstack.is(HBRegistry.ItemReg.GOLDEN_BRIDLE.get())) {
                this.doPlayerRide(player);
                return InteractionResult.SUCCESS;
            }
        }

        if (!itemstack.isEmpty()) {
            if (this.isFood(itemstack)) {
                return this.fedFood(player, itemstack);
            }

            InteractionResult actionresulttype = itemstack.interactLivingEntity(player, this, hand);
            if (actionresulttype.consumesAction()) {
                return actionresulttype;
            }

            if (!this.isTamed()) {
                this.makeMad();
                return InteractionResult.SUCCESS;
            }

            boolean isUsableSaddle = !this.isBaby() && !this.isSaddled() && itemstack.is(Items.SADDLE);
            if (this.isEquippableInSlot(itemstack, EquipmentSlot.BODY) || isUsableSaddle) {
                this.openCustomInventoryScreen(player);
                return InteractionResult.SUCCESS;
            }
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public int getMaxTemper() {
        return 150;
    }

    @Override
    public boolean canMate(final Animal otherAnimal) {
        if (otherAnimal == this) {
            return false;
        } else {
            return otherAnimal instanceof Pegasus pegasus && this.canParent() && pegasus.canParent();
        }
    }

    @Override
    @Nullable
    public AgeableMob getBreedOffspring(ServerLevel world, AgeableMob mate) {
        if (!(mate instanceof Pegasus pegasusMate)) {
            return null;
        }
        Pegasus child = HBRegistry.EntityReg.PEGASUS.get().create(world, EntitySpawnReason.BREEDING);
        if (child == null) {
            return null;
        }
        int i = this.random.nextInt(9);
        Variant coatcolors;
        if (i < 4) {
            coatcolors = this.getVariant();
        } else if (i < 8) {
            coatcolors = pegasusMate.getVariant();
        } else {
            coatcolors = Util.getRandom(Variant.values(), this.random);
        }

        int j = this.random.nextInt(5);
        Markings coattypes;
        if (j < 2) {
            coattypes = this.getMarkings();
        } else if (j < 4) {
            coattypes = pegasusMate.getMarkings();
        } else {
            coattypes = Util.getRandom(Markings.values(), this.random);
        }

        child.setVariant(coatcolors, coattypes);
        this.setOffspringAttributes(mate, child);
        return child;
    }

    @Override
    public void setPackedVariant(int packedColorsTypes) {
        this.entityData.set(VARIANT, packedColorsTypes);
    }

    @Override
    public int getPackedVariant() {
        return this.entityData.get(VARIANT);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt(KEY_VARIANT, this.getPackedVariant());
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        if (compound.getString(KEY_VARIANT).isPresent()) {
            this.setPackedVariant(compound.getIntOr(KEY_VARIANT, 0));
        }
    }

    class AvoidPlayersGoal extends AvoidEntityGoal<Player> {

        public AvoidPlayersGoal(final Pegasus pegasus) {
            super(pegasus, Player.class, 16.0F, 1.2D, 1.1D, (entity) -> !entity.isDiscrete() && !pegasus.isVehicle()
                    && (!pegasus.isTamed() || pegasus.getOwnerReference() == null || !entity.getUUID().equals(pegasus.getOwnerReference().getUUID())));
        }

        @Override
        public boolean canUse() {
            return super.canUse();
        }
    }
}

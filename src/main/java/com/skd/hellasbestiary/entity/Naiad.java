package com.skd.hellasbestiary.entity;

import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.google.common.collect.ImmutableMap;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.ai.GoToWaterGoal;
import com.skd.hellasbestiary.entity.ai.TridentRangedAttackGoal;
import com.skd.hellasbestiary.entity.ai.WaterAnimalMoveControl;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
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
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.loot.LootTable;

import javax.annotation.Nullable;

public class Naiad extends PathfinderMob implements RangedAttackMob, NeutralMob {

    protected static final EntityDataAccessor<String> DATA_VARIANT = SynchedEntityData.defineId(Naiad.class, EntityDataSerializers.STRING);
    protected static final String KEY_VARIANT = "Variant";

    protected Variant variant = Variant.RIVER;

    protected final WaterBoundPathNavigation waterNavigation;
    protected final GroundPathNavigation groundNavigation;

    protected static final UniformInt ANGER_RANGE = TimeUtil.rangeOfSeconds(4, 10);
    private long angerEndTime;
    @Nullable private EntityReference<LivingEntity> angerTarget;

    protected EntityDimensions swimmingDimensions;

    public Naiad(final EntityType<? extends Naiad> type, final Level level) {
        super(type, level);
        this.moveControl = new WaterAnimalMoveControl(this);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.waterNavigation = new WaterBoundPathNavigation(this, level);
        this.groundNavigation = new GroundPathNavigation(this, level);
        this.swimmingDimensions = EntityDimensions.scalable(0.48F, 0.48F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.ARMOR, 1.0D)
                .add(Attributes.STEP_HEIGHT, 1.2D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, Variant.OCEAN.getSerializedName());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new GoToWaterGoal(this, 1.0D, false));
        this.goalSelector.addGoal(2, new TridentRangedAttackGoal(this, 1.0D, 40, 10.0F));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.1D, false));
        this.goalSelector.addGoal(6, new AvoidEntityGoal<>(this, Satyr.class, 10.0F, 1.2D, 1.1D));
        this.goalSelector.addGoal(6, new AvoidEntityGoal<>(this, com.skd.hellasbestiary.entity.boss.Scylla.class, 10.0F, 1.2D, 1.1D));
        this.goalSelector.addGoal(6, new AvoidEntityGoal<>(this, com.skd.hellasbestiary.entity.boss.Charybdis.class, 10.0F, 1.2D, 1.1D));
        this.goalSelector.addGoal(7, new RandomSwimmingGoal(this, 0.8D, 120) {
            @Override
            public boolean canUse() {
                return Naiad.this.isInWater() && super.canUse();
            }
        });
        this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.9D) {
            @Override
            public boolean canUse() {
                return !Naiad.this.isInWater() && super.canUse();
            }
        });
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Drowned.class, false));
        this.targetSelector.addGoal(4, new ResetUniversalAngerTargetGoal<>(this, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isInWater() && this.getDeltaMovement().horizontalDistanceSqr() > 0.0012D) {
            this.setPose(Pose.SWIMMING);
        } else if (this.getPose() == Pose.SWIMMING) {
            this.setPose(Pose.STANDING);
        }
        if (!this.level().isClientSide() && this.getVariant() == Variant.OCEAN
                && this.hasEffect(HBRegistry.MobEffectReg.CURSE_OF_CIRCE)
                && this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            com.skd.hellasbestiary.entity.boss.Scylla.spawnScylla(serverLevel, this);
        }
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return (pose == Pose.SWIMMING) ? swimmingDimensions : super.getDefaultDimensions(pose);
    }

    @Override
    public void updateSwimming() {
        if (!this.level().isClientSide()) {
            if (this.isEffectiveAi() && this.isInWater()) {
                this.navigation = this.waterNavigation;
                this.setSwimming(true);
            } else {
                this.navigation = this.groundNavigation;
                this.setSwimming(false);
            }
        }
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected int decreaseAirSupply(int airSupply) {
        return airSupply;
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override
    public boolean isPushedByFluid() {
        return !this.isSwimming();
    }

    @Override
    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource source) {
        if (source.getDirectEntity() instanceof ThrownTrident && source.getEntity() != null && source.getEntity().getType() == this.getType()) {
            return true;
        }
        return super.isInvulnerableTo(level, source);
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
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        float tridentChance = (this.getVariant() == Variant.OCEAN) ? 0.55F : 0.31F;
        if (random.nextFloat() < tridentChance) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT));
        }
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

    // NeutralMob
    @Override public void startPersistentAngerTimer() { this.setTimeToRemainAngry(ANGER_RANGE.sample(this.random)); }
    @Override public void setPersistentAngerEndTime(long time) { this.angerEndTime = time; }
    @Override public long getPersistentAngerEndTime() { return this.angerEndTime; }
    @Override public void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> target) { this.angerTarget = target; }
    @Nullable @Override public EntityReference<LivingEntity> getPersistentAngerTarget() { return this.angerTarget; }

    // Variant
    public void setVariant(final Variant variantIn) {
        this.variant = variantIn;
        this.getEntityData().set(DATA_VARIANT, variantIn.getSerializedName());
    }

    public Variant getVariant() {
        return variant;
    }

    public Variant getVariantByName(final String name) {
        return Variant.getByName(name);
    }

    public Variant getRandomVariant(final RandomSource rand) {
        return Variant.getRandom(rand);
    }

    public Variant getVariantForBiome(final Holder<Biome> biome) {
        return Variant.getForBiome(biome);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key.equals(DATA_VARIANT)) {
            this.variant = getVariantByName(this.getEntityData().get(DATA_VARIANT));
        }
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putString(KEY_VARIANT, this.getEntityData().get(DATA_VARIANT));
        this.addPersistentAngerSaveData(compound);
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.setVariant(getVariantByName(compound.getStringOr(KEY_VARIANT, "")));
        this.readPersistentAngerSaveData(this.level(), compound);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor worldIn, DifficultyInstance difficultyIn, EntitySpawnReason mobType, @Nullable SpawnGroupData spawnDataIn) {
        SpawnGroupData data = super.finalizeSpawn(worldIn, difficultyIn, mobType, spawnDataIn);
        final Variant variant;
        if (mobType == EntitySpawnReason.COMMAND || mobType == EntitySpawnReason.SPAWN_ITEM_USE || mobType == EntitySpawnReason.SPAWNER || mobType == EntitySpawnReason.DISPENSER) {
            variant = getRandomVariant(getRandom());
        } else {
            variant = getVariantForBiome(worldIn.getBiome(this.blockPosition()));
        }
        this.setVariant(variant);
        populateDefaultEquipmentSlots(getRandom(), difficultyIn);
        return data;
    }

    @Override
    protected void dropFromLootTable(final ServerLevel level, final DamageSource source, final boolean playerKilled) {
        if (this.getLootTable().equals(this.getType().getDefaultLootTable())) {
            this.dropFromLootTable(level, source, playerKilled, this.getVariant().getDeathLootTable());
        } else {
            super.dropFromLootTable(level, source, playerKilled);
        }
    }

    public static class Variant implements StringRepresentable {
        public static final Variant RIVER = new Variant("river", "minecraft:is_river");
        public static final Variant OCEAN = new Variant("ocean", "minecraft:is_ocean");

        protected final String name;
        protected final TagKey<Biome> biomeTag;
        protected final ResourceKey<LootTable> deathLootTable;

        public static final ImmutableMap<String, Variant> WATER = ImmutableMap.<String, Variant>builder()
                .put(RIVER.getSerializedName(), RIVER)
                .put(OCEAN.getSerializedName(), OCEAN)
                .build();

        protected Variant(final String nameIn, final String biomeTagPath) {
            this.name = nameIn;
            this.biomeTag = TagKey.create(Registries.BIOME, Identifier.parse(biomeTagPath));
            this.deathLootTable = ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "entities/naiad/" + name));
        }

        public static Variant getForBiome(final Holder<Biome> biome) {
            for (Variant variant : WATER.values()) {
                if (biome.is(variant.biomeTag)) {
                    return variant;
                }
            }
            return Variant.RIVER;
        }

        public static Variant getRandom(final RandomSource rand) {
            int len = WATER.size();
            return len > 0 ? WATER.entrySet().asList().get(rand.nextInt(len)).getValue() : RIVER;
        }

        public static Variant getByName(final String n) {
            return WATER.getOrDefault(n, RIVER);
        }

        public TagKey<Biome> getBiome() {
            return biomeTag;
        }

        public ResourceKey<LootTable> getDeathLootTable() {
            return deathLootTable;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}

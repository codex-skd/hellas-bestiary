package com.skd.hellasbestiary.entity.monster;

import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.feline.CatSoundVariants;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RestrictSunGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.core.registries.Registries;

import javax.annotation.Nullable;

public class Drakaina extends Monster {

    private static final EntityDataAccessor<Byte> DATA_VARIANT = SynchedEntityData.defineId(Drakaina.class, EntityDataSerializers.BYTE);
    private static final String KEY_VARIANT = "Variant";
    private static final String KEY_BVARIANT = "BVariant";

    public Drakaina(final EntityType<? extends Drakaina> type, final Level worldIn) {
        super(type, worldIn);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 2.5D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new RestrictSunGoal(this));
        this.goalSelector.addGoal(2, new FleeSunGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Vex.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, Variant.GREEN.getId());
    }

    @Override
    public void aiStep() {
        if (this.isAlive()) {
            boolean flag = this.shouldBurnInDay() && this.isSunBurnTick() && !this.fireImmune();
            if (flag) {
                ItemStack itemstack = this.getItemBySlot(EquipmentSlot.HEAD);
                if (!itemstack.isEmpty()) {
                    if (itemstack.isDamageableItem()) {
                        itemstack.setDamageValue(itemstack.getDamageValue() + this.random.nextInt(2));
                        if (itemstack.getDamageValue() >= itemstack.getMaxDamage()) {
                            this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                        }
                    }
                    flag = false;
                }
                if (flag) {
                    this.igniteForSeconds(8);
                }
            }
        }
        super.aiStep();
    }

    /**
     * Same check as the private method in {@link net.minecraft.world.entity.Mob}
     */
    private boolean isSunBurnTick() {
        if (this.level().isClientSide() || !this.level().environmentAttributes().getValue(EnvironmentAttributes.MONSTERS_BURN, this.position())) {
            return false;
        }
        final float brightness = this.getLightLevelDependentMagicValue();
        final BlockPos eyePos = BlockPos.containing(this.getX(), this.getEyeY(), this.getZ());
        final boolean isProtected = this.isInWaterOrRain() || this.isInPowderSnow || this.wasInPowderSnow;
        return brightness > 0.5F && this.random.nextFloat() * 30.0F < (brightness - 0.4F) * 2.0F && !isProtected && this.level().canSeeSky(eyePos);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds().hissSound().value();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SPIDER_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.68F;
    }

    @Override
    protected void dropFromLootTable(ServerLevel level, DamageSource source, boolean playerKilled) {
        if (this.getLootTable().equals(this.getType().getDefaultLootTable())) {
            this.dropFromLootTable(level, source, playerKilled, this.getVariant().getLootTableKey());
        } else {
            super.dropFromLootTable(level, source, playerKilled);
        }
    }

    @Override
    public boolean fireImmune() {
        return getVariant() == Variant.RED || super.fireImmune();
    }

    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity entity) {
        if (super.doHurtTarget(level, entity)) {
            if (entity instanceof LivingEntity living) {
                final Variant variant = getVariant();
                switch (variant) {
                    case RED -> living.igniteForSeconds(2 + random.nextInt(4));
                    case BROWN -> living.addEffect(new MobEffectInstance(MobEffects.HUNGER, 20 * (2 + random.nextInt(5))));
                    case GREEN -> living.addEffect(new MobEffectInstance(MobEffects.POISON, 20 * (2 + random.nextInt(5))));
                }
            }
            float f = ((ServerLevel) this.level()).getCurrentDifficultyAt(this.blockPosition()).getEffectiveDifficulty();
            if (this.getMainHandItem().isEmpty() && this.isOnFire() && this.random.nextFloat() < f * 0.3F) {
                entity.igniteForSeconds(2 * (int) f);
            }
            return true;
        }
        return false;
    }

    protected boolean shouldBurnInDay() {
        return getVariant() != Variant.RED;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor worldIn, DifficultyInstance difficulty, EntitySpawnReason spawnType,
                                        @Nullable SpawnGroupData spawnDataIn) {
        final Variant variant;
        if (spawnType == EntitySpawnReason.COMMAND || spawnType == EntitySpawnReason.SPAWN_ITEM_USE || spawnType == EntitySpawnReason.SPAWNER || spawnType == EntitySpawnReason.DISPENSER) {
            variant = Variant.getRandom(getRandom());
        } else {
            variant = Variant.getForBiome(worldIn.getBiome(this.blockPosition()));
        }
        this.setVariant(variant);
        return super.finalizeSpawn(worldIn, difficulty, spawnType, spawnDataIn);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putByte(KEY_BVARIANT, getVariant().getId());
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        if (compound.getString(KEY_VARIANT).isPresent()) {
            setVariant(Variant.getByName(compound.getStringOr(KEY_VARIANT, "")));
        } else {
            setVariant(Variant.getById(compound.getByteOr(KEY_BVARIANT, (byte) 0)));
        }
    }

    public void setVariant(final Variant variant) {
        this.getEntityData().set(DATA_VARIANT, variant.getId());
    }

    public Variant getVariant() {
        return Variant.getById(this.getEntityData().get(DATA_VARIANT));
    }

    public enum Variant implements StringRepresentable {
        GREEN("green"),
        BROWN("brown"),
        RED("red");

        private final String name;
        private final ResourceKey<LootTable> lootTableKey;

        Variant(final String name) {
            this.name = name;
            this.lootTableKey = ResourceKey.create(Registries.LOOT_TABLE,
                    Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "entities/drakaina/" + name));
        }

        public static Variant getForBiome(final Holder<Biome> biome) {
            return GREEN;
        }

        public static Variant getRandom(final RandomSource rand) {
            int len = values().length;
            return values()[rand.nextInt(len)];
        }

        public static Variant getByName(final String n) {
            for (final Variant t : values()) {
                if (t.getSerializedName().equals(n)) {
                    return t;
                }
            }
            return GREEN;
        }

        public static Variant getById(final byte id) {
            return values()[Mth.clamp(id, 0, values().length - 1)];
        }

        public byte getId() {
            return (byte) this.ordinal();
        }

        public ResourceKey<LootTable> getLootTableKey() {
            return lootTableKey;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}

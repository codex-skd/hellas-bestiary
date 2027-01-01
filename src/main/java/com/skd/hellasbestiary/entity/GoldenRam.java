package com.skd.hellasbestiary.entity;

import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GoldenRam extends Sheep implements NeutralMob {

    public static final TagKey<Item> TRIGGER = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "golden_ram_trigger"));

    private static final UniformInt ANGER_RANGE = TimeUtil.rangeOfSeconds(20, 39);
    private long angerEndTime;
    private EntityReference<LivingEntity> angerTarget;

    public GoldenRam(final EntityType<? extends GoldenRam> type, final Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Sheep.createAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5D);
    }

    public static GoldenRam spawnGoldenRam(final ServerLevel level, final Player player, final Sheep sheep) {
        GoldenRam entity = HBRegistry.EntityReg.GOLDEN_RAM.get().create(level, EntitySpawnReason.TRIGGERED);
        if (entity == null) {
            return null;
        }
        entity.copyPosition(sheep);
        entity.yBodyRot = sheep.yBodyRot;
        if (sheep.hasCustomName()) {
            entity.setCustomName(sheep.getCustomName());
            entity.setCustomNameVisible(sheep.isCustomNameVisible());
        }
        entity.setPersistenceRequired();
        entity.setPortalCooldown();
        entity.setAge(sheep.getAge());
        level.addFreshEntity(entity);
        entity.finalizeSpawn(level, level.getCurrentDifficultyAt(sheep.blockPosition()), EntitySpawnReason.CONVERSION, null);
        sheep.discard();
        entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60));
        entity.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60));
        entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60));
        entity.playSound(SoundEvents.PLAYER_LEVELUP, 1.2F, 1.0F);
        return entity;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new MeleeAttackGoal(this, 1.54D, true));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(5, new ResetUniversalAngerTargetGoal<>(this, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            this.updatePersistentAnger((ServerLevel) this.level(), true);
        }
        if (this.isSheared() && !this.level().isClientSide()) {
            Sheep entity = EntityTypes.SHEEP.create(this.level(), EntitySpawnReason.TRIGGERED);
            if (entity != null) {
                entity.copyPosition(this);
                entity.yBodyRot = this.yBodyRot;
                entity.setPortalCooldown();
                entity.setColor(this.getColor());
                entity.setSheared(true);
                entity.setAge(this.getAge());
                this.level().addFreshEntity(entity);
            }
            this.discard();
        }
    }

    @Override
    public List<ItemStack> onSheared(@Nullable Player player, @Nonnull ItemStack item, Level level, BlockPos pos) {
        level.playSound(null, this, SoundEvents.SHEEP_SHEAR, player == null ? SoundSource.BLOCKS : SoundSource.PLAYERS, 1.0F, 0.8F);
        if (!level.isClientSide()) {
            this.setSheared(true);
            List<ItemStack> items = new ArrayList<>();
            items.add(new ItemStack(HBRegistry.ItemReg.GOLDEN_FLEECE.get()));
            if (this.random.nextBoolean()) {
                items.add(new ItemStack(HBRegistry.ItemReg.HORN.get()));
            }
            return items;
        }
        return Collections.emptyList();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }


    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canMate(Animal otherAnimal) {
        return false;
    }

    @Nullable
    @Override
    public Sheep getBreedOffspring(ServerLevel world, AgeableMob parentB) {
        return null;
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason mobSpawnType,
                                        @Nullable SpawnGroupData spawnDataIn) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, mobSpawnType, spawnDataIn);
        this.setColor(DyeColor.YELLOW);
        this.setBaby(false);
        return data;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        this.addPersistentAngerSaveData(compound);
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.readPersistentAngerSaveData(this.level(), compound);
    }

    @Override
    public void startPersistentAngerTimer() {
        this.setTimeToRemainAngry(ANGER_RANGE.sample(this.random));
    }

    @Override
    public void setPersistentAngerEndTime(long time) {
        this.angerEndTime = time;
    }

    @Override
    public long getPersistentAngerEndTime() {
        return this.angerEndTime;
    }

    @Override
    public void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> target) {
        this.angerTarget = target;
    }

    @Override
    public EntityReference<LivingEntity> getPersistentAngerTarget() {
        return this.angerTarget;
    }
}

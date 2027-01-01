package com.skd.hellasbestiary.entity;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.ai.SwirlGoal;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.List;

public class Whirl extends WaterAnimal {

    protected static final TagKey<Item> TRIGGER = TagKey.create(BuiltInRegistries.ITEM.key(),
            ResourceLocation.fromNamespaceAndPath(com.skd.hellasbestiary.HellasBestiary.MOD_ID, "charybdis_trigger"));

    protected static final EntityDataAccessor<Boolean> ATTRACT_MOBS = SynchedEntityData.defineId(Whirl.class, EntityDataSerializers.BOOLEAN);
    protected static final String KEY_AFFECTS_MOBS = "AttractMobs";
    protected static final String KEY_LIFE_TICKS = "LifeTicks";

    protected boolean limitedLifespan;
    protected int limitedLifeTicks;

    public Whirl(final EntityType<? extends Whirl> type, final Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.05D)
                .add(Attributes.ATTACK_DAMAGE, 0.25D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    public void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ATTRACT_MOBS, Boolean.FALSE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new Whirl.SwirlGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();

        final List<WaterAnimal> waterMobList = this.level().getEntitiesOfClass(WaterAnimal.class, this.getBoundingBox().inflate(1.0D),
                e -> e != this && e.isAlive() && e.getType() == HBRegistry.EntityReg.WHIRL.get());
        if (!waterMobList.isEmpty() && this.isAlive()) {
            if (this.level() instanceof ServerLevel serverLevel) {
                com.skd.hellasbestiary.entity.boss.Charybdis.spawnCharybdis(serverLevel, this);
            } else {
                this.discard();
            }
            return;
        }

        final List<com.skd.hellasbestiary.entity.boss.Charybdis> charybdisList = this.level().getEntitiesOfClass(com.skd.hellasbestiary.entity.boss.Charybdis.class, this.getBoundingBox().inflate(1.0D), e -> e.isAlive());
        if (!charybdisList.isEmpty() && this.isAlive()) {
            this.discard();
            return;
        }

        if (this.limitedLifespan && --this.limitedLifeTicks <= 0) {
            this.limitedLifeTicks = 20;
            this.setHealth(this.getHealth() - 1.0F);
        }

        final List<ItemEntity> itemEntityList = this.level().getEntities(EntityType.ITEM, this.getBoundingBox().inflate(1.0D, 0.0D, 1.0D),
                e -> e.isInWaterOrBubble() && e.getY() < (this.getY() + this.getBbHeight()));
        for (final ItemEntity e : itemEntityList) {
            if (this.level() instanceof ServerLevel serverLevel && !e.getItem().isEmpty() && e.getItem().is(TRIGGER)) {
                com.skd.hellasbestiary.entity.boss.Charybdis.spawnCharybdis(serverLevel, this);
                e.discard();
                return;
            }
            if (!e.hasPickUpDelay()) {
                e.discard();
            }
            if (!e.isAlive()) {
                this.playSound(SoundEvents.HOSTILE_SPLASH, 0.6F, 0.8F + this.getRandom().nextFloat() * 0.4F);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && tickCount % 3 == 0 && this.isInWaterOrBubble()) {
            final float maxY = this.getBbHeight() * 1.65F;
            float y = 0;
            final float nY = 90;
            final float dY = maxY / nY;
            final double posX = this.getX();
            final double posY = this.getY();
            final double posZ = this.getZ();
            for (float a = 0, nA = 28 + random.nextInt(4), dA = (2 * (float) Math.PI) / nA; y < maxY; a += dA) {
                final float radius = y * 0.35F;
                final float cosA = Mth.cos(a) * radius;
                final float sinA = Mth.sin(a) * radius;
                level().addParticle(ParticleTypes.BUBBLE, posX + cosA, posY + y - (maxY * 0.4), posZ + sinA, 0.0D, 0.085D, 0.0D);
                y += dY;
            }
        }
    }

    @Override
    protected void doPush(final Entity entityIn) {
        super.doPush(entityIn);
    }

    @Override
    public double getFluidJumpThreshold() {
        return getBbHeight() - 0.1D;
    }

    @Override
    public MobCategory getClassification(final boolean forSpawnCount) {
        return MobCategory.WATER_CREATURE;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return true;
    }

    @Override
    protected boolean canRide(final Entity entity) {
        return false;
    }

    @Override
    public boolean isInvulnerableTo(final DamageSource source) {
        return source.is(DamageTypeTags.IS_PROJECTILE) || super.isInvulnerableTo(source);
    }

    @Override
    protected void actuallyHurt(final DamageSource source, final float amountIn) {
        float amount = amountIn;
        if (!source.is(DamageTypeTags.BYPASSES_EFFECTS) && getAttractMobs()) {
            amount *= 0.25F;
        }
        super.actuallyHurt(source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    protected float getWaterSlowDown() {
        return 0.9F;
    }

    public void setAttractMobs(final boolean attractsMobs) {
        this.getEntityData().set(ATTRACT_MOBS, attractsMobs);
    }

    public boolean getAttractMobs() {
        return this.getEntityData().get(ATTRACT_MOBS);
    }

    public void setLimitedLife(final int life) {
        this.limitedLifespan = true;
        this.limitedLifeTicks = life;
    }

    @Override
    public ResourceKey<LootTable> getDefaultLootTable() {
        return limitedLifespan ? BuiltInLootTables.EMPTY : super.getDefaultLootTable();
    }

    @Override
    public void addAdditionalSaveData(final CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean(KEY_AFFECTS_MOBS, getAttractMobs());
        if (this.limitedLifespan) {
            compound.putInt(KEY_LIFE_TICKS, this.limitedLifeTicks);
        }
    }

    @Override
    public void readAdditionalSaveData(final CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        setAttractMobs(compound.getBoolean(KEY_AFFECTS_MOBS));
        if (compound.contains(KEY_LIFE_TICKS)) {
            setLimitedLife(compound.getInt(KEY_LIFE_TICKS));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.HOSTILE_SPLASH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.8F;
    }

    @Override
    public float getVoicePitch() {
        return 0.8F + random.nextFloat() * 0.2F;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    private static class SwirlGoal extends com.skd.hellasbestiary.entity.ai.SwirlGoal {
        private final Whirl whirl;

        public SwirlGoal(final Whirl entity) {
            super(entity, 10000, 0, 9.0D, 0.12F, false, e ->
                    e.getType() != HBRegistry.EntityReg.WHIRL.get()
                            && ((e instanceof LivingEntity && entity.getAttractMobs()) || e instanceof ItemEntity)
                            && (!(e instanceof Player)));
            this.whirl = entity;
        }

        @Override
        protected void onCollideWith(final Entity e) {
            if (whirl.getAttractMobs() && e instanceof LivingEntity) {
                e.hurt(whirl.damageSources().mobAttack(whirl), 1.0F);
            }
        }
    }
}

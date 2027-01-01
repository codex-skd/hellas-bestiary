package com.skd.hellasbestiary.entity.boss;

import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.Automaton;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class Talos extends Automaton implements Enemy {

    private final ServerBossEvent bossInfo = (ServerBossEvent) new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS).setDarkenScreen(true);

    public Talos(final EntityType<? extends Talos> type, final Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 260.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.20D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.9D)
                .add(Attributes.ARMOR, 20.0D)
                .add(Attributes.STEP_HEIGHT, 1.2D)
                .add(Attributes.TEMPT_RANGE, 10.0D);
    }

    @Override
    protected boolean isHealItem(final ItemStack itemStack) {
        return false;
    }

    @Override
    protected float getJumpPower() {
        return 1.2F * super.getJumpPower();
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return false;
    }

    public static Talos spawnTalos(final Level level, final BlockPos pos, final float yaw) {
        Talos entity = HBRegistry.EntityReg.TALOS.get().create(level, EntitySpawnReason.TRIGGERED);
        if (entity == null) {
            return null;
        }
        entity.snapTo(pos.getX() + 0.5D, pos.getY() + 0.1D, pos.getZ() + 0.5D, yaw, 0.0F);
        entity.yBodyRot = yaw;
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.addFreshEntityWithPassengers(entity);
            entity.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(pos), EntitySpawnReason.MOB_SUMMONED, null);
        } else {
            level.addFreshEntity(entity);
        }
        entity.setSpawning(true);
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, entity.getBoundingBox().inflate(25.0D))) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(player, entity);
        }
        entity.playSound(SoundEvents.WITHER_SPAWN, 1.2F, 1.0F);
        return entity;
    }

    @Override
    protected void registerAutomatonGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, false));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
    }

    @Override
    protected int getRangedAttackCooldown() {
        return 188;
    }

    @Override
    protected int getMeleeAttackCooldown() {
        return 40;
    }

    @Override
    protected double getBonusAttackKnockback() {
        return 0.92D;
    }

    @Override
    protected int getMaxSpawnTime() {
        return 94;
    }

    @Override
    protected int getMaxShootTime() {
        return 80;
    }

    @Override
    public float getMaxShootingAngle() {
        return -0.98F;
    }

    @Override
    public MobCategory getClassification(boolean forSpawnCount) {
        return MobCategory.MONSTER;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public boolean removeWhenFarAway(final double disToPlayer) {
        return false;
    }

    @Override
    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource source) {
        return source.is(net.minecraft.tags.DamageTypeTags.WITCH_RESISTANT_TO) || source.getDirectEntity() instanceof AbstractArrow || super.isInvulnerableTo(level, source);
    }

    @Override
    protected float getSoundVolume() {
        return 1.8F;
    }

    @Override
    public float getVoicePitch() {
        return 0.6F + random.nextFloat() * 0.25F;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossInfo.addPlayer(player);
        this.bossInfo.setVisible(HBConfig.CONFIG.showCretanBossBar());
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossInfo.removePlayer(player);
    }
}

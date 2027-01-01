package com.skd.hellasbestiary.entity;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.block.PalladiumLightBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class Palladium extends LivingEntity {

    public long lastHit;

    public Palladium(final EntityType<? extends Palladium> entityType, final Level world) {
        super(entityType, world);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0F);
    }

    public static Palladium createPalladium(final Level level, final BlockPos pos, final Direction facing) {
        final Palladium entity = HBRegistry.EntityReg.PALLADIUM.get().create(level, EntitySpawnReason.TRIGGERED);
        final float f = facing.toYRot();
        entity.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        entity.setYRot(f);
        entity.setXRot(0.0F);
        entity.yHeadRot = f;
        entity.yBodyRot = f;
        return entity;
    }

    @Override
    public void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
    }

    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
    }

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(final Entity entityIn) {
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public boolean attackable() {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void kill(final ServerLevel level) {
        this.remove(RemovalReason.KILLED);
    }

    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float amount) {
        if (!this.level().isClientSide() && !this.isRemoved()) {
            if (damageSources().fellOutOfWorld().equals(source)) {
                this.kill(level);
                return false;
            } else if (!this.isInvulnerableTo(level, source)) {
                if (source.is(DamageTypeTags.IS_EXPLOSION)) {
                    this.brokenByAnything(source);
                    this.kill(level);
                    return false;
                } else if (damageSources().inFire().equals(source)) {
                    if (this.isOnFire()) {
                        this.causeDamage(source, 0.15F);
                    } else {
                        this.igniteForSeconds(5);
                    }
                    return false;
                } else if (damageSources().onFire().equals(source) && this.getHealth() > 0.5F) {
                    this.causeDamage(source, 4.0F);
                    return false;
                } else {
                    final boolean flag = source.getDirectEntity() instanceof AbstractArrow;
                    final boolean flag1 = flag && ((AbstractArrow) source.getDirectEntity()).getPierceLevel() > 0;
                    final boolean flag2 = "player".equals(source.getMsgId());
                    if (!flag2 && !flag) {
                        return false;
                    } else if (source.getEntity() instanceof Player && !((Player) source.getEntity()).getAbilities().mayBuild) {
                        return false;
                    } else if (source.isCreativePlayer()) {
                        this.playBrokenSound();
                        this.showBreakingParticles();
                        this.kill(level);
                        return flag1;
                    } else {
                        final long i = this.level().getGameTime();
                        if (i - this.lastHit > 5L && !flag) {
                            this.level().broadcastEntityEvent(this, (byte) 32);
                            this.lastHit = i;
                        } else {
                            this.brokenByPlayer(source);
                            this.showBreakingParticles();
                            this.kill(level);
                        }
                        return true;
                    }
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    @Override
    public ItemStack getItemBySlot(final EquipmentSlot slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItemSlot(final EquipmentSlot slot, final ItemStack stack) {
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide() && tickCount % 4 == 1) {
            final BlockPos posIn = getOnPos().above();
            final BlockState blockIn = level().getBlockState(posIn);
            if ((blockIn.isAir() || !blockIn.getFluidState().isEmpty())
                    && !HBRegistry.BlockReg.PALLADIUM_LIGHT.get().defaultBlockState().is(blockIn.getBlock())) {
                final boolean waterlogged = blockIn.getFluidState().isSource() && blockIn.getFluidState().is(FluidTags.WATER);
                final BlockState lightBlock = HBRegistry.BlockReg.PALLADIUM_LIGHT.get()
                        .defaultBlockState()
                        .setValue(PalladiumLightBlock.LEVEL, 11)
                        .setValue(PalladiumLightBlock.WATERLOGGED, waterlogged);
                level().setBlock(posIn, lightBlock, Block.UPDATE_ALL);
            }
        }
    }

    private void showBreakingParticles() {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
                    this.getX(), this.getY(0.66D), this.getZ(), 10,
                    (double) (this.getBbWidth() / 4.0F), (double) (this.getBbHeight() / 4.0F),
                    (double) (this.getBbWidth() / 4.0F), 0.05D);
        }
    }

    private void causeDamage(final DamageSource source, final float amount) {
        float f = this.getHealth();
        f = f - amount;
        if (f <= 0.5F) {
            this.brokenByAnything(source);
            this.kill((ServerLevel) this.level());
        } else {
            this.setHealth(f);
        }
    }

    private void brokenByPlayer(final DamageSource source) {
        final ItemStack altarItem = new ItemStack(HBRegistry.ItemReg.PALLADIUM.get());
        Block.popResource(level(), blockPosition().above(), altarItem);
        this.brokenByAnything(source);
    }

    private void brokenByAnything(final DamageSource source) {
        this.playBrokenSound();
        if (this.level() instanceof ServerLevel serverLevel) {
            this.dropAllDeathLoot(serverLevel, source);
        }
    }

    private void playBrokenSound() {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.STONE_BREAK, this.getSoundSource(), 1.0F, 1.0F);
    }

    @Override
    public void addAdditionalSaveData(final ValueOutput compound) {
        super.addAdditionalSaveData(compound);
    }

    @Override
    public void readAdditionalSaveData(final ValueInput compound) {
        super.readAdditionalSaveData(compound);
    }

    @Override
    public void refreshDimensions() {
        final double d0 = this.getX();
        final double d1 = this.getY();
        final double d2 = this.getZ();
        super.refreshDimensions();
        this.setPos(d0, d1, d2);
    }
}

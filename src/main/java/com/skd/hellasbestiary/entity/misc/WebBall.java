package com.skd.hellasbestiary.entity.misc;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.monster.BabySpider;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class WebBall extends ThrowableItemProjectile {

    protected static final net.minecraft.network.syncher.EntityDataAccessor<Byte> TYPE =
            net.minecraft.network.syncher.SynchedEntityData.defineId(WebBall.class, net.minecraft.network.syncher.EntityDataSerializers.BYTE);
    protected static final String KEY_TYPE = "WebType";

    public static final byte WEB = 1;
    public static final byte SPIDER = 2;
    public static final byte ITEM = 4;

    public WebBall(final EntityType<? extends WebBall> entityType, final Level level) {
        super(entityType, level);
    }

    private WebBall(final Level level, final LivingEntity thrower) {
        super(HBRegistry.EntityReg.WEB_BALL.get(), thrower, level);
    }

    private WebBall(final Level level, final double x, final double y, final double z) {
        super(HBRegistry.EntityReg.WEB_BALL.get(), x, y, z, level);
    }

    public static WebBall create(final Level level, final double x, final double y, final double z) {
        return new WebBall(level, x, y, z);
    }

    public static WebBall create(final Level level, final LivingEntity thrower) {
        return new WebBall(level, thrower);
    }

    @Override
    protected Item getDefaultItem() {
        return HBRegistry.ItemReg.WEB_BALL.get();
    }

    @Override
    protected void defineSynchedData(final net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TYPE, WEB);
    }

    @Override
    protected void onHitEntity(final EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        onWebImpact(hitResult, hitResult.getLocation());
        discard();
    }

    @Override
    protected void onHitBlock(final BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
        onWebImpact(hitResult, hitResult.getLocation());
        discard();
    }

    @Override
    protected void onHit(final HitResult hitResult) {
        if (this.level().isClientSide() || !this.isAlive()) {
            return;
        }
        if (hitResult.getType() == HitResult.Type.BLOCK
                && level().getBlockState(BlockPos.containing(hitResult.getLocation())).is(Blocks.COBWEB)) {
            return;
        }
        super.onHit(hitResult);
    }

    @Override
    public void tick() {
        final Entity entity = getOwner();
        if (entity instanceof Player && !entity.isAlive()) {
            discard();
        } else {
            super.tick();
        }
    }

    @Override
    public Entity changeDimension(final DimensionTransition transition) {
        final Entity entity = this.getOwner();
        if (entity != null && entity.level().dimension() != transition.newLevel().dimension()) {
            setOwner(null);
        }
        return super.changeDimension(transition);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.08D;
    }

    @Override
    public void makeStuckInBlock(final BlockState blockState, final Vec3 stuckSpeedMultiplier) {
        if (!blockState.is(Blocks.COBWEB)) {
            super.makeStuckInBlock(blockState, stuckSpeedMultiplier);
        }
    }

    @Override
    public void readAdditionalSaveData(final CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setWebType(tag.getByte(KEY_TYPE));
    }

    @Override
    public void addAdditionalSaveData(final CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte(KEY_TYPE, getWebType());
    }

    protected void onWebImpact(final HitResult raytrace, final Vec3 webPos) {
        if (level().isClientSide()) {
            return;
        }
        final BlockPos hitPos = BlockPos.containing(webPos);
        final byte type = getWebType();
        if (type == 0) {
            spawnAtLocation(new ItemStack(Items.STRING));
            return;
        }
        if (hasWeb(type) && level().isEmptyBlock(hitPos)) {
            level().setBlockAndUpdate(hitPos, Blocks.COBWEB.defaultBlockState());
        }
        if (hasSpider(type)) {
            BabySpider spider = HBRegistry.EntityReg.BABY_SPIDER.get().create(level());
            if (spider != null) {
                spider.moveTo(webPos.x, webPos.y, webPos.z, this.getYRot(), 0.0F);
                level().addFreshEntity(spider);
            }
        }
        if (hasItem(type) && this.level() instanceof final ServerLevel serverLevel) {
            final ResourceKey<LootTable> resourcelocation = getType().getDefaultLootTable();
            final LootTable loottable = serverLevel.getServer().reloadableRegistries().getLootTable(resourcelocation);
            final LootParams.Builder lootcontext$builder = new LootParams.Builder(serverLevel)
                    .withParameter(LootContextParams.THIS_ENTITY, this)
                    .withParameter(LootContextParams.ORIGIN, webPos)
                    .withParameter(LootContextParams.DAMAGE_SOURCE, damageSources().fall())
                    .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, getOwner())
                    .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, getOwner());
            final LootParams ctx = lootcontext$builder.create(LootContextParamSets.ENTITY);
            loottable.getRandomItems(ctx).forEach(this::spawnAtLocation);
        }
    }

    public void setWebType(final byte b) {
        getEntityData().set(TYPE, b);
    }

    public byte getWebType() {
        return getEntityData().get(TYPE);
    }

    public byte setWebType(final boolean web, final boolean spider, final boolean item) {
        byte type = 0;
        if (web) type = (byte) (type | WEB);
        if (spider) type = (byte) (type | SPIDER);
        if (item) type = (byte) (type | ITEM);
        setWebType(type);
        return type;
    }

    public boolean hasWeb(final byte webType) {
        return (webType & WEB) != 0;
    }

    public boolean hasSpider(final byte webType) {
        return (webType & SPIDER) != 0;
    }

    public boolean hasItem(final byte webType) {
        return (webType & ITEM) != 0;
    }
}

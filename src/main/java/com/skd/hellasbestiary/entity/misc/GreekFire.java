package com.skd.hellasbestiary.entity.misc;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.block.OliveOilBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class GreekFire extends ThrowableItemProjectile {

    public GreekFire(final EntityType<? extends GreekFire> entityType, final Level level) {
        super(entityType, level);
    }

    private GreekFire(final Level level, final LivingEntity thrower) {
        super(HBRegistry.EntityReg.GREEK_FIRE.get(), thrower, level, new ItemStack(HBRegistry.ItemReg.GREEK_FIRE.get()));
    }

    private GreekFire(final Level level, final double x, final double y, final double z) {
        super(HBRegistry.EntityReg.GREEK_FIRE.get(), x, y, z, level, new ItemStack(HBRegistry.ItemReg.GREEK_FIRE.get()));
    }

    public static GreekFire create(final Level level, final double x, final double y, final double z) {
        return new GreekFire(level, x, y, z);
    }

    public static GreekFire create(final Level level, final LivingEntity thrower) {
        return new GreekFire(level, thrower);
    }

    @Override
    protected Item getDefaultItem() {
        return HBRegistry.ItemReg.GREEK_FIRE.get();
    }

    @Override
    protected void onHitEntity(final EntityHitResult raytrace) {
        super.onHitEntity(raytrace);
        causeExplosion(raytrace.getLocation());
    }

    @Override
    protected void onHit(final HitResult raytrace) {
        super.onHit(raytrace);
        if (!this.level().isClientSide() && level() instanceof final ServerLevel serverLevel && this.isAlive()) {
            causeExplosion(raytrace.getLocation());
            discard();
        }
    }

    protected void causeExplosion(final Vec3 vec) {
        final float size = 1.25F;
        final float size2 = size * 1.5F;
        this.level().explode(this.getOwner(), damageSources().onFire(), null, vec.x, vec.y, vec.z, size, false, Level.ExplosionInteraction.NONE);
            final BlockState oilBlock = HBRegistry.BlockReg.OLIVE_OIL.get().defaultBlockState().setValue(OliveOilBlock.LIT, true);
            final BlockState waterloggedOilBlock = oilBlock.setValue(OliveOilBlock.WATERLOGGED, true);
        final BlockPos origin = BlockPos.containing(vec);
        final BlockPos.MutableBlockPos pos = origin.mutable();
        BlockState state;
        for (float x = -size2; x < size2; x++) {
            for (float y = -size2; y < size2; y++) {
                for (float z = -size2; z < size2; z++) {
                    pos.setWithOffset(origin, Mth.floor(x), Mth.floor(y), Mth.floor(z));
                    if (level().getRandom().nextInt(3) > 0) {
                        state = level().getBlockState(pos);
                        if (state.canBeReplaced() && level().getBlockState(pos.below()).isSolidRender()) {
                            this.level().setBlockAndUpdate(pos, oilBlock);
                        } else if (level().getBlockState(pos).getFluidState().is(FluidTags.WATER) && level().isEmptyBlock(pos.above())) {
                            this.level().setBlockAndUpdate(pos, waterloggedOilBlock);
                            this.level().setBlock(pos.above(), Blocks.SOUL_FIRE.defaultBlockState(), 2);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void tick() {
        final HitResult raytraceresult = level().clip(new ClipContext(
                this.position().add(-0.1D, -0.1D, -0.1D), this.position().add(0.1D, 0.1D, 0.1D),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, this));
        if (raytraceresult.getType() == HitResult.Type.BLOCK) {
            onHit(raytraceresult);
        } else {
            super.tick();
        }
    }

    @Override
    protected double getDefaultGravity() {
        return 0.09D;
    }

    @Override
    public Entity teleport(final TeleportTransition transition) {
        final Entity entity = this.getOwner();
        if (entity != null && entity.level().dimension() != transition.newLevel().dimension()) {
            setOwner((Entity) null);
        }
        return super.teleport(transition);
    }
}

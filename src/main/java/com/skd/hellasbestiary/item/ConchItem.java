package com.skd.hellasbestiary.item;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.EnvironmentAttributes;
import com.skd.hellasbestiary.HBConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class ConchItem extends Item {

    public ConchItem(final Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack item = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            final BlockHitResult raytrace = HBItemUtil.raytraceFromEntity(player, 32.0F, ClipContext.Fluid.SOURCE_ONLY);
            BlockPos hitPos = BlockPos.containing(raytrace.getLocation());
            if (raytrace.getType() == HitResult.Type.BLOCK) {
                BlockState hitBlock = level.getBlockState(hitPos);
                if (!hitBlock.isAir() && !(hitBlock.getBlock() instanceof BucketPickup)) {
                    hitPos = hitPos.relative(raytrace.getDirection());
                }
                hitBlock = level.getBlockState(hitPos);
                final FluidState hitFluid = level.getFluidState(hitPos);
                if (hitFluid.isEmpty() || !hitFluid.isSource()) {
                    placeWater(level, hitBlock, hitFluid, hitPos, player);
                } else {
                    takeWater(level, hitBlock, hitFluid, hitPos, player);
                }
                player.getCooldowns().addCooldown(item, 10);
                final int damage = HBConfig.CONFIG.CONCH_DURABILITY_ON_USE.get();
                if (!player.isCreative() && damage > 0) {
                    item.hurtAndBreak(damage, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static boolean placeWater(final Level level, final BlockState hitBlock, final FluidState hitFluid,
                                      final BlockPos hitPos, final Player player) {
        if (level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, hitPos)) {
            final int i = hitPos.getX();
            final int j = hitPos.getY();
            final int k = hitPos.getZ();
            level.playSound(player, hitPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F,
                    2.6F + (player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.8F);
            for (int l = 0; l < 8; ++l) {
                level.addParticle(ParticleTypes.LARGE_SMOKE, (double) i + Math.random(), (double) j + Math.random(),
                        (double) k + Math.random(), 0.0D, 0.0D, 0.0D);
            }
            return false;
        } else if (hitBlock.getBlock() instanceof LiquidBlockContainer liquidBlockContainer
                && liquidBlockContainer.canPlaceLiquid(player, level, hitPos, hitBlock, Fluids.WATER)) {
            liquidBlockContainer.placeLiquid(level, hitPos, hitBlock, Fluids.WATER.getSource(false));
            level.playSound(player, hitPos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            return true;
        } else {
            if (!level.isClientSide() && hitBlock.canBeReplaced(Fluids.WATER) && !hitBlock.liquid()) {
                level.destroyBlock(hitPos, true);
            }
            if (!level.setBlock(hitPos, Fluids.WATER.defaultFluidState().createLegacyBlock(), 11)
                    && !hitFluid.isSource()) {
                return false;
            } else {
                level.playSound(player, hitPos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                return true;
            }
        }
    }

    private static boolean takeWater(final Level level, final BlockState hitBlock, final FluidState hitFluid,
                                     final BlockPos hitPos, final Player player) {
        if (hitBlock.getBlock() instanceof BucketPickup bucketpickup
                && level.mayInteract(player, hitPos)
                && player.mayUseItemAt(hitPos, null, player.getItemInHand(player.getUsedItemHand()))
                && hitFluid.is(FluidTags.WATER)) {
            final ItemStack result = bucketpickup.pickupBlock(player, level, hitPos, hitBlock);
            if (!result.isEmpty()) {
                bucketpickup.getPickupSound().ifPresent((sound) -> player.playSound(sound, 1.0F, 1.0F));
                level.gameEvent(player, GameEvent.FLUID_PICKUP, hitPos);
                return true;
            }
        }
        return false;
    }
}

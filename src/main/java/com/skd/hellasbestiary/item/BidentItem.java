package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.enchantment.HBEnchantments;
import com.skd.hellasbestiary.entity.Sparti;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * A two-pronged spear that can summon Sparti when enchanted with Raising.
 *
 * <p>When thrown with the Raising enchantment, the bident is not hurled;
 * instead, a Sparti rises from the ground at the location the thrower is
 * looking at, at the cost of heavy tool damage.</p>
 */
public class BidentItem extends SpearItem {

    public BidentItem(final Tier tier, final net.minecraft.world.item.Item.Properties properties) {
        super(tier, 0.75F, properties, 4);
    }

    @Override
    protected void throwSpear(final Level level, final Player thrower, final ItemStack stack) {
        // Special behavior when enchanted with Raising
        if (HBConfig.CONFIG.RAISING_ENABLED.get()
                && HBEnchantments.getLevel(stack, level, HBEnchantments.RAISING) > 0
                && level instanceof ServerLevel serverLevel) {
            // Attempt to spawn a Sparti where the player is looking
            final HitResult raytrace = HBItemUtil.raytraceFromEntity(thrower, (float) thrower.blockInteractionRange());
            if (raytrace.getType() != HitResult.Type.MISS) {
                stack.hurtAndBreak(25, thrower, LivingEntity.getSlotForHand(thrower.getUsedItemHand()));
                // spawn a sparti and set location
                final Sparti sparti = HBRegistry.EntityReg.SPARTI.get().create(level);
                if (sparti != null) {
                    sparti.setPos(raytrace.getLocation().x(), raytrace.getLocation().y(), raytrace.getLocation().z());
                    sparti.yBodyRot = Mth.wrapDegrees(thrower.getYRot() + 180.0F);
                    sparti.setLimitedLife(HBConfig.CONFIG.RAISING_SPARTI_LIFESPAN.get() * 20);
                    thrower.playSound(SoundEvents.LAVA_EXTINGUISH, 0.8F, 0.9F + thrower.getRandom().nextFloat() * 0.2F);
                    serverLevel.addFreshEntity(sparti);
                    // entity data on spawn
                    sparti.tame(thrower);
                    sparti.setSpawning();
                    sparti.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(BlockPos.containing(raytrace.getLocation())),
                            MobSpawnType.MOB_SUMMONED, null);
                }
            }
        } else {
            // Default behavior when not enchanted
            super.throwSpear(level, thrower, stack);
        }
    }
}

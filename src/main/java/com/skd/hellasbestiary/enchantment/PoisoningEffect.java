package com.skd.hellasbestiary.enchantment;

import com.mojang.serialization.MapCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

/**
 * Custom effect for the Poisoning enchantment.
 *
 * <p>When the wearer is hurt, has a chance to poison the attacker and damage
 * the enchanted armor piece.</p>
 */
public record PoisoningEffect() implements EnchantmentEntityEffect {

    public static final MapCodec<PoisoningEffect> CODEC = MapCodec.unit(new PoisoningEffect());

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }

    @Override
    public void apply(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse enchantedItem,
                      final Entity entity, final Vec3 origin) {
        if (enchantmentLevel <= 0) {
            return;
        }
        final LivingEntity wearer = enchantedItem.owner();
        if (wearer == null) {
            return;
        }
        final RandomSource rand = wearer.getRandom();
        if (rand.nextFloat() >= 0.15F * enchantmentLevel) {
            return;
        }
        if (entity instanceof LivingEntity attacker) {
            attacker.addEffect(new MobEffectInstance(MobEffects.POISON, getDuration(enchantmentLevel, rand), enchantmentLevel - 1));
        }
        enchantedItem.itemStack().hurtAndBreak(2, wearer, enchantedItem.inSlot());
    }

    private static int getDuration(final int level, final RandomSource rand) {
        if (level > 5) {
            return 200;
        }
        return (level * 2 + rand.nextInt(3)) * 20;
    }
}

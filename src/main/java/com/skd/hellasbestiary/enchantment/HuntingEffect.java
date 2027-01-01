package com.skd.hellasbestiary.enchantment;

import com.mojang.serialization.MapCodec;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

/**
 * Custom effect for the Hunting enchantment.
 *
 * <p>Has a chance to instantly kill (armor-bypassing magic damage) most animals.
 * Bosses (c:bosses) are exempt.</p>
 */
public record HuntingEffect() implements EnchantmentEntityEffect {

    public static final MapCodec<HuntingEffect> CODEC = MapCodec.unit(new HuntingEffect());

    private static final TagKey<net.minecraft.world.entity.EntityType<?>> BOSSES =
            TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("c", "bosses"));

    private static final ResourceKey<DamageType> HUNTING_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "hunting"));

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }

    @Override
    public void apply(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse enchantedItem,
                      final Entity entity, final Vec3 origin) {
        if (!(entity instanceof Animal animal) || !(enchantedItem.owner() instanceof LivingEntity attacker)) {
            return;
        }
        if (!animal.canChangeDimensions(level, level) || animal.getType().is(BOSSES)) {
            return;
        }
        if (attacker.getRandom().nextFloat() >= 0.30F + 0.15F * enchantmentLevel) {
            return;
        }
        final float amount = Math.min(99.0F, (animal.getMaxHealth() + animal.getArmorValue()) * 1.25F);
        final Holder<DamageType> damageType = level.registryAccess()
                .lookupOrThrow(Registries.DAMAGE_TYPE)
                .getOrThrow(HUNTING_DAMAGE);
        final DamageSource source = new DamageSource(damageType, attacker);
        animal.hurt(source, amount);
    }
}

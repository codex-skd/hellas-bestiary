package com.skd.hellasbestiary.enchantment;

import com.mojang.serialization.MapCodec;
import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Custom effect for the Smashing enchantment.
 *
 * <p>When attacking with a club, knocks nearby grounded mobs into the air and
 * applies either the Stunned effect or (if the config nerf is enabled) Slowness
 * and Weakness.</p>
 */
public record SmashingEffect() implements EnchantmentEntityEffect {

    public static final MapCodec<SmashingEffect> CODEC = MapCodec.unit(new SmashingEffect());

    private static final TagKey<Item> CLUB = TagKey.create(
            net.minecraft.core.registries.Registries.ITEM,
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(com.skd.hellasbestiary.HellasBestiary.MOD_ID, "enchantable/club"));

    private static final TagKey<EntityType<?>> BOSSES =
            TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("c", "bosses"));

    private static final double BASE_RANGE = 2.0D;

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }

    @Override
    public void apply(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse enchantedItem,
                      final Entity entity, final Vec3 origin) {
        final LivingEntity attacker = enchantedItem.owner();
        if (attacker == null) {
            return;
        }
        final ItemStack mainHand = attacker.getMainHandItem();
        if (!mainHand.is(CLUB)) {
            return;
        }
        if (attacker instanceof Player player && player.getCooldowns().isOnCooldown(mainHand.getItem())) {
            return;
        }
        final double range = BASE_RANGE + 1.5D * enchantmentLevel;
        final Vec3 facing = Vec3.directionFromRotation(attacker.getRotationVector()).normalize();
        final AABB aabb = new AABB(entity.blockPosition().above())
                .inflate(range, BASE_RANGE, range)
                .move(facing.scale(range));
        level.getEntities(attacker, aabb).forEach(e -> useSmashAttack(level, attacker, e, enchantmentLevel));
        if (attacker instanceof Player player) {
            player.getCooldowns().addCooldown(mainHand.getItem(), Mth.ceil(player.getCurrentItemAttackStrengthDelay()));
        }
    }

    private static void useSmashAttack(final ServerLevel level, final LivingEntity user, final Entity target, final int enchantmentLevel) {
        if (target.onGround() && !isExemptFromSmashAttack(level, target)) {
            target.push(0.0D, 0.35D + (0.05D * enchantmentLevel), 0.0D);
            target.hurt(user.damageSources().mobAttack(user), 0.25F);
            if (target instanceof LivingEntity livingTarget) {
                final int duration = 40 + enchantmentLevel * 20;
                if (HBConfig.CONFIG.SMASHING_NERF.get()) {
                    livingTarget.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 0));
                    livingTarget.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 0));
                } else {
                    final Holder<net.minecraft.world.effect.MobEffect> stunned = HBRegistry.MobEffectReg.STUNNED.getHolder().orElse(null);
                    if (stunned != null) {
                        livingTarget.addEffect(new MobEffectInstance(stunned, duration, 0));
                    } else {
                        livingTarget.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 0));
                    }
                }
            }
        }
    }

    private static boolean isExemptFromSmashAttack(final ServerLevel level, final Entity entity) {
        return !entity.canChangeDimensions(level, level)
                || entity.getType().is(BOSSES)
                || entity.isSpectator()
                || entity.isNoGravity()
                || (entity instanceof Player player && player.isCreative());
    }
}

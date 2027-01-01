package com.skd.hellasbestiary.util;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.Elpis;
import com.skd.hellasbestiary.entity.monster.Drakaina;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.feline.CatVariants;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Handles the randomized outcomes of opening a Mysterious Box.
 *
 * <p>Java port of the original Greek Fantasy 1.19.2 data-driven implementation
 * (data/greekfantasy/functions/mysterious_box), with one outcome method per
 * original .mcfunction file. Each outcome runs at the box center plus 0.35 Y,
 * using the opening player as fallback for player-relative targets.
 * Afterwards, an Elpis is spawned with the configured percent chance.</p>
 */
public final class MysteriousBoxManager {

    /** Original Greek Fantasy {@code Elpis.wanderDistance}. */
    private static final int ELPIS_WANDER_DISTANCE = 8;

    private static final Consumer<Mob> NO_SETUP = mob -> {
    };

    private static final List<Outcome> OUTCOMES = List.of(
            MysteriousBoxManager::giveSuspiciousStew,
            MysteriousBoxManager::summonBees,
            MysteriousBoxManager::summonBlaze,
            MysteriousBoxManager::summonChicken,
            MysteriousBoxManager::summonDrakaina,
            MysteriousBoxManager::summonEmpusa,
            MysteriousBoxManager::summonEndermite,
            MysteriousBoxManager::summonHusk,
            MysteriousBoxManager::summonIllagers,
            MysteriousBoxManager::summonLightning,
            MysteriousBoxManager::summonMagmaCubes,
            MysteriousBoxManager::summonOrthus,
            MysteriousBoxManager::summonScarecrow,
            MysteriousBoxManager::summonShade,
            MysteriousBoxManager::summonShadeAndEnderman,
            MysteriousBoxManager::summonSkeleton,
            MysteriousBoxManager::summonSkeletonHorse,
            MysteriousBoxManager::summonSpiders,
            MysteriousBoxManager::summonSpiders2,
            MysteriousBoxManager::summonStrays,
            MysteriousBoxManager::summonWitches,
            MysteriousBoxManager::summonZombie,
            MysteriousBoxManager::summonZombifiedHoglin);

    private MysteriousBoxManager() {
    }

    /**
     * Runs a random mysterious box outcome at the given position and
     * (with the configured percent chance) spawns an Elpis as well.
     *
     * @return false when called on the client side, true otherwise
     */
    public static boolean onBoxOpened(final Level level, final Player playerIn, final BlockState state, final BlockPos pos) {
        if (level instanceof ServerLevel serverLevel) {
            final Vec3 vec = Vec3.atCenterOf(pos).add(0, 0.35D, 0);
            OUTCOMES.get(serverLevel.getRandom().nextInt(OUTCOMES.size())).run(serverLevel, playerIn, vec);
            // percent chance to spawn Elpis as well
            if (level.getRandom().nextFloat() * 100.0F < HBConfig.CONFIG.ELPIS_SPAWN_CHANCE.get()) {
                addElpis(level, pos);
            }
            return true;
        }
        return false;
    }

    public static void addElpis(final Level level, final BlockPos pos) {
        final Elpis entity = HBRegistry.EntityReg.ELPIS.get().create(level, EntitySpawnReason.TRIGGERED);
        if (entity != null) {
            entity.snapTo(pos.getX() + 0.5D, pos.getY() + 0.85D, pos.getZ() + 0.5D, 0.0F, 0.0F);
            entity.setHomeTo(pos.above(), ELPIS_WANDER_DISTANCE);
            level.addFreshEntity(entity);
        }
    }

    //// outcomes (one per original .mcfunction) ////

    private static void giveSuspiciousStew(final ServerLevel level, final Player player, final Vec3 pos) {
        // drop two suspicious_stew items
        dropItem(level, pos, createSuspiciousStew(new SuspiciousStewEffects.Entry(MobEffects.WITHER, 160)));
        dropItem(level, pos, createSuspiciousStew(
                new SuspiciousStewEffects.Entry(MobEffects.REGENERATION, 160),
                new SuspiciousStewEffects.Entry(MobEffects.ABSORPTION, 160)));
    }

    private static void summonBees(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon several angry bees and a couple vexes at this location
        final Player target = getNearestPlayer(level, player, pos);
        final UUID targetId = target != null ? target.getUUID() : null;
        for (int i = 0; i < 3; i++) {
            spawnMob(level, EntityTypes.BEE, pos, bee -> {
                bee.setTimeToRemainAngry(3000);
                bee.setPersistentAngerTarget(EntityReference.of(targetId));
            });
        }
        for (int i = 0; i < 2; i++) {
            spawnMob(level, EntityTypes.VEX, pos, vex -> vex.setLimitedLife(800));
        }
    }

    private static void summonBlaze(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon blazes on invisible bats at this location
        for (int i = 0; i < 2; i++) {
            final Bat bat = spawnMob(level, EntityTypes.BAT, pos, mob -> {
                mob.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 9999, 0));
                mob.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 9999, 0));
            });
            final Blaze blaze = spawnMob(level, EntityTypes.BLAZE, pos, NO_SETUP);
            if (bat != null && blaze != null) {
                blaze.startRiding(bat, true, true);
            }
        }
    }

    private static void summonChicken(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon chicken and silverfish at this location
        final Chicken chicken = spawnMob(level, EntityTypes.CHICKEN, pos, NO_SETUP);
        final Zombie babyZombie = spawnMob(level, EntityTypes.ZOMBIE, pos, zombie -> {
            zombie.setBaby(true);
            zombie.setPersistenceRequired();
        });
        if (chicken != null && babyZombie != null) {
            babyZombie.startRiding(chicken, true, true);
        }
        spawnMob(level, EntityTypes.SILVERFISH, pos, NO_SETUP);
        spawnMob(level, EntityTypes.SILVERFISH, pos, NO_SETUP);
        dropItem(level, pos, new ItemStack(Items.EGG, 1));
    }

    private static void summonDrakaina(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon a drakaina at this location
        spawnMob(level, HBRegistry.EntityReg.DRAKAINA.get(), pos, drakaina -> drakaina.setVariant(Drakaina.Variant.BROWN));
        spawnMob(level, HBRegistry.EntityReg.DRAKAINA.get(), pos, drakaina -> drakaina.setVariant(Drakaina.Variant.RED));
    }

    private static void summonEmpusa(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon an empusa at this location
        spawnMob(level, HBRegistry.EntityReg.EMPUSA.get(), pos, NO_SETUP);
    }

    private static void summonEndermite(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon endermites and silverfish at this location
        for (int i = 0; i < 3; i++) {
            spawnMob(level, EntityTypes.ENDERMITE, pos, NO_SETUP);
        }
        for (int i = 0; i < 2; i++) {
            spawnMob(level, EntityTypes.SILVERFISH, pos, NO_SETUP);
        }
        dropItem(level, pos, new ItemStack(Items.ENDER_PEARL, 8));
        dropItem(level, pos, new ItemStack(Items.CHORUS_FRUIT, 2));
        dropItem(level, pos, new ItemStack(Items.POPPED_CHORUS_FRUIT, 1));
    }

    private static void summonHusk(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon husks and give player poison effect
        for (int i = 0; i < 2; i++) {
            spawnMob(level, EntityTypes.HUSK, pos, NO_SETUP);
        }
        giveEffect(level, player, pos, MobEffects.POISON, 12, 0);
        dropItem(level, pos, new ItemStack(Items.PAPER, 6));
        dropItem(level, pos, new ItemStack(Items.HONEY_BOTTLE, 1));
        dropItem(level, pos, new ItemStack(Items.ROTTEN_FLESH, 14));
    }

    private static void summonIllagers(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon illagers at this location
        spawnMob(level, EntityTypes.ILLUSIONER, pos, NO_SETUP);
        spawnMob(level, EntityTypes.VINDICATOR, pos, NO_SETUP);
        dropItem(level, pos, new ItemStack(Items.TOTEM_OF_UNDYING, 1));
    }

    private static void summonLightning(final ServerLevel level, final Player player, final Vec3 pos) {
        // summons lightning bolts
        for (int i = 0; i < 3; i++) {
            summonLightningBolt(level, pos);
        }
        giveEffect(level, player, pos, HBRegistry.MobEffectReg.STUNNED, 6, 0);
    }

    private static void summonMagmaCubes(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon magma cubes at this location
        spawnMob(level, EntityTypes.MAGMA_CUBE, pos, NO_SETUP);
        spawnMob(level, EntityTypes.MAGMA_CUBE, pos, NO_SETUP);
        dropItem(level, pos, PotionContents.createItemStack(Items.SPLASH_POTION, Potions.SWIFTNESS));
        dropItem(level, pos, PotionContents.createItemStack(Items.SPLASH_POTION, Potions.SLOWNESS));
        dropItem(level, pos, new ItemStack(Items.MUSHROOM_STEW, 1));
    }

    private static void summonOrthus(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon an orthus at this location
        spawnMob(level, HBRegistry.EntityReg.ORTHUS.get(), pos, NO_SETUP);
    }

    private static void summonScarecrow(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon a skeleton with no AI
        spawnMob(level, EntityTypes.SKELETON, pos.add(0, -0.5D, 0), skeleton -> {
            skeleton.setNoAi(true);
            skeleton.setCustomName(Component.translatable("entity." + HellasBestiary.MOD_ID + ".scarecrow_jones"));
            skeleton.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CARVED_PUMPKIN));
            skeleton.setDropChance(EquipmentSlot.FEET, 0.0F);
            skeleton.setDropChance(EquipmentSlot.LEGS, 0.0F);
            skeleton.setDropChance(EquipmentSlot.CHEST, 0.0F);
            skeleton.setDropChance(EquipmentSlot.HEAD, 1.0F);
        });
        spawnMob(level, EntityTypes.BAT, pos, NO_SETUP);
        spawnMob(level, EntityTypes.BAT, pos, NO_SETUP);
        spawnMob(level, EntityTypes.BAT, pos.add(0, 1.0D, 0), NO_SETUP);
    }

    private static void summonShade(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon a shade with XP and bats
        spawnMob(level, HBRegistry.EntityReg.SHADE.get(), pos, shade -> shade.setStoredXP(80));
        spawnMob(level, EntityTypes.BAT, pos, NO_SETUP);
        spawnMob(level, EntityTypes.BAT, pos, NO_SETUP);
        spawnMob(level, EntityTypes.BAT, pos.add(0, 1.0D, 0), NO_SETUP);
        dropItem(level, pos, PotionContents.createItemStack(Items.POTION, Potions.INVISIBILITY));
    }

    private static void summonShadeAndEnderman(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon a shade with XP and enderman
        spawnMob(level, HBRegistry.EntityReg.SHADE.get(), pos, shade -> shade.setStoredXP(80));
        spawnMob(level, EntityTypes.ENDERMAN, pos, NO_SETUP);
        dropItem(level, pos, PotionContents.createItemStack(Items.POTION, Potions.LONG_INVISIBILITY));
    }

    private static void summonSkeleton(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon a skeleton and bats
        spawnMob(level, EntityTypes.SKELETON, pos.add(0, -0.5D, 0), skeleton -> {
            skeleton.setPersistenceRequired();
            skeleton.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 6000, 0, false, false));
            skeleton.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CARVED_PUMPKIN));
            skeleton.setDropChance(EquipmentSlot.FEET, 0.0F);
            skeleton.setDropChance(EquipmentSlot.LEGS, 0.0F);
            skeleton.setDropChance(EquipmentSlot.CHEST, 0.0F);
            skeleton.setDropChance(EquipmentSlot.HEAD, 1.0F);
        });
        spawnMob(level, EntityTypes.BAT, pos, NO_SETUP);
        spawnMob(level, EntityTypes.BAT, pos, NO_SETUP);
        spawnMob(level, EntityTypes.BAT, pos.add(0, 1.0D, 0), NO_SETUP);
    }

    private static void summonSkeletonHorse(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon a skeleton riding a skeleton horse
        final Consumer<Skeleton> skeletonGear = skeleton -> {
            skeleton.setItemSlot(EquipmentSlot.MAINHAND,
                    enchantedItem(level, Items.BOW, 1, enchantInstance(level, Enchantments.FLAME, 1)));
            skeleton.setDropChance(EquipmentSlot.MAINHAND, 0.7F);
            skeleton.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
            skeleton.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CHAINMAIL_HELMET));
        };
        final SkeletonHorse horse = spawnMob(level, EntityTypes.SKELETON_HORSE, pos, NO_SETUP);
        final Skeleton rider = spawnMob(level, EntityTypes.SKELETON, pos, skeletonGear);
        if (horse != null && rider != null) {
            rider.startRiding(horse, true, true);
        }
        spawnMob(level, EntityTypes.SKELETON, pos, skeletonGear);
    }

    private static void summonSpiders(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon spiders and webs at this location
        spawnMob(level, EntityTypes.SPIDER, pos, NO_SETUP);
        spawnMob(level, EntityTypes.SPIDER, pos, NO_SETUP);
        spawnMob(level, EntityTypes.CAVE_SPIDER, pos, NO_SETUP);
        spawnMob(level, EntityTypes.CAVE_SPIDER, pos, NO_SETUP);
        fillCobwebsKeep(level, BlockPos.containing(pos), 1);
    }

    private static void summonSpiders2(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon spiders and webs at this location
        for (int i = 0; i < 2; i++) {
            spawnMob(level, EntityTypes.SPIDER, pos,
                    spider -> spider.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 8000, 0)));
        }
        fillCobwebsKeep(level, BlockPos.containing(pos).offset(0, 1, 0), 0);
    }

    private static void summonStrays(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon a skeleton and silverfish
        for (int i = 0; i < 2; i++) {
            spawnMob(level, EntityTypes.STRAY, pos,
                    stray -> stray.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CHAINMAIL_HELMET)));
        }
        for (int i = 0; i < 2; i++) {
            spawnMob(level, EntityTypes.SILVERFISH, pos, NO_SETUP);
        }
        giveEffect(level, player, pos, MobEffects.JUMP_BOOST, 12, 129);
        dropItem(level, pos, new ItemStack(Items.SNOW_BLOCK, 3));
        dropItem(level, pos, new ItemStack(Items.BLUE_ICE, 1));
        dropItem(level, pos, new ItemStack(Items.PACKED_ICE, 2));
    }

    private static void summonWitches(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon witches and cat at this location
        spawnMob(level, EntityTypes.WITCH, pos, NO_SETUP);
        spawnMob(level, EntityTypes.WITCH, pos, NO_SETUP);
        spawnMob(level, EntityTypes.CAT, pos, cat -> cat.setComponent(
                DataComponents.CAT_VARIANT,
                level.registryAccess().lookupOrThrow(Registries.CAT_VARIANT).getOrThrow(CatVariants.ALL_BLACK)));
        dropItem(level, pos, PotionContents.createItemStack(Items.SPLASH_POTION, Potions.HEALING));
        dropItem(level, pos, PotionContents.createItemStack(Items.SPLASH_POTION, Potions.HARMING));
    }

    private static void summonZombie(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon zombies and give player poison effect
        spawnMob(level, EntityTypes.ZOMBIE, pos, zombie -> zombie.setItemSlot(EquipmentSlot.HEAD, createDyedHelmet(6192150)));
        spawnMob(level, EntityTypes.ZOMBIE, pos, zombie -> zombie.setItemSlot(EquipmentSlot.HEAD, createDyedHelmet(16701501)));
        giveEffect(level, player, pos, MobEffects.POISON, 12, 0);
        dropItem(level, pos, PotionContents.createItemStack(Items.SPLASH_POTION, Potions.LONG_POISON));
        dropItem(level, pos, PotionContents.createItemStack(Items.SPLASH_POTION, Potions.LONG_POISON));
        dropItem(level, pos, PotionContents.createItemStack(Items.POTION, Potions.STRONG_POISON));
        dropItem(level, pos, new ItemStack(Items.ROTTEN_FLESH, 11));
    }

    private static void summonZombifiedHoglin(final ServerLevel level, final Player player, final Vec3 pos) {
        // summon a zombified hoglin
        spawnMob(level, EntityTypes.ZOGLIN, pos, NO_SETUP);
        spawnMob(level, EntityTypes.ZOGLIN, pos, zoglin -> zoglin.setBaby(true));
        dropItem(level, pos, enchantedItem(level, Items.GOLDEN_HELMET, 1,
                enchantInstance(level, Enchantments.BLAST_PROTECTION, 2),
                enchantInstance(level, Enchantments.THORNS, 1),
                enchantInstance(level, Enchantments.UNBREAKING, 3),
                enchantInstance(level, Enchantments.VANISHING_CURSE, 1)));
        dropItem(level, pos, enchantedItem(level, Items.GOLDEN_BOOTS, 1,
                enchantInstance(level, Enchantments.SOUL_SPEED, 1),
                enchantInstance(level, Enchantments.FIRE_PROTECTION, 3),
                enchantInstance(level, Enchantments.BINDING_CURSE, 1)));
    }

    //// helpers ////

    @FunctionalInterface
    private interface Outcome {
        void run(final ServerLevel level, final Player player, final Vec3 pos);
    }

    /**
     * Creates a mob, positions it, finalizes its spawn like /summon does,
     * applies the given setup, then adds it to the level.
     *
     * @return the spawned mob or null if it could not be created
     */
    @Nullable
    private static <T extends Mob> T spawnMob(final ServerLevel level, final EntityType<T> type, final Vec3 pos,
                                              final Consumer<? super T> setup) {
        final T mob = type.create(level, EntitySpawnReason.TRIGGERED);
        if (mob == null) {
            return null;
        }
        mob.snapTo(pos.x, pos.y, pos.z);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(pos)), EntitySpawnReason.MOB_SUMMONED, null);
        setup.accept(mob);
        level.addFreshEntity(mob);
        return mob;
    }

    private static void summonLightningBolt(final ServerLevel level, final Vec3 pos) {
        final LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt != null) {
            bolt.snapTo(pos.x, pos.y, pos.z);
            level.addFreshEntity(bolt);
        }
    }

    private static void dropItem(final ServerLevel level, final Vec3 pos, final ItemStack stack) {
        final ItemEntity itemEntity = new ItemEntity(level, pos.x, pos.y, pos.z, stack);
        level.addFreshEntity(itemEntity);
    }

    /**
     * Applies a mob effect to the nearest player to the position (the original "@p"),
     * falling back to the opening player.
     */
    private static void giveEffect(final ServerLevel level, final Player playerIn, final Vec3 pos,
                                   final Holder<MobEffect> effect, final int seconds, final int amplifier) {
        final Player target = getNearestPlayer(level, playerIn, pos);
        if (target != null) {
            target.addEffect(new MobEffectInstance(effect, seconds * 20, amplifier));
        }
    }

    @Nullable
    private static Player getNearestPlayer(final ServerLevel level, final Player fallback, final Vec3 pos) {
        final Player nearest = level.getNearestPlayer(pos.x, pos.y, pos.z, -1.0D, false);
        return nearest != null ? nearest : fallback;
    }

    @SafeVarargs
    private static ItemStack createSuspiciousStew(final SuspiciousStewEffects.Entry... effects) {
        final ItemStack stew = new ItemStack(Items.SUSPICIOUS_STEW);
        stew.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, new SuspiciousStewEffects(List.of(effects)));
        return stew;
    }

    private static ItemStack createDyedHelmet(final int color) {
        final ItemStack helmet = new ItemStack(Items.LEATHER_HELMET);
        helmet.set(DataComponents.DYED_COLOR, new DyedItemColor(color));
        return helmet;
    }

    private static ItemStack enchantedItem(final ServerLevel level, final Item item, final int count,
                                           final EnchantmentInstance... enchantments) {
        final ItemStack stack = new ItemStack(item, count);
        for (final EnchantmentInstance instance : enchantments) {
            stack.enchant(instance.enchantment(), instance.level());
        }
        return stack;
    }

    private static EnchantmentInstance enchantInstance(final ServerLevel level, final ResourceKey<Enchantment> enchantment,
                                                       final int enchantmentLevel) {
        return new EnchantmentInstance(
                level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment), enchantmentLevel);
    }

    /**
     * Places cobwebs within the given block position radius, but only where the
     * block is air (the original "fill ... minecraft:cobweb keep").
     */
    private static void fillCobwebsKeep(final ServerLevel level, final BlockPos center, final int radius) {
        for (final BlockPos blockPos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius),
                center.offset(radius, radius, radius))) {
            if (level.getBlockState(blockPos).isAir()) {
                level.setBlock(blockPos.immutable(), Blocks.COBWEB.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }
}

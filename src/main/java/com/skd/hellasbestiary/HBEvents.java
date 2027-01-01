package com.skd.hellasbestiary;

import com.skd.hellasbestiary.capability.FriendlyGuardian;
import com.skd.hellasbestiary.capability.IFriendlyGuardian;
import com.skd.hellasbestiary.effect.CurseOfCirceEffect;
import com.skd.hellasbestiary.enchantment.HBEnchantments;
import com.skd.hellasbestiary.entity.Arion;
import com.skd.hellasbestiary.entity.GoldenRam;
import com.skd.hellasbestiary.entity.Palladium;
import com.skd.hellasbestiary.entity.Whirl;
import com.skd.hellasbestiary.entity.boss.NemeanLion;
import com.skd.hellasbestiary.entity.monster.Circe;
import com.skd.hellasbestiary.entity.monster.Shade;
import com.skd.hellasbestiary.item.HellenicArmorItem;
import com.skd.hellasbestiary.item.NemeanLionHideItem;
import com.skd.hellasbestiary.network.HBNetwork;
import com.skd.hellasbestiary.network.SCurseOfCircePacket;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class HBEvents {

    public static final class ForgeHandler {

        private static final ResourceLocation STEP_HEIGHT_MODIFIER_ID =
                ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "overstep_step_height");
        private static final AttributeModifier STEP_HEIGHT_MODIFIER = new AttributeModifier(
                STEP_HEIGHT_MODIFIER_ID, 0.62D, AttributeModifier.Operation.ADD_VALUE);

        /**
         * Used to spawn a shade with the player's XP when they die.
         **/
        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void onPlayerDeath(final LivingDeathEvent event) {
            if (!event.isCanceled() && !event.getEntity().level().isClientSide()
                    && event.getEntity() instanceof Player player) {
                if (!player.isSpectator() && player.experienceLevel > 3
                        && !player.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)
                        && player.getRandom().nextFloat() * 100.0F < HBConfig.CONFIG.SHADE_SPAWN_CHANCE.get()) {
                    final int xp = player.totalExperience;
                    player.giveExperienceLevels(-(player.experienceLevel + 1));
                    // give XP to shade and spawn into world
                    final Shade shade = HBRegistry.EntityReg.SHADE.get().create(player.level());
                    shade.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
                    shade.setStoredXP(Mth.floor(xp * 0.9F));
                    shade.setOwnerUUID(player.getUUID());
                    shade.setPersistenceRequired();
                    player.level().addFreshEntity(shade);
                }
            }
        }

        /**
         * Used to summon a Geryon when a cow is killed near Gigante Head blocks.
         **/
        @SubscribeEvent
        public static void onLivingDeath(final LivingDeathEvent event) {
            if (!event.isCanceled() && event.getEntity().isEffectiveAi()
                    && event.getSource().getEntity() instanceof Player
                    && event.getEntity() instanceof Cow
                    && !event.getEntity().level().isClientSide()) {
                final Level level = event.getEntity().level();
                final BlockPos deathPos = event.getEntity().blockPosition();
                final List<BlockPos> heads = new ArrayList<>();
                final int r = 3;
                final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
                outer:
                for (int x = -r; x <= r; x++) {
                    for (int y = -2; y <= 2; y++) {
                        for (int z = -r; z <= r; z++) {
                            pos.setWithOffset(deathPos, x, y, z);
                            if (level.getBlockState(pos).is(HBRegistry.BlockReg.GIGANTE_HEAD.get())) {
                                heads.add(pos.immutable());
                            }
                            if (heads.size() >= 3) {
                            final BlockPos spawnPos = heads.get(0);
                            if (com.skd.hellasbestiary.entity.boss.Geryon.canGeryonSpawnOn(level, spawnPos)) {
                                heads.subList(0, 3).forEach(p -> level.destroyBlock(p, false));
                                final float yaw = Mth.wrapDegrees(event.getSource().getEntity().getYRot() + 180.0F);
                                com.skd.hellasbestiary.entity.boss.Geryon.spawnGeryon(level, spawnPos, yaw);
                            }
                            break outer;
                        }
                        }
                    }
                }
            }
        }

        /**
         * Used to prevent or increase projectile damage when wearing certain armor.
         **/
        @SubscribeEvent(priority = EventPriority.HIGH)
        public static void onProjectileImpact(final ProjectileImpactEvent event) {
            if (event.getProjectile().level().isClientSide()) {
                return;
            }
            final HitResult hitResult = event.getRayTraceResult();
            if (hitResult.getType() != HitResult.Type.ENTITY || !(hitResult instanceof EntityHitResult entityHitResult)) {
                return;
            }
            if (!(entityHitResult.getEntity() instanceof LivingEntity livingEntity)) {
                return;
            }
            final double dot = getDotProduct(livingEntity, event.getProjectile(), true);
            HellasBestiary.LOGGER.debug("dot={}", dot);
            final int achillesCount = HellenicArmorItem.getAchillesCount(livingEntity);
            if (achillesCount > 0 && HellenicArmorItem.isImmune(livingEntity, event.getProjectile(), dot, achillesCount)) {
                event.getProjectile().setDeltaMovement(event.getProjectile().getDeltaMovement().multiply(-1.0D, 1.0D, -1.0D));
                event.setCanceled(true);
                HellenicArmorItem.damageArmor(livingEntity, 1);
                return;
            }
            if (achillesCount > 0 && event.getProjectile() instanceof AbstractArrow arrow
                    && HellenicArmorItem.isCritical(livingEntity, arrow, dot, achillesCount)) {
                arrow.setBaseDamage(arrow.getBaseDamage() * (2.0D + 0.5D * achillesCount));
                return;
            }
            final ItemStack helmet = livingEntity.getItemBySlot(EquipmentSlot.HEAD);
            if (achillesCount == 0 && helmet.is(HBRegistry.ItemReg.NEMEAN_LION_HIDE.get())
                    && NemeanLionHideItem.isImmune(livingEntity, event.getProjectile(), dot)) {
                event.getProjectile().setDeltaMovement(event.getProjectile().getDeltaMovement().multiply(-1.0D, 1.0D, -1.0D));
                event.setCanceled(true);
                helmet.hurtAndBreak(1, livingEntity, EquipmentSlot.HEAD);
            }
        }

        private static double getDotProduct(final Entity first, final Entity second, final boolean horizontalOnly) {
            final Vec2 firstVec = new Vec2(horizontalOnly ? 0 : first.getXRot(), first.getYRot());
            final Vec2 secondVec = new Vec2(horizontalOnly ? 0 : second.getXRot(), second.getYRot());
            final Vec3 firstFacing = Vec3.directionFromRotation(firstVec);
            final Vec3 secondFacing = Vec3.directionFromRotation(secondVec);
            HellasBestiary.LOGGER.debug("\nfirst={}\nsecond={}", firstFacing, secondFacing);
            return secondFacing.dot(firstFacing);
        }

        /**
         * Handles Prisoner of Hades effect and Silkstep enchantment.
         **/
        @SubscribeEvent
        public static void onLivingTick(final LivingEvent.LivingTickEvent event) {
            if (event.getEntity().level().isClientSide()) {
                return;
            }
            final LivingEntity entity = event.getEntity();
            if (entity.hasEffect(HBRegistry.MobEffectReg.PRISONER_OF_HADES.getHolder().orElseThrow())) {
                if (entity.level().dimension() != Level.NETHER) {
                    entity.removeEffect(HBRegistry.MobEffectReg.PRISONER_OF_HADES.getHolder().orElseThrow());
                } else {
                    entity.setPortalCooldown();
                }
            }

            if (HBConfig.CONFIG.isSilkstepEnabled()
                    && HBEnchantments.getLevel(entity.getItemBySlot(EquipmentSlot.FEET), HBEnchantments.SILKSTEP) > 0
                    && (!(entity instanceof Player player && player.getAbilities().flying))) {
                boolean cobweb = false;
                final AABB axisalignedbb = entity.getBoundingBox();
                final BlockPos blockpos = BlockPos.containing(axisalignedbb.minX + 0.001D, axisalignedbb.minY + 0.001D, axisalignedbb.minZ + 0.001D);
                final BlockPos blockpos1 = BlockPos.containing(axisalignedbb.maxX - 0.001D, axisalignedbb.maxY - 0.001D, axisalignedbb.maxZ - 0.001D);
                final BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
                outer:
                for (int i = blockpos.getX(); i <= blockpos1.getX(); ++i) {
                    for (int j = blockpos.getY(); j <= blockpos1.getY(); ++j) {
                        for (int k = blockpos.getZ(); k <= blockpos1.getZ(); ++k) {
                            mutable.set(i, j, k);
                            if (entity.level().getBlockState(mutable).is(Blocks.COBWEB)) {
                                cobweb = true;
                                break outer;
                            }
                        }
                    }
                }
                if (cobweb) {
                    entity.makeStuckInBlock(Blocks.COBWEB.defaultBlockState(), Vec3.ZERO);
                }
            }
        }

        /**
         * Updates the player pose when under Curse of Circe and cleans up flying players.
         **/
        @SubscribeEvent
        public static void onPlayerTick(final TickEvent.PlayerTickEvent event) {
            if (event.phase != TickEvent.Phase.START || !event.player.isAlive()) {
                return;
            }
            final Player player = event.player;

            if (player.getVehicle() instanceof com.skd.hellasbestiary.entity.boss.NemeanLion) {
                player.setForcedPose(Pose.CROUCHING);
            } else if (player.getForcedPose() == Pose.CROUCHING
                    && !(player.getVehicle() instanceof com.skd.hellasbestiary.entity.boss.NemeanLion)
                    && !(HBConfig.CONFIG.isCurseOfCirceEnabled()
                    && player.hasEffect(HBRegistry.MobEffectReg.CURSE_OF_CIRCE.getHolder().orElseThrow()))) {
                player.setForcedPose(null);
            }

            if (HBConfig.CONFIG.isCurseOfCirceEnabled()) {
                final boolean curseOfCirce = player.hasEffect(HBRegistry.MobEffectReg.CURSE_OF_CIRCE.getHolder().orElseThrow());
                final Pose forcedPose = player.getForcedPose();
                if (curseOfCirce && forcedPose != Pose.FALL_FLYING) {
                    player.setForcedPose(Pose.FALL_FLYING);
                    player.setPose(Pose.FALL_FLYING);
                } else if (!curseOfCirce && forcedPose == Pose.FALL_FLYING) {
                    player.setForcedPose(null);
                }
            }

            if (HBConfig.CONFIG.isFlyingEnabled() && player.level() instanceof ServerLevel serverLevel
                    && !player.isCreative() && !player.isSpectator() && player.tickCount > 10
                    && player.level().getGameTime() % 11 == 0) {
                final HBSavedData data = HBSavedData.getOrCreate(serverLevel);
                if (data.hasFlyingPlayer(player) && !HBSavedData.validatePlayer(player)) {
                    data.removeFlyingPlayer(player);
                }
            }
        }

        /**
         * Enables flight when a player equips enchanted Winged Sandals.
         **/
        @SubscribeEvent
        public static void onChangeEquipment(final LivingEquipmentChangeEvent event) {
            final LivingEntity entity = event.getEntity();
            if (event.getSlot() == EquipmentSlot.FEET) {
                updateOverstep(entity, event.getFrom(), event.getTo());
                if (HBConfig.CONFIG.isFlyingEnabled()
                        && entity instanceof Player player
                        && player.level() instanceof ServerLevel serverLevel
                        && event.getTo().is(HBRegistry.ItemReg.WINGED_SANDALS.get())) {
                    final HBSavedData data = HBSavedData.getOrCreate(serverLevel);
                    if (HBSavedData.validatePlayer(player)) {
                        data.addFlyingPlayer(player);
                    }
                }
            }
        }

        private static void updateOverstep(final LivingEntity entity, final ItemStack from, final ItemStack to) {
            if (!HBConfig.CONFIG.isOverstepEnabled()) {
                return;
            }
            final boolean hadOverstep = HBEnchantments.getLevel(from, HBEnchantments.OVERSTEP) > 0;
            final boolean hasOverstep = HBEnchantments.getLevel(to, HBEnchantments.OVERSTEP) > 0;
            if (hadOverstep == hasOverstep) {
                return;
            }
            final net.minecraft.world.entity.ai.attributes.AttributeInstance instance =
                    entity.getAttribute(Attributes.STEP_HEIGHT);
            if (instance == null) {
                return;
            }
            if (hadOverstep) {
                instance.removeModifier(STEP_HEIGHT_MODIFIER_ID);
            }
            if (hasOverstep) {
                instance.addTransientModifier(STEP_HEIGHT_MODIFIER);
            }
        }

        @SubscribeEvent
        public static void onPlayerAttack(final AttackEntityEvent event) {
            if (event.isCancelable() && isStunnedOrPetrified(event.getEntity())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onBreakSpeed(final PlayerEvent.BreakSpeed event) {
            if (event.isCancelable() && isStunnedOrPetrified(event.getEntity())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onRightClickBlock(final PlayerInteractEvent.RightClickBlock event) {
            if (event.isCancelable() && isStunnedOrPetrified(event.getEntity())) {
                event.setCanceled(true);
            }
        }

        private static boolean isStunnedOrPetrified(@Nullable final LivingEntity entity) {
            return entity != null && entity.isAlive()
                    && (entity.hasEffect(HBRegistry.MobEffectReg.STUNNED.getHolder().orElseThrow())
                    || entity.hasEffect(HBRegistry.MobEffectReg.PETRIFIED.getHolder().orElseThrow()));
        }

        /**
         * Prevents targeting when under Curse of Circe, Stunned, Petrified, or for friendly Guardians.
         **/
        @SubscribeEvent
        public static void onLivingTarget(final LivingChangeTargetEvent event) {
            if (event.getNewTarget() == null || event.getEntity().level().isClientSide()) {
                return;
            }
            if (HBConfig.CONFIG.isCurseOfCirceEnabled()
                    && event.getEntity() instanceof Mob mob
                    && event.getNewTarget() != mob.getLastHurtByMob()
                    && (mob.hasEffect(HBRegistry.MobEffectReg.CURSE_OF_CIRCE.getHolder().orElseThrow())
                    || event.getNewTarget().hasEffect(HBRegistry.MobEffectReg.CURSE_OF_CIRCE.getHolder().orElseThrow()))) {
                event.setNewTarget(null);
            }
            if (event.getEntity() instanceof Mob mob && isStunnedOrPetrified(mob)) {
                event.setNewTarget(null);
            }
            if (event.getEntity().getType() == EntityType.GUARDIAN
                    && event.getEntity() instanceof PathfinderMob mob
                    && event.getNewTarget() instanceof Player player) {
                final LazyOptional<IFriendlyGuardian> cap = event.getEntity().getCapability(HellasBestiary.FRIENDLY_GUARDIAN_CAP);
                if (cap.isPresent() && cap.orElse(FriendlyGuardian.EMPTY).isNeutralTowardPlayer(mob, player)) {
                    event.setNewTarget(null);
                }
            }
        }

        @SubscribeEvent
        public static void onMobEffectStart(final MobEffectEvent.Added event) {
            if (event.getEntity().level().isClientSide()
                    || !HBConfig.CONFIG.isCurseOfCirceEnabled()
                    || event.getEffectInstance() == null
                    || event.getEffectInstance().getEffect() != HBRegistry.MobEffectReg.CURSE_OF_CIRCE.getHolder().orElseThrow()
                    || event.getOldEffectInstance() != null) {
                return;
            }
            final LivingEntity entity = event.getEntity();
            final float health = Mth.clamp(entity.getHealth(), 1.0F,
                    entity.getMaxHealth() + (float) CurseOfCirceEffect.HEALTH_MODIFIER);
            entity.setHealth(health);
            HBNetwork.send(
                    SCurseOfCircePacket.addEffect(entity.getId(), event.getEffectInstance().getDuration()),
                    PacketDistributor.TRACKING_ENTITY_AND_SELF.with(entity));
        }

        @SubscribeEvent
        public static void onMobEffectRemove(final MobEffectEvent.Remove event) {
            if (event.getEntity().level().isClientSide()
                    || !HBConfig.CONFIG.isCurseOfCirceEnabled()
                    || event.getEffectInstance() == null
                    || event.getEffectInstance().getEffect() != HBRegistry.MobEffectReg.CURSE_OF_CIRCE.getHolder().orElseThrow()) {
                return;
            }
            final LivingEntity entity = event.getEntity();
            HBNetwork.send(
                    SCurseOfCircePacket.removeEffect(entity.getId()),
                    PacketDistributor.TRACKING_ENTITY_AND_SELF.with(entity));
        }

        @SubscribeEvent
        public static void onMobEffectExpire(final MobEffectEvent.Expired event) {
            if (event.getEntity().level().isClientSide()
                    || !HBConfig.CONFIG.isCurseOfCirceEnabled()
                    || event.getEffectInstance() == null
                    || event.getEffectInstance().getEffect() != HBRegistry.MobEffectReg.CURSE_OF_CIRCE.getHolder().orElseThrow()) {
                return;
            }
            final LivingEntity entity = event.getEntity();
            HBNetwork.send(
                    SCurseOfCircePacket.removeEffect(entity.getId()),
                    PacketDistributor.TRACKING_ENTITY_AND_SELF.with(entity));
        }

        /**
         * Checks if a Bronze block was placed and notifies the boss-summon logic.
         **/
        @SubscribeEvent
        public static void onEntityPlaceBlock(final BlockEvent.EntityPlaceEvent event) {
            if (!event.isCanceled()
                    && event.getPlacedBlock().is(com.skd.hellasbestiary.util.SummonBossUtil.BRONZE_BLOCK)
                    && event.getLevel() instanceof Level level) {
                com.skd.hellasbestiary.util.SummonBossUtil.onPlaceBronzeBlock(level, event.getPos(), event.getPlacedBlock(), event.getEntity());
            }
        }

        // NOTE: Forge 52.1.21 does not provide ItemAttributeModifierEvent. Overstep is handled
        // dynamically through LivingEquipmentChangeEvent (see updateOverstep above).

        @SubscribeEvent
        public static void onEntityJoinWorld(final EntityJoinLevelEvent event) {
            if (!event.isCanceled() && event.getEntity().isEffectiveAi() && event.getEntity() instanceof Dolphin dolphin) {
                dolphin.goalSelector.addGoal(2, new com.skd.hellasbestiary.entity.ai.DolphinTemptByTritonGoal(dolphin, 0.9D, Ingredient.of(ItemTags.FISHES)));
                if (HBConfig.CONFIG.DOLPHIN_SEEK_OCEAN_VILLAGE.get()) {
                    dolphin.goalSelector.addGoal(3, new com.skd.hellasbestiary.entity.ai.MoveToStructureGoal(dolphin, 1.0D, 5, 10, 15,
                            ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "ocean_village"),
                            (mob, x, y, z) -> BehaviorUtils.getRandomSwimmablePos(mob, 10, 15)));
                }
            }
        }

        /**
         * Used to prevent monsters from spawning near Palladium blocks
         *
         * @param event the spawn event
         **/
        @SubscribeEvent
        public static void onLivingCheckSpawn(final MobSpawnEvent.PositionCheck event) {
            final int cRadius = HBConfig.CONFIG.getPalladiumChunkRange();
            final int cVertical = HBConfig.CONFIG.getPalladiumYRange() / 2; // divide by 2 to center on block
            if (HBConfig.CONFIG.isPalladiumEnabled() && !event.getEntity().level().isClientSide()
                    && (event.getSpawnType() == MobSpawnType.NATURAL
                        || event.getSpawnType() == MobSpawnType.REINFORCEMENT
                        || event.getSpawnType() == MobSpawnType.PATROL
                        || event.getSpawnType() == MobSpawnType.SPAWNER)
                    && event.getLevel() instanceof ServerLevel level
                    && event.getEntity() instanceof Enemy && event.getEntity().canUsePortal(true)) {
                // determine spawn area
                final BlockPos eventPos = BlockPos.containing(event.getX(), event.getY(), event.getZ());
                final ChunkPos eventChunkPos = new ChunkPos(eventPos);
                final ChunkPos minChunkPos = new ChunkPos(eventChunkPos.x - cRadius, eventChunkPos.z - cRadius);
                final ChunkPos maxChunkPos = new ChunkPos(eventChunkPos.x + cRadius, eventChunkPos.z + cRadius);
                final BlockPos minBlock = minChunkPos.getBlockAt(0, eventPos.getY() - cVertical, 0);
                final BlockPos maxBlock = maxChunkPos.getBlockAt(15, eventPos.getY() + cVertical, 15);
                final AABB aabb = new AABB(minBlock.getX(), minBlock.getY(), minBlock.getZ(),
                        maxBlock.getX(), maxBlock.getY(), maxBlock.getZ());

                // search each chunk in range for a palladium
                final LevelEntityGetter<Entity> entityGetter = level.getEntities();
                entityGetter.get(EntityTypeTest.forClass(Palladium.class), aabb, e -> {
                    event.setResult(Event.Result.DENY);
                    return AbortableIterationConsumer.Continuation.ABORT;
                });
            }
        }

        /**
         * Used to sometimes replace Witch with Circe when a witch is spawned.
         *
         * @param event the FinalizeSpawn event
         */
        @SubscribeEvent
        public static void onEntitySpawn(final MobSpawnEvent.FinalizeSpawn event) {
            // check if the entity is a witch
            if (event.getEntity() != null && event.getEntity().getType() == EntityType.WITCH
                    && event.getLevel() instanceof ServerLevel level
                    && (event.getLevel().getRandom().nextDouble() * 100.0D) < HBConfig.CONFIG.CIRCE_SPAWN_CHANCE.get()) {
                event.setSpawnCancelled(true);
                // spawn Circe instead of witch
                final Circe circe = HBRegistry.EntityReg.CIRCE.get().create(level);
                if (circe == null) {
                    return;
                }
                circe.moveTo(event.getX(), event.getY(), event.getZ(), 0, 0);
                level.addFreshEntity(circe);
                circe.finalizeSpawn(level, event.getDifficulty(), event.getSpawnType(), null);
            }
        }

        /**
         * Used to replace ocelot with Nemean Lion when the former is struck by lightning
         * (while under the Strength potion effect)
         *
         * @param event the EntityStruckByLightning event
         */
        @SubscribeEvent
        public static void onEntityStruckByLightning(final EntityStruckByLightningEvent event) {
            if (event.getEntity() instanceof LivingEntity livingEntity && livingEntity.getType() == EntityType.OCELOT
                    && livingEntity.getEffect(MobEffects.DAMAGE_BOOST) != null
                    && livingEntity.level().getDifficulty() != Difficulty.PEACEFUL
                    && livingEntity.level().random.nextFloat() * 100.0F < HBConfig.CONFIG.NEMEAN_LION_LIGHTNING_CHANCE.get()) {
                // remove the entity and spawn a nemean lion
                final NemeanLion lion = HBRegistry.EntityReg.NEMEAN_LION.get().create(livingEntity.level());
                if (lion == null) {
                    return;
                }
                lion.copyPosition(livingEntity);
                if (livingEntity.hasCustomName()) {
                    lion.setCustomName(livingEntity.getCustomName());
                    lion.setCustomNameVisible(livingEntity.isCustomNameVisible());
                }
                lion.setPersistenceRequired();
                livingEntity.level().addFreshEntity(lion);
                livingEntity.discard();
            }
        }

        /**
         * Converts certain vanilla mobs into Hellas Bestiary mobs when interacted with specific items.
         * Cancels when the player is stunned or petrified.
         **/
        @SubscribeEvent
        public static void onPlayerInteract(final PlayerInteractEvent.EntityInteract event) {
            if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel)) {
                return;
            }
            if (event.isCancelable() && isStunnedOrPetrified(event.getEntity())) {
                event.setCanceled(true);
                return;
            }
            final ServerLevel level = (ServerLevel) event.getLevel();
            final Entity target = event.getTarget();
            final Player player = event.getEntity();
            final ItemStack stack = event.getItemStack();

            // when player uses poisonous potato on adult hoglin while outside the nether
            if (event.getTarget() instanceof Hoglin hoglin
                    && !event.getLevel().isClientSide() && event.getLevel() instanceof ServerLevel serverLevel
                    && (!HBConfig.CONFIG.GIANT_BOAR_NON_NETHER.get() || level.dimension() != Level.NETHER)
                    && event.getItemStack().is(Items.POISONOUS_POTATO) && !hoglin.isBaby() && !hoglin.isConverting()) {
                com.skd.hellasbestiary.entity.boss.GiantBoar.spawnGiantBoar(serverLevel, hoglin);
                if (!player.getAbilities().instabuild) {
                    event.getItemStack().shrink(1);
                }
                event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
                event.setCanceled(true);
                return;
            }
            // when player uses enchanted golden apple on adult tamed horse
            if (target instanceof Horse horse && !horse.isBaby() && horse.isTamed()
                    && stack.is(Arion.TRIGGER)) {
                Arion.spawnArion(level, player, horse);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
                event.setCanceled(true);
                return;
            }
            // when player uses dragon breath on shearable yellow sheep
            if (target instanceof net.minecraft.world.entity.animal.Sheep sheep
                    && sheep.readyForShearing() && sheep.getColor() == net.minecraft.world.item.DyeColor.YELLOW
                    && stack.is(GoldenRam.TRIGGER)) {
                GoldenRam.spawnGoldenRam(level, player, sheep);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
                event.setCanceled(true);
                return;
            }
        }

        /**
         * Canceled when the player is stunned or petrified.
         * Triggers Lord of the Sea when starting to use an enchanted trident.
         **/
        @SubscribeEvent
        public static void onPlayerStartUsingItem(final LivingEntityUseItemEvent.Start event) {
            if (event.isCancelable() && isStunnedOrPetrified(event.getEntity())) {
                event.setCanceled(true);
                return;
            }
            if (!event.getEntity().level().isClientSide()
                    && event.getEntity() instanceof ServerPlayer player
                    && !event.isCanceled()
                    && event.getItem().is(Items.TRIDENT)
                    && HBEnchantments.getLevel(event.getItem(), HBEnchantments.LORD_OF_THE_SEA) > 0
                    && HBConfig.CONFIG.LORD_OF_THE_SEA_ENABLED.get()
                    && !player.getCooldowns().isOnCooldown(Items.TRIDENT)) {
                event.setCanceled(true);
                useLordOfTheSea(player, event.getItem());
            }
        }

        @SubscribeEvent
        public static void onPlayerTickUsingItem(final LivingEntityUseItemEvent.Tick event) {
            if (event.isCancelable() && isStunnedOrPetrified(event.getEntity())) {
                event.setCanceled(true);
            }
        }

        /**
         * Canceled when the player is stunned or petrified.
         * Triggers the Daybreak enchantment when right-clicking with a clock.
         **/
        @SubscribeEvent
        public static void onPlayerRightClickItem(final PlayerInteractEvent.RightClickItem event) {
            if (event.isCancelable() && isStunnedOrPetrified(event.getEntity())) {
                event.setCanceled(true);
                return;
            }
            if (!event.getEntity().level().isClientSide()
                    && event.getEntity() instanceof ServerPlayer player
                    && !event.isCanceled()
                    && event.getItemStack().is(Items.CLOCK)
                    && HBEnchantments.getLevel(event.getItemStack(), HBEnchantments.DAYBREAK) > 0
                    && HBConfig.CONFIG.DAYBREAK_ENABLED.get()
                    && player.level().getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)
                    && player.level().getDayTime() % 24000L > 13000L) {
                event.setCanceled(true);
                useDaybreak(player, event.getItemStack());
            }
        }

        @SubscribeEvent
        public static void onAttachCapabilities(final AttachCapabilitiesEvent<Entity> event) {
            if (event.getObject() instanceof Guardian) {
                event.addCapability(IFriendlyGuardian.REGISTRY_NAME, new FriendlyGuardian.Provider());
            }
        }

        private static void useLordOfTheSea(final ServerPlayer player, final ItemStack item) {
            final ServerLevel level = player.serverLevel();
            final net.minecraft.world.phys.Vec3 start = player.getEyePosition(1.0F);
            final net.minecraft.world.phys.Vec3 end = start.add(player.getViewVector(1.0F).scale(32.0D));
            final net.minecraft.world.level.ClipContext context = new net.minecraft.world.level.ClipContext(
                    start, end, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                    net.minecraft.world.level.ClipContext.Fluid.ANY, player);
            final net.minecraft.world.phys.HitResult hitResult = level.clip(context);
            if (hitResult != null && hitResult.getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
                final net.minecraft.world.phys.Vec3 location = hitResult.getLocation();
                final Whirl whirl = HBRegistry.EntityReg.WHIRL.get().create(level);
                if (whirl != null) {
                    whirl.moveTo(location.x, location.y, location.z, 0.0F, 0.0F);
                    whirl.setAttractMobs(true);
                    whirl.setLimitedLife(HBConfig.CONFIG.LORD_OF_THE_SEA_WHIRL_LIFESPAN.get());
                    level.addFreshEntity(whirl);
                }
                final net.minecraft.world.entity.LightningBolt lightning = net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(level);
                if (lightning != null) {
                    lightning.moveTo(location.x, location.y, location.z);
                    lightning.setCause(player);
                    level.addFreshEntity(lightning);
                }
                if (!player.isCreative()) {
                    item.hurtAndBreak(1, player, player.getUsedItemHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                            ? net.minecraft.world.entity.EquipmentSlot.MAINHAND : net.minecraft.world.entity.EquipmentSlot.OFFHAND);
                }
                player.getCooldowns().addCooldown(item.getItem(), 100);
            }
        }

        private static void useDaybreak(final ServerPlayer player, final ItemStack item) {
            final ServerLevel level = player.serverLevel();
            final long nextDay = level.getDayTime() + 24000L;
            level.setDayTime(nextDay - nextDay % 24000L);
            if (!player.isCreative()) {
                item.shrink(1);
            }
        }
    }

    public static final class ModHandler {

        @SubscribeEvent
        public static void onRegisterCapabilities(final RegisterCapabilitiesEvent event) {
            event.register(IFriendlyGuardian.class);
        }

        // SKIPPED: onAddPackFinders - built-in RPG Gods data pack does not exist in this project (F7)
    }
}

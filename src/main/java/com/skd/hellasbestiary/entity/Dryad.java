package com.skd.hellasbestiary.entity;

import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.google.common.collect.ImmutableMap;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.ai.FindBlockGoal;
import com.skd.hellasbestiary.entity.ai.TradeWithPlayerGoal;
import com.skd.hellasbestiary.entity.util.NymphVariant;
import com.skd.hellasbestiary.entity.util.TradingMob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Supplier;

public class Dryad extends PathfinderMob implements NeutralMob, TradingMob {

    protected static final EntityDataAccessor<String> DATA_VARIANT = SynchedEntityData.defineId(Dryad.class, EntityDataSerializers.STRING);
    protected static final String KEY_VARIANT = "Variant";
    protected static final String KEY_TREE_POS = "Tree";
    protected static final String KEY_HIDING = "HidingTime";

    protected static final TagKey<Item> DRYAD_TRADE = ItemTags.create(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "dryad_trade"));
    private static final byte FINISH_TRADE_EVENT = 9;

    protected NymphVariant variant = Variant.OAK;
    @Nullable protected BlockPos treePos = null;
    @Nullable protected Player tradingPlayer = null;

    protected static final UniformInt ANGER_RANGE = TimeUtil.rangeOfSeconds(4, 10);
    private long angerEndTime;
    @Nullable private EntityReference<LivingEntity> angerTarget;

    protected boolean isGoingToTree;
    protected int hidingTime;

    public Dryad(final EntityType<? extends Dryad> type, final Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.ARMOR, 4.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1D, false));
        this.goalSelector.addGoal(2, new TradeWithPlayerGoal<>(this, 50 + random.nextInt(20)));
        this.goalSelector.addGoal(3, new FindTreeGoal(8, 28));
        this.goalSelector.addGoal(4, new HideGoal(640));
        this.goalSelector.addGoal(5, new GoToTreeGoal(0.9F, 320));
        this.goalSelector.addGoal(7, new AvoidEntityGoal<>(this, Satyr.class, 10.0F, 1.2D, 1.1D, (entity) -> !this.isHiding() && !this.isGoingToTree && this.tradingPlayer == null));
        this.goalSelector.addGoal(8, new RandomStrollWhenNotHidingGoal(0.8F, 140));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(3, new ResetUniversalAngerTargetGoal<>(this, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, Variant.OAK.getSerializedName());
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.tickCount % 28 == 0 && treePos != null && !isTreeAt(level(), treePos, getVariant().getLogs())) {
            this.tryExitTree();
            this.isGoingToTree = false;
            this.setHiding(false);
            this.setTreePos(null);
        }
        if (this.treePos != null && this.isHiding() && random.nextInt(400) == 1) {
            this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60));
        }
        if (!this.level().isClientSide()) {
            this.updatePersistentAnger((ServerLevel) this.level(), true);
        }
    }

    @Override
    public void move(final MoverType type, final Vec3 vec) {
        super.move(type, vec);
        this.applyEffectsFromBlocks();
    }

    @Override
    public void tick() {
        final boolean isHidingInTree = isHiding() && this.isWithinDistanceOfTree(2.05D) && getNavigation().isDone();
        if (isHidingInTree) {
            this.noPhysics = true;
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D));
            final Vec3 treeVec = getTreeVec();
            if (treeVec != null) {
                this.setPos(treeVec.x(), treeVec.y(), treeVec.z());
            }
        }
        super.tick();
        this.setNoGravity(isHidingInTree);
        this.noPhysics = false;
    }

    @Override
    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource source) {
        if (source == this.damageSources().inWall() && this.isHiding()) {
            return true;
        }
        return super.isInvulnerableTo(level, source);
    }

    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity entity) {
        if (super.doHurtTarget(level, entity)) {
            if (this.getPersistentAngerTarget() != null && this.getPersistentAngerTarget().getUUID().equals(entity.getUUID())) {
                this.setPersistentAngerTarget(null);
            }
            return true;
        }
        return false;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putString(KEY_VARIANT, this.getEntityData().get(DATA_VARIANT));
        this.addPersistentAngerSaveData(compound);
        if (treePos != null) {
            compound.putInt(KEY_TREE_POS + ".x", treePos.getX());
            compound.putInt(KEY_TREE_POS + ".y", treePos.getY());
            compound.putInt(KEY_TREE_POS + ".z", treePos.getZ());
        }
        compound.putInt(KEY_HIDING, hidingTime);
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.setVariant(getVariantByName(compound.getStringOr(KEY_VARIANT, "")));
        this.readPersistentAngerSaveData(this.level(), compound);
        if (compound.getInt(KEY_TREE_POS + ".x").isPresent()) {
            this.setTreePos(new BlockPos(compound.getIntOr(KEY_TREE_POS + ".x", 0), compound.getIntOr(KEY_TREE_POS + ".y", 0), compound.getIntOr(KEY_TREE_POS + ".z", 0)));
        }
        this.hidingTime = compound.getIntOr(KEY_HIDING, 0);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor worldIn, DifficultyInstance difficultyIn, EntitySpawnReason mobType, @Nullable SpawnGroupData spawnDataIn) {
        SpawnGroupData data = super.finalizeSpawn(worldIn, difficultyIn, mobType, spawnDataIn);
        final NymphVariant variant;
        if (mobType == EntitySpawnReason.COMMAND || mobType == EntitySpawnReason.SPAWN_ITEM_USE || mobType == EntitySpawnReason.SPAWNER || mobType == EntitySpawnReason.DISPENSER) {
            variant = getRandomVariant(getRandom());
        } else {
            variant = getVariantForBiome(worldIn.getBiome(this.blockPosition()));
        }
        this.setVariant(variant);
        return data;
    }

    @Override
    protected void dropFromLootTable(final ServerLevel level, final DamageSource source, final boolean playerKilled) {
        if (this.getLootTable().equals(this.getType().getDefaultLootTable())) {
            this.dropFromLootTable(level, source, playerKilled, this.getVariant().getDeathLootTable());
        } else {
            super.dropFromLootTable(level, source, playerKilled);
        }
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public void startPersistentAngerTimer() {
        this.setTimeToRemainAngry(ANGER_RANGE.sample(this.random));
    }

    @Override
    public void setPersistentAngerEndTime(long time) {
        this.angerEndTime = time;
    }

    @Override
    public long getPersistentAngerEndTime() {
        return this.angerEndTime;
    }

    @Override
    public void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> target) {
        this.angerTarget = target;
    }

    @Nullable
    @Override
    public EntityReference<LivingEntity> getPersistentAngerTarget() {
        return this.angerTarget;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return null == treePos && this.tickCount > 4800;
    }

    @Override
    protected InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        InteractionResult tradeResult = startTrading(this, player, hand);
        if (tradeResult != InteractionResult.PASS) {
            return tradeResult;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public Player getTradingPlayer() {
        return tradingPlayer;
    }

    @Override
    public void setTradingPlayer(@Nullable final Player player) {
        this.tradingPlayer = player;
    }

    @Override
    public TagKey<Item> getTradeTag() {
        return DRYAD_TRADE;
    }

    @Override
    public ResourceKey<LootTable> getTradeLootTable() {
        return this.getVariant().getTradeLootTable();
    }

    @Override
    public void trade(PathfinderMob self, @Nullable final Player player, final ItemStack tradeItem) {
        TradingMob.super.trade(self, player, tradeItem);
        this.level().broadcastEntityEvent(this, FINISH_TRADE_EVENT);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == FINISH_TRADE_EVENT) {
            this.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
            for (int i = 0; i < 4; i++) {
                this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getX() + 0.5D * (random.nextDouble() - 0.5D), this.getEyeY() + 0.5D * (random.nextDouble() - 0.5D), this.getZ() + 0.5D * (random.nextDouble() - 0.5D), 0, 0, 0);
            }
            return;
        }
        super.handleEntityEvent(id);
    }

    public void setVariant(final NymphVariant variantIn) {
        this.variant = variantIn;
        this.getEntityData().set(DATA_VARIANT, variantIn.getSerializedName());
    }

    public NymphVariant getVariant() {
        return variant;
    }

    public NymphVariant getVariantByName(final String name) {
        return Variant.getByName(name);
    }

    public NymphVariant getRandomVariant(final RandomSource rand) {
        return Variant.getRandom(rand);
    }

    public NymphVariant getVariantForBiome(final Holder<Biome> biome) {
        return Variant.getForBiome(biome);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key.equals(DATA_VARIANT)) {
            this.variant = getVariantByName(this.getEntityData().get(DATA_VARIANT));
        }
    }

    @Nullable
    public BlockPos getTreePos() {
        return treePos;
    }

    @Nullable
    public Vec3 getTreeVec() {
        if (treePos != null) {
            return Vec3.atBottomCenterOf(treePos.above());
        }
        return null;
    }

    public boolean isHiding() {
        return hidingTime > 0 || this.level().getBlockState(this.blockPosition().above()).is(this.getVariant().getLogs());
    }

    public void setHiding(final boolean hiding) {
        hidingTime = hiding ? 1 : 0;
    }

    public void setTreePos(@Nullable final BlockPos pos) {
        treePos = pos;
        if (pos != null) {
            this.setHomeTo(pos, (int) this.getAttributeValue(Attributes.FOLLOW_RANGE));
        } else {
            this.setHomeTo(BlockPos.ZERO, -1);
        }
    }

    public static boolean isTreeAt(final BlockGetter level, final BlockPos pos, final TagKey<Block> logs) {
        final BlockState soil = level.getBlockState(pos);
        return soil.is(BlockTags.DIRT) && level.getBlockState(pos.above(1)).is(logs) && level.getBlockState(pos.above(2)).is(logs);
    }

    public boolean tryExitTree() {
        if (this.treePos != null && this.isWithinDistanceOfTree(2.0D) && this.getNavigation().isDone()) {
            int radius = 2;
            for (int i = 0; i < 10; i++) {
                double x = this.getX() + random.nextInt(radius * 2) - radius;
                double y = this.getY() + random.nextInt(radius) - radius / 2.0D;
                double z = this.getZ() + random.nextInt(radius * 2) - radius;
                if (level().noCollision(this, this.getType().getDimensions().makeBoundingBox(x, y, z))) {
                    this.getNavigation().moveTo(x, y, z, 1.0D);
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isWithinDistanceOfTree(final double dis) {
        final Vec3 treeVec = getTreeVec();
        if (treeVec != null) {
            return treeVec.closerThan(position(), dis);
        }
        return false;
    }

    class HideGoal extends Goal {
        private final int maxHidingTime;
        private final int maxCooldown;
        private int cooldown;

        public HideGoal(final int maxHidingTimeIn) {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
            this.maxHidingTime = maxHidingTimeIn;
            this.maxCooldown = 120;
        }

        @Override
        public boolean canUse() {
            if (cooldown > 0) {
                cooldown--;
            } else if (Dryad.this.treePos != null && Dryad.this.isWithinDistanceOfTree(1.5D) && Dryad.this.getTarget() == null) {
                return isTreeAt(Dryad.this.level(), Dryad.this.treePos, Dryad.this.getVariant().getLogs());
            }
            return false;
        }

        @Override
        public void start() {
            Dryad.this.setHiding(true);
            Dryad.this.isGoingToTree = false;
        }

        @Override
        public void tick() {
            super.tick();
            Dryad.this.getNavigation().stop();
            Dryad.this.hidingTime = Math.min(Dryad.this.hidingTime + 1, maxHidingTime);
            if (Dryad.this.hidingTime >= maxHidingTime && Dryad.this.getRandom().nextInt(100) == 0 && Dryad.this.tryExitTree()) {
                cooldown = maxCooldown;
            }
        }

        @Override
        public void stop() {
            Dryad.this.tryExitTree();
            cooldown = maxCooldown;
        }
    }

    class FindTreeGoal extends FindBlockGoal {
        public FindTreeGoal(int radius, int cooldown) {
            super(Dryad.this, radius, cooldown);
        }

        @Override
        public boolean canUse() {
            return (null == Dryad.this.getTreePos() || Dryad.this.getRandom().nextInt(500) == 0) && super.canUse();
        }

        @Override
        public boolean isTargetBlock(LevelReader worldIn, BlockPos pos) {
            if (!isTreeAt(worldIn, pos, Dryad.this.getVariant().getLogs())) {
                return false;
            }
            List<Dryad> dryads = Dryad.this.level().getEntitiesOfClass(Dryad.class, Dryad.this.getBoundingBox().inflate(10.0D), e -> pos.equals(e.treePos));
            return dryads.isEmpty();
        }

        @Override
        public void onFoundBlock(final LevelReader worldIn, final BlockPos target) {
            Dryad.this.setTreePos(target);
        }
    }

    class GoToTreeGoal extends Goal {
        private final double speed;
        private final int chance;

        public GoToTreeGoal(final double speedIn, final int chanceIn) {
            setFlags(EnumSet.of(Flag.MOVE));
            speed = speedIn;
            chance = chanceIn;
        }

        @Override
        public boolean canUse() {
            return !Dryad.this.isHiding() && Dryad.this.getTreePos() != null && Dryad.this.getTarget() == null && Dryad.this.getRandom().nextInt(chance) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return Dryad.this.isGoingToTree && Dryad.this.getTreePos() != null && !Dryad.this.getNavigation().isDone() && Dryad.this.getTarget() == null;
        }

        @Override
        public void start() {
            Dryad.this.isGoingToTree = true;
            final Vec3 vec = Dryad.this.getTreeVec();
            if (vec != null) {
                Dryad.this.getNavigation().moveTo(vec.x(), vec.y(), vec.z(), this.speed);
            }
        }

        @Override
        public void stop() {
            Dryad.this.getNavigation().stop();
            Dryad.this.isGoingToTree = false;
        }
    }

    class RandomStrollWhenNotHidingGoal extends RandomStrollGoal {
        public RandomStrollWhenNotHidingGoal(double speed, final int chance) {
            super(Dryad.this, speed, chance);
        }

        @Override
        public boolean canUse() {
            return !Dryad.this.isHiding() && !Dryad.this.isGoingToTree && Dryad.this.getTarget() == null && super.canUse();
        }
    }

    public static class Variant implements NymphVariant {
        public static final Variant ACACIA = new Variant("acacia", "minecraft:is_savanna", () -> Blocks.ACACIA_SAPLING);
        public static final Variant BIRCH = new Variant("birch", "minecraft:is_forest", () -> Blocks.BIRCH_SAPLING);
        public static final Variant DARK_OAK = new Variant("dark_oak", "minecraft:is_dark_forest", () -> Blocks.DARK_OAK_SAPLING);
        public static final Variant JUNGLE = new Variant("jungle", "minecraft:is_jungle", () -> Blocks.JUNGLE_SAPLING);
        public static final Variant OAK = new Variant("oak", "minecraft:is_forest", () -> Blocks.OAK_SAPLING);
        public static final Variant SPRUCE = new Variant("spruce", "minecraft:is_taiga", () -> Blocks.SPRUCE_SAPLING);
        public static final Variant OLIVE = new Variant(HellasBestiary.MOD_ID, "olive", "minecraft:is_forest", "dryad", "logs", () -> Blocks.OAK_SAPLING);

        public static final ImmutableMap<String, Variant> OVERWORLD = ImmutableMap.<String, Variant>builder()
                .put(ACACIA.name, ACACIA).put(BIRCH.name, BIRCH).put(DARK_OAK.name, DARK_OAK)
                .put(JUNGLE.name, JUNGLE).put(OAK.name, OAK).put(SPRUCE.name, SPRUCE)
                .put(OLIVE.name, OLIVE)
                .build();

        protected final String name;
        protected final Supplier<Block> sapling;
        protected final TagKey<Block> tag;
        protected final TagKey<Biome> biomeTag;
        protected final ResourceKey<LootTable> deathLootTable;
        protected final ResourceKey<LootTable> tradeLootTable;

        protected Variant(final String nameIn, final String biomeTag, final Supplier<Block> saplingIn) {
            this("minecraft", nameIn, biomeTag, "dryad", "logs", saplingIn);
        }

        protected Variant(final String modid, final String nameIn, final String biomeTag, final Supplier<Block> saplingIn) {
            this(modid, nameIn, biomeTag, "dryad", "logs", saplingIn);
        }

        protected Variant(final String modid, final String nameIn, final String biomeTagPath,
                          final String entityIn, final String tagSuffixIn,
                          final Supplier<Block> saplingIn) {
            this.name = nameIn;
            this.biomeTag = TagKey.create(Registries.BIOME, Identifier.parse(biomeTagPath));
            this.sapling = saplingIn;
            this.deathLootTable = ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "entities/" + entityIn + "/" + name));
            this.tradeLootTable = ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "gameplay/" + entityIn + "_trade"));
            this.tag = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(modid, name + "_" + tagSuffixIn));
        }

        public static Variant getForBiome(final Holder<Biome> biome) {
            for (Variant variant : OVERWORLD.values()) {
                if (biome.is(variant.biomeTag)) {
                    return variant;
                }
            }
            return Variant.OAK;
        }

        public static Variant getRandom(final RandomSource rand) {
            int len = OVERWORLD.size();
            return len > 0 ? OVERWORLD.entrySet().asList().get(rand.nextInt(len)).getValue() : OAK;
        }

        public static Variant getByName(final String n) {
            return OVERWORLD.getOrDefault(n, OAK);
        }

        @Override
        public TagKey<Block> getLogs() {
            return tag;
        }

        @Override
        public TagKey<Biome> getBiome() {
            return biomeTag;
        }

        @Override
        public BlockState getSapling() {
            return sapling.get().defaultBlockState();
        }

        @Override
        public ResourceKey<LootTable> getDeathLootTable() {
            return deathLootTable;
        }

        @Override
        public ResourceKey<LootTable> getTradeLootTable() {
            return tradeLootTable;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}

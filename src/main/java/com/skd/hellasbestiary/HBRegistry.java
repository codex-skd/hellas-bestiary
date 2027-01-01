package com.skd.hellasbestiary;

import com.mojang.serialization.MapCodec;
import com.skd.hellasbestiary.block.CerberusHeadBlock;
import com.skd.hellasbestiary.enchantment.HuntingEffect;
import com.skd.hellasbestiary.enchantment.PoisoningEffect;
import com.skd.hellasbestiary.enchantment.SmashingEffect;
import com.skd.hellasbestiary.block.GoldenStringBlock;
import com.skd.hellasbestiary.block.MobHeadBlock;
import com.skd.hellasbestiary.block.MysteriousBoxBlock;
import com.skd.hellasbestiary.block.NestBlock;
import com.skd.hellasbestiary.block.OilLampBlock;
import com.skd.hellasbestiary.block.OliveOilBlock;
import com.skd.hellasbestiary.block.OrthusHeadBlock;
import com.skd.hellasbestiary.block.PalladiumLightBlock;
import com.skd.hellasbestiary.block.PillarBlock;
import com.skd.hellasbestiary.block.PomegranateSaplingBlock;
import com.skd.hellasbestiary.block.ReedsBlock;
import com.skd.hellasbestiary.block.VaseBlock;
import com.skd.hellasbestiary.block.WildRoseBlock;
import com.skd.hellasbestiary.worldgen.CentaurStructureProcessor;
import com.skd.hellasbestiary.worldgen.DimensionFilter;
import com.skd.hellasbestiary.worldgen.GoldenTreeGrower;
import com.skd.hellasbestiary.worldgen.HarpyNestFeature;
import com.skd.hellasbestiary.worldgen.LocStructureProcessor;
import com.skd.hellasbestiary.worldgen.OceanVillageStructure;
import com.skd.hellasbestiary.worldgen.OceanVillageStructureProcessor;
import com.skd.hellasbestiary.worldgen.OliveTreeFeature;
import com.skd.hellasbestiary.worldgen.OliveTreeGrower;
import com.skd.hellasbestiary.worldgen.PomegranateTreeGrower;
import com.skd.hellasbestiary.worldgen.SatyrStructureProcessor;
import com.skd.hellasbestiary.worldgen.maze.MazePiece;
import com.skd.hellasbestiary.worldgen.maze.MazeStructure;
import com.skd.hellasbestiary.entity.Palladium;
import com.skd.hellasbestiary.entity.monster.Ara;
import com.skd.hellasbestiary.entity.monster.BabySpider;
import com.skd.hellasbestiary.entity.monster.Centaur;
import com.skd.hellasbestiary.entity.monster.Circe;
import com.skd.hellasbestiary.entity.monster.Cyclops;
import com.skd.hellasbestiary.entity.monster.Cyprian;
import com.skd.hellasbestiary.entity.monster.Drakaina;
import com.skd.hellasbestiary.entity.monster.Empusa;
import com.skd.hellasbestiary.entity.monster.Fury;
import com.skd.hellasbestiary.entity.monster.Harpy;
import com.skd.hellasbestiary.entity.monster.MadCow;
import com.skd.hellasbestiary.entity.monster.Siren;
import com.skd.hellasbestiary.entity.monster.Stymphalian;
import com.skd.hellasbestiary.entity.Automaton;
import com.skd.hellasbestiary.entity.Arion;
import com.skd.hellasbestiary.entity.GoldenRam;
import com.skd.hellasbestiary.entity.Orthus;
import com.skd.hellasbestiary.entity.Pegasus;
import com.skd.hellasbestiary.entity.Unicorn;
import com.skd.hellasbestiary.entity.Cerastes;
import com.skd.hellasbestiary.entity.Dryad;
import com.skd.hellasbestiary.entity.boss.Arachne;
import com.skd.hellasbestiary.entity.boss.BronzeBull;
import com.skd.hellasbestiary.entity.boss.Cerberus;
import com.skd.hellasbestiary.entity.boss.CretanMinotaur;
import com.skd.hellasbestiary.entity.boss.GiantBoar;
import com.skd.hellasbestiary.entity.boss.Hydra;
import com.skd.hellasbestiary.entity.boss.HydraHead;
import com.skd.hellasbestiary.entity.boss.NemeanLion;
import com.skd.hellasbestiary.entity.boss.Python;
import com.skd.hellasbestiary.entity.boss.Scylla;
import com.skd.hellasbestiary.entity.boss.Talos;
import com.skd.hellasbestiary.entity.boss.Charybdis;
import com.skd.hellasbestiary.entity.boss.Geryon;
import com.skd.hellasbestiary.entity.Elpis;
import com.skd.hellasbestiary.entity.Lampad;
import com.skd.hellasbestiary.entity.Makhai;
import com.skd.hellasbestiary.entity.Naiad;
import com.skd.hellasbestiary.entity.Satyr;
import com.skd.hellasbestiary.entity.Sparti;
import com.skd.hellasbestiary.entity.Triton;
import com.skd.hellasbestiary.entity.Whirl;
import com.skd.hellasbestiary.entity.Gigante;
import com.skd.hellasbestiary.entity.monster.Gorgon;
import com.skd.hellasbestiary.entity.monster.Minotaur;
import com.skd.hellasbestiary.entity.monster.Shade;
import com.skd.hellasbestiary.entity.misc.BronzeFeather;
import com.skd.hellasbestiary.entity.misc.Curse;
import com.skd.hellasbestiary.entity.misc.CurseOfCirce;
import com.skd.hellasbestiary.entity.misc.Discus;
import com.skd.hellasbestiary.entity.misc.DragonTooth;
import com.skd.hellasbestiary.entity.misc.DragonToothHook;
import com.skd.hellasbestiary.entity.misc.GreekFire;
import com.skd.hellasbestiary.entity.misc.HealingSpell;
import com.skd.hellasbestiary.entity.misc.OrthusHead;
import com.skd.hellasbestiary.entity.misc.PoisonSpit;
import com.skd.hellasbestiary.entity.misc.Spear;
import com.skd.hellasbestiary.entity.misc.ThrowingAxe;
import com.skd.hellasbestiary.entity.misc.WaterSpell;
import com.skd.hellasbestiary.entity.misc.WebBall;
import com.skd.hellasbestiary.util.AddSpawnsStructureModifier;
import com.skd.hellasbestiary.util.BronzeScrapLootModifier;
import com.skd.hellasbestiary.util.Quest;
import com.skd.hellasbestiary.util.QuestLootModifier;
import com.skd.hellasbestiary.util.ReplaceDropsLootModifier;
import com.skd.hellasbestiary.util.SalveData;
import com.skd.hellasbestiary.util.SalveRecipe;
import com.skd.hellasbestiary.util.SpawnRulesUtil;
import com.skd.hellasbestiary.blockentity.MobHeadBlockEntity;
import com.skd.hellasbestiary.effect.CurseOfCirceEffect;
import com.skd.hellasbestiary.effect.MirroringEffect;
import com.skd.hellasbestiary.effect.PrisonerOfHadesEffect;
import com.skd.hellasbestiary.effect.SlowSwimEffect;
import com.skd.hellasbestiary.effect.StunnedEffect;
import com.skd.hellasbestiary.blockentity.VaseBlockEntity;
import com.skd.hellasbestiary.item.BagOfWindItem;
import com.skd.hellasbestiary.item.BidentItem;
import com.skd.hellasbestiary.item.BronzeFeatherItem;
import com.skd.hellasbestiary.item.BronzeScrapItem;
import com.skd.hellasbestiary.item.CerberusHeadItem;
import com.skd.hellasbestiary.item.ConchItem;
import com.skd.hellasbestiary.item.DiscusItem;
import com.skd.hellasbestiary.item.DragonToothItem;
import com.skd.hellasbestiary.item.DragonToothRodItem;
import com.skd.hellasbestiary.item.EnchantedBowItem;
import com.skd.hellasbestiary.item.GoldenBallItem;
import com.skd.hellasbestiary.item.GreekFireItem;
import com.skd.hellasbestiary.item.HornOfPlentyItem;
import com.skd.hellasbestiary.item.ClubItem;
import com.skd.hellasbestiary.item.GiganteHeadItem;
import com.skd.hellasbestiary.item.GorgonBloodItem;
import com.skd.hellasbestiary.item.HBArmorMaterials;
import com.skd.hellasbestiary.item.HBTiers;
import com.skd.hellasbestiary.item.HasCraftRemainderItem;
import com.skd.hellasbestiary.item.HelmOfDarknessItem;
import com.skd.hellasbestiary.item.HellenicArmorItem;
import com.skd.hellasbestiary.item.InstrumentItem;
import com.skd.hellasbestiary.item.IvorySwordItem;
import com.skd.hellasbestiary.item.KnifeItem;
import com.skd.hellasbestiary.item.QuestItem;
import com.skd.hellasbestiary.item.StaffOfHealingItem;
import com.skd.hellasbestiary.item.ThunderboltItem;
import com.skd.hellasbestiary.item.UnicornHornItem;
import com.skd.hellasbestiary.item.WandOfCirceItem;
import com.skd.hellasbestiary.item.WebBallItem;
import com.skd.hellasbestiary.item.NemeanLionHideItem;
import com.skd.hellasbestiary.item.OliveOilItem;
import com.skd.hellasbestiary.item.OliveSalveItem;
import com.skd.hellasbestiary.item.OrthusHeadItem;
import com.skd.hellasbestiary.item.SnakeskinArmorItem;
import com.skd.hellasbestiary.item.SpearItem;
import com.skd.hellasbestiary.item.ThyrsusItem;
import com.skd.hellasbestiary.item.ThrowingAxeItem;
import com.skd.hellasbestiary.item.WingedSandalsItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.food.FoodProperties;
import java.util.function.Function;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.world.StructureModifier;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Registry infrastructure for Hellas Bestiary.
 *
 * <p>Only the registry handles are created in this phase; content is added by the
 * nested {@code *Reg} placeholder classes in the phases noted there.</p>
 */
public final class HBRegistry {

    public static final String MODID = HellasBestiary.MOD_ID;

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MODID);
    private static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, MODID);
    private static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, MODID);
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS = DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MODID);
    private static final DeferredRegister<MapCodec<? extends EnchantmentEntityEffect>> ENCHANTMENT_ENTITY_EFFECTS = DeferredRegister.create(Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE, MODID);
    private static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MODID);
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, MODID);
    private static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, MODID);
    private static final DeferredRegister<StructurePieceType> STRUCTURE_PIECE_TYPES = DeferredRegister.create(Registries.STRUCTURE_PIECE, MODID);
    private static final DeferredRegister<MapCodec<? extends StructureProcessor>> STRUCTURE_PROCESSOR_TYPES = DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, MODID);
    private static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_MODIFIER_TYPES = DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, MODID);
    private static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);
    private static final DeferredRegister<MapCodec<? extends StructureModifier>> STRUCTURE_MODIFIERS = DeferredRegister.create(NeoForgeRegistries.Keys.STRUCTURE_MODIFIER_SERIALIZERS, MODID);
    private static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    private static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MODID);

    // BANNER_PATTERNS: data-driven in 1.21.1, handled in a later phase
    // ENCHANTMENTS: data-driven in 1.21.1, handled in a later phase

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CREATIVE_TAB = CREATIVE_MODE_TABS.register("hellas_bestiary",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.hellas_bestiary"))
                    .icon(() -> new ItemStack(ItemReg.PANFLUTE.get()))
                    .displayItems((parameters, output) -> {
                        for (DeferredHolder<? extends Item, ? extends Item> item : ItemReg.ITEM_LIST) {
                            if (item.get() instanceof QuestItem) {
                                addQuests(output);
                            } else {
                                output.accept(item.get());
                            }
                        }
                        final net.minecraft.core.HolderLookup.RegistryLookup<Enchantment> enchantments =
                                parameters.holders().lookupOrThrow(Registries.ENCHANTMENT);
                        addEnchantedBook(output, enchantments, EnchantmentReg.BANE_OF_SERPENTS, 5);
                        addEnchantedBook(output, enchantments, EnchantmentReg.HUNTING, 3);
                        addEnchantedBook(output, enchantments, EnchantmentReg.MIRRORING, 1);
                        addEnchantedBook(output, enchantments, EnchantmentReg.OVERSTEP, 1);
                        addEnchantedBook(output, enchantments, EnchantmentReg.POISONING, 3);
                        addEnchantedBook(output, enchantments, EnchantmentReg.SILKSTEP, 1);
                        addEnchantedBook(output, enchantments, EnchantmentReg.SMASHING, 3);
                    })
                    .build());

    private static void addQuests(final CreativeModeTab.Output output) {
        if (HellasBestiary.QUEST_MAP.isEmpty()) {
            output.accept(ItemReg.QUEST.get());
            return;
        }
        final List<Identifier> questIds = new ArrayList<>();
        // add each non-disabled quest to the list
        for (final Map.Entry<Identifier, Quest> entry : HellasBestiary.QUEST_MAP.entrySet()) {
            if (!entry.getValue().isDisabled()) {
                questIds.add(entry.getKey());
            }
        }
        // sort by namespace and path
        questIds.sort(Identifier::compareNamespaced);
        // add itemstack for each quest
        for (final Identifier questId : questIds) {
            output.accept(Quest.createQuestItemStack(questId));
        }
    }

    private static void addEnchantedBook(final CreativeModeTab.Output output,
                                         final net.minecraft.core.HolderLookup.RegistryLookup<Enchantment> enchantments,
                                         final ResourceKey<Enchantment> key, final int level) {
        enchantments.get(key).ifPresent(holder -> output.accept(EnchantmentHelper.createBook(new EnchantmentInstance(holder, level))));
    }

    private HBRegistry() {
    }

    public static void register(final IEventBus modBus) {
        BlockReg.register();
        BlockEntityReg.register();
        BLOCKS.register(modBus);
        MobEffectReg.register();
        ITEMS.register(modBus);
        POTIONS.register(modBus);
        PotionReg.register(modBus);
        MOB_EFFECTS.register(modBus);
        LOOT_MODIFIER_SERIALIZERS.register(modBus);
        LootModifierReg.register();
        ENCHANTMENT_ENTITY_EFFECTS.register(modBus);
        EnchantmentReg.register();
        EntityReg.register();
        ENTITY_TYPES.register(modBus);
        modBus.addListener(EntityReg::registerEntityAttributes);
        modBus.addListener(EntityReg::registerSpawnPlacements);
        BLOCK_ENTITY_TYPES.register(modBus);
        RecipeReg.register();
        RECIPE_SERIALIZERS.register(modBus);
        DataComponentReg.register();
        DATA_COMPONENT_TYPES.register(modBus);
        FEATURES.register(modBus);
        STRUCTURE_TYPES.register(modBus);
        STRUCTURE_PIECE_TYPES.register(modBus);
        STRUCTURE_PROCESSOR_TYPES.register(modBus);
        PLACEMENT_MODIFIER_TYPES.register(modBus);
        ParticleReg.register();
        PARTICLE_TYPES.register(modBus);
        STRUCTURE_MODIFIERS.register(modBus);
        CREATIVE_MODE_TABS.register(modBus);
        FeatureReg.register();
        PlacementTypeReg.register();
        StructureProcessorReg.register();
        StructureReg.register();
        StructureModifierReg.register();
        modBus.addListener(HBRegistry.ItemReg::registerComposterRecipes);
    }

    public static final class BlockReg {

        // Block set types are registered eagerly into the vanilla static registry map.
        public static final BlockSetType OLIVE_SET_TYPE = BlockSetType.register(new BlockSetType("olive"));
        public static final BlockSetType POMEGRANATE_SET_TYPE = BlockSetType.register(new BlockSetType("pomegranate"));

        public static final PolishedFamily LIMESTONE = registerBlockPolishedEtc("limestone",
                () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SoundType.STONE));
        public static final PolishedFamily MARBLE = registerBlockPolishedEtc("marble",
                () -> BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SoundType.STONE));
        public static final ChiseledFamily CRETAN_STONE = registerBlockPolishedChiseledAndBricks("cretan_stone",
                () -> BlockBehaviour.Properties.of().mapColor(MapColor.CLAY).requiresCorrectToolForDrops().strength(80.0F, 3600.0F).sound(SoundType.STONE));

        public static final WoodFamily OLIVE = registerLogsPlanksEtc("olive", 2.0F, 3.0F,
                MapColor.WOOD, MapColor.SAND, 5, 5, 20, OLIVE_SET_TYPE);
        public static final WoodFamily POMEGRANATE = registerLogsPlanksEtc("pomegranate", 2.2F, 3.0F,
                MapColor.TERRACOTTA_PURPLE, MapColor.CRIMSON_STEM, 0, 0, 0, POMEGRANATE_SET_TYPE);

        public static final DeferredHolder<Block, Block> OLIVE_LEAVES = registerLeaves("olive", 30, 60);
        public static final DeferredHolder<Block, Block> POMEGRANATE_LEAVES = registerLeaves("pomegranate", 0, 0);
        public static final DeferredHolder<Block, Block> GOLDEN_LEAVES = registerLeaves("golden", 30, 60);

        public static final DeferredHolder<Block, Block> BRONZE_BLOCK = BLOCKS.register("bronze_block", id ->
                new Block(withId(BlockBehaviour.Properties.of(), id).mapColor(MapColor.COLOR_BROWN)
                        .requiresCorrectToolForDrops().strength(3.0F, 6.0F)
                        .sound(SoundType.METAL)));
        public static final DeferredHolder<Block, Block> ICHOR_INFUSED_GEARBOX = BLOCKS.register("ichor_infused_gearbox", id ->
                new RotatedPillarBlock(withId(BlockBehaviour.Properties.of(), id).mapColor(MapColor.COLOR_ORANGE)
                        .requiresCorrectToolForDrops().strength(3.0F, 6.0F)
                        .sound(SoundType.METAL)));
        public static final DeferredHolder<Block, Block> LIGHT = BLOCKS.register("light", id ->
                new LightBlock(withId(BlockBehaviour.Properties.ofFullCopy(Blocks.LIGHT), id)));
        public static final DeferredHolder<Block, Block> PALLADIUM_LIGHT = BLOCKS.register("palladium_light", id ->
                new PalladiumLightBlock(withId(BlockBehaviour.Properties.ofFullCopy(Blocks.LIGHT), id)
                        .lightLevel(b -> b.getValue(PalladiumLightBlock.LEVEL))));
        public static final DeferredHolder<Block, Block> NEST = BLOCKS.register("nest", id ->
                new NestBlock(withId(BlockBehaviour.Properties.of(), id).mapColor(MapColor.COLOR_BROWN)
                        .strength(0.5F).sound(SoundType.GRASS)
                        .postProcess((s, r, p) -> p).noOcclusion()));
        public static final DeferredHolder<Block, Block> WILD_ROSE = BLOCKS.register("wild_rose", id ->
                new WildRoseBlock(MobEffects.SATURATION, 9,
                        withId(BlockBehaviour.Properties.of(), id).mapColor(MapColor.PLANT).noCollision().instabreak()
                                .pushReaction(PushReaction.DESTROY).sound(SoundType.GRASS)));
        public static final DeferredHolder<Block, Block> REEDS = BLOCKS.register("reeds", id ->
                new ReedsBlock(withId(BlockBehaviour.Properties.of(), id).mapColor(MapColor.WATER).noCollision().instabreak()
                        .offsetType(BlockBehaviour.OffsetType.XZ).randomTicks().replaceable()
                        .pushReaction(PushReaction.DESTROY).sound(SoundType.CROP)));

        public static final DeferredHolder<Block, Block> TERRACOTTA_VASE = BLOCKS.register("terracotta_vase", id ->
                new VaseBlock(withId(BlockBehaviour.Properties.of(), id).mapColor(MapColor.TERRACOTTA_ORANGE)
                        .strength(0.5F, 1.0F).noOcclusion()));
        public static final List<DeferredHolder<Block, Block>> TERRACOTTA_VASES = new ArrayList<>();
        public static final DeferredHolder<Block, Block> MYSTERIOUS_BOX = BLOCKS.register("mysterious_box", id ->
                new MysteriousBoxBlock(withId(BlockBehaviour.Properties.of(), id).mapColor(MapColor.WOOD)
                        .strength(0.8F, 3.0F).sound(SoundType.WOOD).noOcclusion()));
        public static final DeferredHolder<Block, Block> GIGANTE_HEAD = BLOCKS.register("gigante_head", id ->
                new MobHeadBlock(BlockEntityReg.GIGANTE_HEAD, withId(BlockBehaviour.Properties.of(), id).strength(1.0F).noOcclusion()));
        public static final DeferredHolder<Block, Block> ORTHUS_HEAD = BLOCKS.register("orthus_head", id ->
                new OrthusHeadBlock(BlockEntityReg.ORTHUS_HEAD, withId(BlockBehaviour.Properties.of(), id).strength(1.0F).noOcclusion()));
        public static final DeferredHolder<Block, Block> CERBERUS_HEAD = BLOCKS.register("cerberus_head", id ->
                new CerberusHeadBlock(BlockEntityReg.CERBERUS_HEAD, withId(BlockBehaviour.Properties.of(), id).strength(1.0F).noOcclusion()));
        public static final DeferredHolder<Block, Block> OIL_LAMP = BLOCKS.register("oil_lamp", id ->
                new OilLampBlock(withId(BlockBehaviour.Properties.of(), id).mapColor(MapColor.COLOR_BROWN)
                        .noOcclusion().lightLevel(b -> b.getValue(OilLampBlock.LIT) ? 11 : 0).strength(0.2F, 0.1F)));
        public static final DeferredHolder<Block, Block> OLIVE_OIL = BLOCKS.register("olive_oil", id ->
                new OliveOilBlock(withId(BlockBehaviour.Properties.of(), id).mapColor(MapColor.FIRE)
                        .noOcclusion().noCollision().instabreak()
                        .randomTicks().lightLevel(b -> b.getValue(OliveOilBlock.LIT) ? 11 : 0).sound(SoundType.WET_GRASS)));
        public static final DeferredHolder<Block, Block> GOLDEN_STRING = BLOCKS.register("golden_string", id ->
                new GoldenStringBlock(withId(BlockBehaviour.Properties.of(), id)
                        .lightLevel(b -> 8).instabreak().noCollision().noOcclusion().sound(SoundType.WOOL)));
        public static final DeferredHolder<Block, Block> OLIVE_SAPLING = BLOCKS.register("olive_sapling", id ->
                new SaplingBlock(OliveTreeGrower.GROWER, withId(BlockBehaviour.Properties.of(), id).mapColor(MapColor.PLANT)
                        .noCollision().randomTicks().instabreak().pushReaction(PushReaction.DESTROY).sound(SoundType.GRASS)));
        public static final DeferredHolder<Block, Block> POMEGRANATE_SAPLING = BLOCKS.register("pomegranate_sapling", id ->
                new PomegranateSaplingBlock(PomegranateTreeGrower.GROWER, withId(BlockBehaviour.Properties.of(), id).mapColor(MapColor.PLANT)
                        .noCollision().randomTicks().instabreak().pushReaction(PushReaction.DESTROY).sound(SoundType.GRASS)));
        public static final DeferredHolder<Block, Block> GOLDEN_SAPLING = BLOCKS.register("golden_sapling", id ->
                new SaplingBlock(GoldenTreeGrower.GROWER, withId(BlockBehaviour.Properties.of(), id).mapColor(MapColor.PLANT)
                        .noCollision().randomTicks().instabreak().pushReaction(PushReaction.DESTROY).sound(SoundType.GRASS)));

        static {
            TERRACOTTA_VASES.add(TERRACOTTA_VASE);
            ItemReg.registerItemBlock(TERRACOTTA_VASE);
            for (DyeColor dyeColor : DyeColor.values()) {
                final DeferredHolder<Block, Block> vase = BLOCKS.register(dyeColor.getSerializedName() + "_terracotta_vase", id ->
                        new VaseBlock(withId(BlockBehaviour.Properties.of(), id).mapColor(dyeColor.getMapColor())
                                .strength(0.5F, 1.0F).noOcclusion()));
                TERRACOTTA_VASES.add(vase);
                ItemReg.registerItemBlock(vase);
            }

            ItemReg.registerItemBlock(BRONZE_BLOCK);
            ItemReg.registerItemBlock(ICHOR_INFUSED_GEARBOX, p -> p.rarity(Rarity.RARE));
            ItemReg.registerItemBlock(LIGHT);
            ItemReg.registerItemBlock(PALLADIUM_LIGHT);
            ItemReg.registerItemBlock(NEST);
            ItemReg.registerItemBlock(WILD_ROSE, p -> p.rarity(Rarity.UNCOMMON));
            ItemReg.registerItemBlock(REEDS);
            ItemReg.registerItemBlock(MYSTERIOUS_BOX, p -> p.rarity(Rarity.UNCOMMON));
            ItemReg.registerItemBlock(OIL_LAMP);
            ItemReg.registerItemBlock(OLIVE_SAPLING);
            ItemReg.registerItemBlock(POMEGRANATE_SAPLING);
            ItemReg.registerItemBlock(GOLDEN_SAPLING);
        }

        public static void register() {
            // Force class initialization so all registry entries above are created.
        }

        /**
         * Registers all of the following: log, stripped log, wood, stripped wood, planks, stairs, slab, door, trapdoor
         *
         * @param registryName       the base registry name
         * @param strength           the destroy time
         * @param hardness           the explosion resistance
         * @param side               the material color of the side
         * @param top                the material color of the top
         * @param fireSpread         the fire spread chance. The higher the number returned, the faster fire will spread around this block.
         * @param logFlammability    Chance that fire will spread and consume the log. 300 being a 100% chance, 0, being a 0% chance.
         * @param planksFlammability Chance that fire will spread and consume the plank. 300 being a 100% chance, 0, being a 0% chance.
         */
        private static WoodFamily registerLogsPlanksEtc(final String registryName, final float strength, final float hardness,
                                                         final MapColor side, final MapColor top,
                                                         final int fireSpread, final int logFlammability, final int planksFlammability,
                                                         final BlockSetType blockSetType) {
            // create properties to apply to wood and non-rotatable variants
            final Supplier<BlockBehaviour.Properties> woodProperties = () -> BlockBehaviour.Properties.of()
                    .mapColor(side)
                    .strength(strength, hardness).sound(SoundType.WOOD);
            // create properties to apply to log (multiple material colors)
            final Supplier<BlockBehaviour.Properties> logProperties = () -> BlockBehaviour.Properties.of()
                    .mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? top : side)
                    .strength(strength, hardness).sound(SoundType.WOOD);
            // create properties to apply to doors and trapdoors
            final Supplier<BlockBehaviour.Properties> doorProperties = () -> BlockBehaviour.Properties.of()
                    .mapColor(side)
                    .strength(strength, hardness).sound(SoundType.WOOD)
                    .noOcclusion().isValidSpawn((b, i, p, a) -> false);

            // register blocks
            final DeferredHolder<Block, Block> strippedLog = BLOCKS.register("stripped_" + registryName + "_log", id ->
                    new RotatedPillarBlock(withId(woodProperties.get(), id)) {
                        @Override
                        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
                            return fireSpread;
                        }

                        @Override
                        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
                            return logFlammability;
                        }
                    }
            );
            final DeferredHolder<Block, Block> strippedWood = BLOCKS.register("stripped_" + registryName + "_wood", id ->
                    new RotatedPillarBlock(withId(woodProperties.get(), id)) {
                        @Override
                        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
                            return fireSpread;
                        }

                        @Override
                        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
                            return logFlammability;
                        }
                    }
            );
            final DeferredHolder<Block, Block> log = BLOCKS.register(registryName + "_log", id ->
                    new RotatedPillarBlock(withId(logProperties.get(), id)) {
                        @Override
                        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
                            return fireSpread;
                        }

                        @Override
                        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
                            return logFlammability;
                        }

                        @Override
                        public BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility toolAction, boolean simulate) {
                            if (toolAction == ItemAbilities.AXE_STRIP) {
                                return strippedLog.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS));
                            }
                            return super.getToolModifiedState(state, context, toolAction, simulate);
                        }
                    }
            );
            final DeferredHolder<Block, Block> wood = BLOCKS.register(registryName + "_wood", id ->
                    new RotatedPillarBlock(withId(woodProperties.get(), id)) {
                        @Override
                        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
                            return fireSpread;
                        }

                        @Override
                        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
                            return logFlammability;
                        }

                        @Override
                        public BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility toolAction, boolean simulate) {
                            if (toolAction == ItemAbilities.AXE_STRIP) {
                                return strippedWood.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS));
                            }
                            return super.getToolModifiedState(state, context, toolAction, simulate);
                        }
                    }
            );
            final DeferredHolder<Block, Block> planks = BLOCKS.register(registryName + "_planks", id ->
                    new Block(withId(woodProperties.get(), id)) {
                        @Override
                        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
                            return fireSpread;
                        }

                        @Override
                        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
                            return planksFlammability;
                        }
                    }
            );
            final DeferredHolder<Block, Block> slab = BLOCKS.register(registryName + "_slab", id ->
                    new SlabBlock(withId(woodProperties.get(), id)) {
                        @Override
                        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
                            return fireSpread;
                        }

                        @Override
                        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
                            return planksFlammability;
                        }
                    }
            );
            final DeferredHolder<Block, Block> stairs = BLOCKS.register(registryName + "_stairs", id ->
                    new StairBlock(planks.get().defaultBlockState(), withId(woodProperties.get(), id)) {
                        @Override
                        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
                            return fireSpread;
                        }

                        @Override
                        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
                            return planksFlammability;
                        }
                    }
            );
            final DeferredHolder<Block, Block> door = BLOCKS.register(registryName + "_door", id -> new DoorBlock(blockSetType, withId(doorProperties.get(), id)));
            final DeferredHolder<Block, Block> trapdoor = BLOCKS.register(registryName + "_trapdoor", id -> new TrapDoorBlock(blockSetType, withId(doorProperties.get(), id)));
            // block items
            ItemReg.registerItemBlock(log);
            ItemReg.registerItemBlock(strippedLog);
            ItemReg.registerItemBlock(wood);
            ItemReg.registerItemBlock(strippedWood);
            ItemReg.registerItemBlock(planks);
            ItemReg.registerItemBlock(slab);
            ItemReg.registerItemBlock(stairs);
            ItemReg.registerItemBlock(door);
            ItemReg.registerItemBlock(trapdoor);
            return new WoodFamily(log, strippedLog, wood, strippedWood, planks, slab, stairs, door, trapdoor);
        }

        /**
         * Registers a leaves block.
         *
         * @param registryName the base registry name
         * @param fireSpread   the fire spread chance. The higher the number returned, the faster fire will spread around this block.
         * @param flammability Chance that fire will spread and consume the block. 300 being a 100% chance, 0, being a 100% chance.
         */
        private static DeferredHolder<Block, Block> registerLeaves(final String registryName, final int fireSpread, final int flammability) {
            final DeferredHolder<Block, Block> leaves = BLOCKS.register(registryName + "_leaves", id ->
                    new TintedParticleLeavesBlock(0.01F, withId(BlockBehaviour.Properties.of(), id)
                            .mapColor(MapColor.PLANT).strength(0.2F).randomTicks().sound(SoundType.GRASS)
                            .noOcclusion().isValidSpawn(BlockReg::allowsSpawnOnLeaves).isSuffocating((s, r, p) -> false)
                            .isViewBlocking((s, r, p) -> false)) {
                        @Override
                        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
                            return fireSpread;
                        }

                        @Override
                        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
                            return flammability;
                        }
                    });
            // block items
            ItemReg.registerItemBlock(leaves);
            return leaves;
        }

        /**
         * Registers the following: block, slab, stairs, pillar, polished block, polished slab, polished stairs
         *
         * @param registryName the base registry name.
         * @param properties   the block properties
         */
        private static PolishedFamily registerBlockPolishedEtc(final String registryName, final Supplier<BlockBehaviour.Properties> properties) {
            // raw, slab, and stairs
            final DeferredHolder<Block, Block> raw = BLOCKS.register(registryName, id -> new Block(withId(properties.get(), id)));
            final DeferredHolder<Block, Block> slab = BLOCKS.register(registryName + "_slab", id -> new SlabBlock(withId(properties.get(), id)));
            final DeferredHolder<Block, Block> stairs = BLOCKS.register(registryName + "_stairs", id -> new StairBlock(raw.get().defaultBlockState(), withId(properties.get(), id)));
            // polished, slab, and stairs
            final DeferredHolder<Block, Block> polished = BLOCKS.register("polished_" + registryName, id -> new Block(withId(properties.get(), id)));
            final DeferredHolder<Block, Block> polishedSlab = BLOCKS.register("polished_" + registryName + "_slab", id -> new SlabBlock(withId(properties.get(), id)));
            final DeferredHolder<Block, Block> polishedStairs = BLOCKS.register("polished_" + registryName + "_stairs", id -> new StairBlock(polished.get().defaultBlockState(), withId(properties.get(), id)));
            // pillar
            final DeferredHolder<Block, Block> pillar = BLOCKS.register(registryName + "_pillar", id -> new PillarBlock(withId(properties.get(), id)));
            // block items
            ItemReg.registerItemBlock(raw);
            ItemReg.registerItemBlock(slab);
            ItemReg.registerItemBlock(stairs);
            ItemReg.registerItemBlock(polished);
            ItemReg.registerItemBlock(polishedSlab);
            ItemReg.registerItemBlock(polishedStairs);
            ItemReg.registerItemBlock(pillar);
            return new PolishedFamily(raw, slab, stairs, polished, polishedSlab, polishedStairs, pillar);
        }

        /**
         * Registers the following: block, chiseled, polished, cracked polished, brick, chiseled brick, cracked brick
         *
         * @param registryName the base registry name
         * @param properties   the block properties
         */
        private static ChiseledFamily registerBlockPolishedChiseledAndBricks(final String registryName, final Supplier<BlockBehaviour.Properties> properties) {
            // raw, polished, chiseled, brick, and chiseled_brick
            final DeferredHolder<Block, Block> raw = BLOCKS.register(registryName, id -> new Block(withId(properties.get(), id)));
            final DeferredHolder<Block, Block> chiseled = BLOCKS.register("chiseled_" + registryName, id -> new Block(withId(properties.get(), id)));
            final DeferredHolder<Block, Block> polished = BLOCKS.register("polished_" + registryName, id -> new Block(withId(properties.get(), id)));
            final DeferredHolder<Block, Block> crackedPolished = BLOCKS.register("cracked_polished_" + registryName, id -> new Block(withId(properties.get(), id)));
            final DeferredHolder<Block, Block> brick = BLOCKS.register(registryName + "_brick", id -> new Block(withId(properties.get(), id)));
            final DeferredHolder<Block, Block> chiseledBrick = BLOCKS.register("chiseled_" + registryName + "_brick", id -> new Block(withId(properties.get(), id)));
            final DeferredHolder<Block, Block> crackedBrick = BLOCKS.register("cracked_" + registryName + "_brick", id -> new Block(withId(properties.get(), id)));
            ItemReg.registerItemBlock(raw);
            ItemReg.registerItemBlock(chiseled);
            ItemReg.registerItemBlock(polished);
            ItemReg.registerItemBlock(crackedPolished);
            ItemReg.registerItemBlock(brick);
            ItemReg.registerItemBlock(chiseledBrick);
            ItemReg.registerItemBlock(crackedBrick);
            return new ChiseledFamily(raw, chiseled, polished, crackedPolished, brick, chiseledBrick, crackedBrick);
        }

        private static BlockBehaviour.Properties withId(final BlockBehaviour.Properties properties, final Identifier id) {
            return properties.setId(ResourceKey.create(Registries.BLOCK, id));
        }

        private static Boolean allowsSpawnOnLeaves(BlockState state, BlockGetter reader, BlockPos pos, EntityType<?> entity) {
            return entity == EntityTypes.OCELOT || entity == EntityTypes.PARROT || entity == EntityReg.DRYAD.get() || entity == EntityReg.LAMPAD.get();
        }

        public record PolishedFamily(DeferredHolder<Block, Block> raw, DeferredHolder<Block, Block> slab, DeferredHolder<Block, Block> stairs,
                                     DeferredHolder<Block, Block> polished, DeferredHolder<Block, Block> polishedSlab,
                                     DeferredHolder<Block, Block> polishedStairs, DeferredHolder<Block, Block> pillar) {
        }

        public record ChiseledFamily(DeferredHolder<Block, Block> raw, DeferredHolder<Block, Block> chiseled, DeferredHolder<Block, Block> polished,
                                     DeferredHolder<Block, Block> crackedPolished, DeferredHolder<Block, Block> brick,
                                     DeferredHolder<Block, Block> chiseledBrick, DeferredHolder<Block, Block> crackedBrick) {
        }

        public record WoodFamily(DeferredHolder<Block, Block> log, DeferredHolder<Block, Block> strippedLog, DeferredHolder<Block, Block> wood,
                                 DeferredHolder<Block, Block> strippedWood, DeferredHolder<Block, Block> planks, DeferredHolder<Block, Block> slab,
                                 DeferredHolder<Block, Block> stairs, DeferredHolder<Block, Block> door, DeferredHolder<Block, Block> trapdoor) {
        }
    }

    public static final class ItemReg {

        private static final FoodProperties OLIVES_FOOD = new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build();
        private static final java.util.function.Supplier<FoodProperties> POMEGRANATE_FOOD = () -> new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).build();
        private static final java.util.function.Supplier<Consumable> POMEGRANATE_CONSUMABLE = () -> Consumables.defaultFood()
                .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffectReg.PRISONER_OF_HADES, 6000), 1.0F))
                .build();
        private static final FoodProperties AMBROSIA_FOOD = new FoodProperties.Builder().nutrition(4).saturationModifier(1.2F).alwaysEdible().build();
        private static final Consumable AMBROSIA_CONSUMABLE = Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(
                List.of(
                        new MobEffectInstance(MobEffects.REGENERATION, 400, 1),
                        new MobEffectInstance(MobEffects.RESISTANCE, 800, 0),
                        new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0),
                        new MobEffectInstance(MobEffects.ABSORPTION, 2400, 3)
                )
        )).build();
        private static final FoodProperties OLIVE_SALVE_FOOD = new FoodProperties.Builder().alwaysEdible().build();
        private static final FoodProperties PINECONE_FOOD = new FoodProperties.Builder().nutrition(1).saturationModifier(0.0125F).build();
        private static final FoodProperties GORGON_BLOOD_FOOD = new FoodProperties.Builder().nutrition(1).saturationModifier(0.1F).alwaysEdible().build();

        public static final List<DeferredHolder<? extends Item, ? extends Item>> ITEM_LIST = new ArrayList<>();
        public static final List<DeferredHolder<Item, BlockItem>> BLOCK_ITEM_LIST = new ArrayList<>();

        //// LEGENDARY TOOLS AND ITEMS (partial - F3a only) ////
        public static final DeferredHolder<Item, Item> MIRROR = registerItem("mirror", p -> new Item(p.stacksTo(1)));
        // HORN is referenced by AMBROSIA; declared here to avoid forward reference.
        public static final DeferredHolder<Item, Item> HORN = registerItem("horn", p -> new Item(p));
        public static final DeferredHolder<Item, Item> AMBROSIA = registerItem("ambrosia", p ->
                new HasCraftRemainderItem(() -> HORN.get(), p.food(AMBROSIA_FOOD, AMBROSIA_CONSUMABLE).rarity(Rarity.EPIC)));
        public static final DeferredHolder<Item, Item> GOLDEN_FLEECE = registerItem("golden_fleece", p -> new Item(p.rarity(Rarity.RARE)));
        public static final DeferredHolder<Item, Item> PALLADIUM = registerItem("palladium", p ->
                new com.skd.hellasbestiary.item.PalladiumItem(p.rarity(Rarity.RARE).stacksTo(1)));
        public static final DeferredHolder<Item, Item> ICHOR = registerItem("ichor", p -> new Item(p.rarity(Rarity.RARE)) {
            @Override
            public boolean isFoil(ItemStack stack) {
                return true;
            }
        });
        public static final DeferredHolder<Item, Item> BRONZE_FEATHER = registerItem("bronze_feather", p ->
                new BronzeFeatherItem(p.rarity(Rarity.UNCOMMON)));
        public static final DeferredHolder<Item, Item> DRAGON_TOOTH = registerItem("dragon_tooth", p ->
                new DragonToothItem(p.rarity(Rarity.RARE)));
        public static final DeferredHolder<Item, Item> CONCH = registerItem("conch", p ->
                new ConchItem(p.rarity(Rarity.RARE).stacksTo(1).durability(64)));
        public static final DeferredHolder<Item, Item> UNICORN_HORN = registerItem("unicorn_horn", p ->
                new UnicornHornItem(p.rarity(Rarity.UNCOMMON).durability(44)));
        public static final DeferredHolder<Item, Item> BAG_OF_WIND = registerItem("bag_of_wind", p ->
                new BagOfWindItem(p.rarity(Rarity.RARE).durability(24)));
        public static final DeferredHolder<Item, Item> STAFF_OF_HEALING = registerItem("staff_of_healing", p ->
                new StaffOfHealingItem(p.rarity(Rarity.RARE).durability(384)));
        public static final DeferredHolder<Item, Item> HORN_OF_PLENTY = registerItem("horn_of_plenty", p ->
                new HornOfPlentyItem(() -> HORN.get(), p.durability(24).rarity(Rarity.UNCOMMON)));
        public static final DeferredHolder<Item, Item> GOLDEN_BALL = registerItem("golden_ball", p ->
                new GoldenBallItem(p.rarity(Rarity.UNCOMMON).durability(680)));
        public static final DeferredHolder<Item, Item> SPIDER_BANNER_PATTERN = registerItem("spider_banner_pattern", p ->
                new Item(p.stacksTo(1).rarity(Rarity.RARE)
                        .delayedComponent(DataComponents.PROVIDES_BANNER_PATTERNS,
                                context -> context.getOrThrow(BannerPatternReg.SPIDER_PATTERN_ITEM))));

        //// MISC ITEMS ////
        public static final DeferredHolder<Item, Item> OLIVES = registerItem("olives", p -> new Item(p.food(OLIVES_FOOD)));
        public static final DeferredHolder<Item, Item> OLIVE_OIL = registerItem("olive_oil", p ->
                new OliveOilItem(BlockReg.OLIVE_OIL.get(), p.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)));
        public static final DeferredHolder<Item, Item> OLIVE_SALVE = registerItem("olive_salve", p ->
                new OliveSalveItem(p.stacksTo(1).food(OLIVE_SALVE_FOOD)));
        public static final DeferredHolder<Item, Item> POMEGRANATE = registerItem("pomegranate", p -> new Item(p.food(POMEGRANATE_FOOD.get(), POMEGRANATE_CONSUMABLE.get())));
        public static final DeferredHolder<Item, Item> QUEST = registerItem("quest", p -> new QuestItem(p));
        public static final DeferredHolder<Item, Item> PANFLUTE = registerItem("panflute", p ->
                new InstrumentItem(p.stacksTo(1), () -> SoundEvents.NOTE_BLOCK_FLUTE.value()));
        public static final DeferredHolder<Item, Item> WOODEN_LYRE = registerItem("wooden_lyre", p ->
                new InstrumentItem(p.stacksTo(1), () -> SoundEvents.NOTE_BLOCK_HARP.value()));
        public static final DeferredHolder<Item, Item> GOLDEN_LYRE = registerItem("golden_lyre", p ->
                new InstrumentItem(p.rarity(Rarity.UNCOMMON).stacksTo(1), () -> SoundEvents.NOTE_BLOCK_GUITAR.value()));

        //// CRAFTING MATERIALS ////
        public static final DeferredHolder<Item, Item> AVERNAL_FEATHER = registerItem("avernal_feather", p -> new Item(p));
        public static final DeferredHolder<Item, Item> AVERNAL_HAIR = registerItem("avernal_hair", p -> new Item(p));
        public static final DeferredHolder<Item, Item> AVERNAL_WING = registerItem("avernal_wing", p -> new Item(p));
        public static final DeferredHolder<Item, Item> AVERNAL_HIDE = registerItem("avernal_hide", p -> new Item(p));
        public static final DeferredHolder<Item, Item> AVERNAL_CLAW = registerItem("avernal_claw", p -> new Item(p));
        public static final DeferredHolder<Item, Item> AVERNAL_SHARD = registerItem("avernal_shard", p -> new Item(p));
        public static final DeferredHolder<Item, Item> ICHOR_INFUSED_GEAR = registerItem("ichor_infused_gear", p -> new Item(p));
        public static final DeferredHolder<Item, Item> GOLDEN_STRING = registerItem("golden_string", p -> new Item(p));
        public static final DeferredHolder<Item, Item> GORGON_BLOOD = registerItem("gorgon_blood", p ->
                new GorgonBloodItem(p.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)
                        .food(GORGON_BLOOD_FOOD, Consumables.DEFAULT_DRINK)));
        public static final DeferredHolder<Item, Item> BOAR_EAR = registerItem("boar_ear", p -> new Item(p));
        public static final DeferredHolder<Item, Item> BOAR_TUSK = registerItem("boar_tusk", p -> new Item(p));
        public static final DeferredHolder<Item, Item> DEADLY_FANG = registerItem("deadly_fang", p -> new Item(p));
        public static final DeferredHolder<Item, Item> GOLDEN_BRIDLE = registerItem("golden_bridle", p -> new Item(p));
        public static final DeferredHolder<Item, Item> PINECONE = registerItem("pinecone", p -> new Item(p.food(PINECONE_FOOD)));
        public static final DeferredHolder<Item, Item> SCYLLA_BONE = registerItem("scylla_bone", p -> new Item(p));
        public static final DeferredHolder<Item, Item> SNAKESKIN = registerItem("snakeskin", p -> new Item(p));
        public static final DeferredHolder<Item, Item> TOUGH_SNAKESKIN = registerItem("tough_snakeskin", p -> new Item(p.rarity(Rarity.UNCOMMON)));

        //// SPECIAL MATERIALS ////
        public static final DeferredHolder<Item, Item> HEART_OF_TALOS = registerItem("heart_of_talos", p ->
                new Item(p.rarity(Rarity.RARE).stacksTo(16)));

        //// BRONZE SCRAP ////
        public static final DeferredHolder<Item, Item> BRONZE_INGOT = registerItem("bronze_ingot", p -> new Item(p));
        public static final DeferredHolder<Item, Item> BRONZE_NUGGET = registerItem("bronze_nugget", p -> new Item(p));
        public static final DeferredHolder<Item, Item> BRONZE_BOWL = registerItem("bronze_bowl", p -> new BronzeScrapItem(p));
        public static final DeferredHolder<Item, Item> BRONZE_COINS = registerItem("bronze_coins", p -> new BronzeScrapItem(p));
        public static final DeferredHolder<Item, Item> BRONZE_CUIRASS = registerItem("bronze_cuirass", p -> new BronzeScrapItem(p));
        public static final DeferredHolder<Item, Item> BRONZE_FIGURINE = registerItem("bronze_figurine", p -> new BronzeScrapItem(p));
        public static final DeferredHolder<Item, Item> BRONZE_GOBLET = registerItem("bronze_goblet", p -> new BronzeScrapItem(p));
        public static final DeferredHolder<Item, Item> BRONZE_HELMET = registerItem("bronze_helmet", p -> new BronzeScrapItem(p));
        public static final DeferredHolder<Item, Item> BRONZE_SHIELD = registerItem("bronze_shield", p -> new BronzeScrapItem(p));
        public static final DeferredHolder<Item, Item> BRONZE_VASE = registerItem("bronze_vase", p -> new BronzeScrapItem(p));

        //// WEAPONS ////
        public static final DeferredHolder<Item, Item> WOODEN_CLUB = registerItem("wooden_club", p ->
                new ClubItem(ToolMaterial.WOOD, p.stacksTo(1)));
        public static final DeferredHolder<Item, Item> STONE_CLUB = registerItem("stone_club", p ->
                new ClubItem(ToolMaterial.STONE, p.stacksTo(1)));
        public static final DeferredHolder<Item, Item> IRON_CLUB = registerItem("iron_club", p ->
                new ClubItem(ToolMaterial.IRON, p.stacksTo(1)));
        public static final DeferredHolder<Item, Item> BIDENT = registerItem("bident", p ->
                new BidentItem(HBTiers.BIDENT, p.rarity(Rarity.UNCOMMON)));
        public static final DeferredHolder<Item, Item> WOODEN_SPEAR = registerItem("wooden_spear", p ->
                new SpearItem(ToolMaterial.WOOD, p));
        public static final DeferredHolder<Item, Item> FLINT_SPEAR = registerItem("flint_spear", p ->
                new SpearItem(HBTiers.FLINT, p));
        public static final DeferredHolder<Item, Item> STONE_SPEAR = registerItem("stone_spear", p ->
                new SpearItem(ToolMaterial.STONE, p));
        public static final DeferredHolder<Item, Item> IRON_SPEAR = registerItem("iron_spear", p ->
                new SpearItem(ToolMaterial.IRON, p));
        public static final DeferredHolder<Item, Item> GOLDEN_SPEAR = registerItem("golden_spear", p ->
                new SpearItem(ToolMaterial.GOLD, p));
        public static final DeferredHolder<Item, Item> DIAMOND_SPEAR = registerItem("diamond_spear", p ->
                new SpearItem(ToolMaterial.DIAMOND, p));
        public static final DeferredHolder<Item, Item> NETHERITE_SPEAR = registerItem("netherite_spear", p ->
                new SpearItem(ToolMaterial.NETHERITE, p));
        public static final DeferredHolder<Item, Item> FLINT_KNIFE = registerItem("flint_knife", p ->
                new KnifeItem(HBTiers.FLINT, 3, -1.7F, -1.0F, p.stacksTo(1)));
        public static final DeferredHolder<Item, Item> IVORY_SWORD = registerItem("ivory_sword", p ->
                new IvorySwordItem(HBTiers.IVORY, 3, -2.2F, p.stacksTo(1)));
        public static final DeferredHolder<Item, Item> THROWING_AXE = registerItem("throwing_axe", p ->
                new ThrowingAxeItem(ToolMaterial.IRON, 6.0F, -3.1F, p.rarity(Rarity.RARE)));
        public static final DeferredHolder<Item, Item> THYRSUS = registerItem("thyrsus", p ->
                new ThyrsusItem(HBTiers.THYRSUS, 2.5F, -2.2F, p));

        //// LEGENDARY WEAPONS ////
        public static final DeferredHolder<Item, Item> THUNDERBOLT = registerItem("thunderbolt", p ->
                new ThunderboltItem(p.rarity(Rarity.UNCOMMON).durability(170)));
        public static final DeferredHolder<Item, Item> WAND_OF_CIRCE = registerItem("wand_of_circe", p ->
                new WandOfCirceItem(p.rarity(Rarity.RARE).durability(54)));
        public static final DeferredHolder<Item, Item> AVERNAL_BOW = registerItem("avernal_bow", p ->
                new EnchantedBowItem.AvernalBowItem(p.rarity(Rarity.UNCOMMON).durability(384)));
        public static final DeferredHolder<Item, Item> APOLLO_BOW = registerItem("apollo_bow", p ->
                new EnchantedBowItem.ApolloBowItem(p.rarity(Rarity.EPIC).durability(434)));
        public static final DeferredHolder<Item, Item> ARTEMIS_BOW = registerItem("artemis_bow", p ->
                new EnchantedBowItem.ArtemisBowItem(p.rarity(Rarity.EPIC).durability(434)));
        public static final DeferredHolder<Item, Item> DISCUS = registerItem("discus", p ->
                new DiscusItem(p.stacksTo(16)));
        public static final DeferredHolder<Item, Item> GREEK_FIRE = registerItem("greek_fire", p ->
                new GreekFireItem(p.stacksTo(16)));
        public static final DeferredHolder<Item, Item> WEB_BALL = registerItem("web_ball", p ->
                new WebBallItem(p.stacksTo(16)));
        public static final DeferredHolder<Item, Item> DRAGON_TOOTH_ROD = registerItem("dragon_tooth_rod", p ->
                new DragonToothRodItem(p.rarity(Rarity.EPIC).durability(128)));

        //// ARMOR ////
        public static final DeferredHolder<Item, Item> HELLENIC_HELMET = registerItem("hellenic_helmet", p ->
                new HellenicArmorItem(HBArmorMaterials.HELLENIC, ArmorType.HELMET,
                        p.rarity(Rarity.UNCOMMON)));
        public static final DeferredHolder<Item, Item> HELLENIC_CHESTPLATE = registerItem("hellenic_chestplate", p ->
                new HellenicArmorItem(HBArmorMaterials.HELLENIC, ArmorType.CHESTPLATE,
                        p.rarity(Rarity.UNCOMMON)));
        public static final DeferredHolder<Item, Item> HELLENIC_LEGGINGS = registerItem("hellenic_leggings", p ->
                new HellenicArmorItem(HBArmorMaterials.HELLENIC, ArmorType.LEGGINGS,
                        p.rarity(Rarity.UNCOMMON)));
        public static final DeferredHolder<Item, Item> HELLENIC_BOOTS = registerItem("hellenic_boots", p ->
                new HellenicArmorItem(HBArmorMaterials.HELLENIC, ArmorType.BOOTS,
                        p.rarity(Rarity.UNCOMMON)));
        public static final DeferredHolder<Item, Item> SNAKESKIN_HELMET = registerItem("snakeskin_helmet", p ->
                new SnakeskinArmorItem(HBArmorMaterials.SNAKESKIN, ArmorType.HELMET,
                        p.rarity(Rarity.UNCOMMON)));
        public static final DeferredHolder<Item, Item> SNAKESKIN_CHESTPLATE = registerItem("snakeskin_chestplate", p ->
                new SnakeskinArmorItem(HBArmorMaterials.SNAKESKIN, ArmorType.CHESTPLATE,
                        p.rarity(Rarity.UNCOMMON)));
        public static final DeferredHolder<Item, Item> SNAKESKIN_LEGGINGS = registerItem("snakeskin_leggings", p ->
                new SnakeskinArmorItem(HBArmorMaterials.SNAKESKIN, ArmorType.LEGGINGS,
                        p.rarity(Rarity.UNCOMMON)));
        public static final DeferredHolder<Item, Item> SNAKESKIN_BOOTS = registerItem("snakeskin_boots", p ->
                new SnakeskinArmorItem(HBArmorMaterials.SNAKESKIN, ArmorType.BOOTS,
                        p.rarity(Rarity.UNCOMMON)));
        public static final DeferredHolder<Item, Item> HELM_OF_DARKNESS = registerItem("helm_of_darkness", p ->
                new HelmOfDarknessItem(HBArmorMaterials.AVERNAL,
                        p.rarity(Rarity.EPIC)));
        public static final DeferredHolder<Item, Item> WINGED_SANDALS = registerItem("winged_sandals", p ->
                new WingedSandalsItem(HBArmorMaterials.WINGED,
                        p.rarity(Rarity.EPIC)));
        public static final DeferredHolder<Item, Item> ARA_SPAWN_EGG = registerSpawnEgg("ara_spawn_egg", EntityReg.ARA);
        public static final DeferredHolder<Item, Item> BABY_SPIDER_SPAWN_EGG = registerSpawnEgg("baby_spider_spawn_egg", EntityReg.BABY_SPIDER);
        public static final DeferredHolder<Item, Item> CIRCE_SPAWN_EGG = registerSpawnEgg("circe_spawn_egg", EntityReg.CIRCE);
        public static final DeferredHolder<Item, Item> CYCLOPS_SPAWN_EGG = registerSpawnEgg("cyclops_spawn_egg", EntityReg.CYCLOPS);
        public static final DeferredHolder<Item, Item> CYPRIAN_SPAWN_EGG = registerSpawnEgg("cyprian_spawn_egg", EntityReg.CYPRIAN);
        public static final DeferredHolder<Item, Item> CENTAUR_SPAWN_EGG = registerSpawnEgg("centaur_spawn_egg", EntityReg.CENTAUR);
        public static final DeferredHolder<Item, Item> DRAKAINA_SPAWN_EGG = registerSpawnEgg("drakaina_spawn_egg", EntityReg.DRAKAINA);
        public static final DeferredHolder<Item, Item> EMPUSA_SPAWN_EGG = registerSpawnEgg("empusa_spawn_egg", EntityReg.EMPUSA);
        public static final DeferredHolder<Item, Item> FURY_SPAWN_EGG = registerSpawnEgg("fury_spawn_egg", EntityReg.FURY);
        public static final DeferredHolder<Item, Item> HARPY_SPAWN_EGG = registerSpawnEgg("harpy_spawn_egg", EntityReg.HARPY);
        public static final DeferredHolder<Item, Item> MAD_COW_SPAWN_EGG = registerSpawnEgg("mad_cow_spawn_egg", EntityReg.MAD_COW);
        public static final DeferredHolder<Item, Item> SIREN_SPAWN_EGG = registerSpawnEgg("siren_spawn_egg", EntityReg.SIREN);
        public static final DeferredHolder<Item, Item> STYMPHALIAN_SPAWN_EGG = registerSpawnEgg("stymphalian_spawn_egg", EntityReg.STYMPHALIAN);
        public static final DeferredHolder<Item, Item> WHIRL_SPAWN_EGG = registerSpawnEgg("whirl_spawn_egg", EntityReg.WHIRL);
        public static final DeferredHolder<Item, Item> DRYAD_SPAWN_EGG = registerSpawnEgg("dryad_spawn_egg", EntityReg.DRYAD);
        public static final DeferredHolder<Item, Item> ELPIS_SPAWN_EGG = registerSpawnEgg("elpis_spawn_egg", EntityReg.ELPIS);
        public static final DeferredHolder<Item, Item> LAMPAD_SPAWN_EGG = registerSpawnEgg("lampad_spawn_egg", EntityReg.LAMPAD);
        public static final DeferredHolder<Item, Item> MAKHAI_SPAWN_EGG = registerSpawnEgg("makhai_spawn_egg", EntityReg.MAKHAI);
        public static final DeferredHolder<Item, Item> NAIAD_SPAWN_EGG = registerSpawnEgg("naiad_spawn_egg", EntityReg.NAIAD);
        public static final DeferredHolder<Item, Item> SATYR_SPAWN_EGG = registerSpawnEgg("satyr_spawn_egg", EntityReg.SATYR);
        public static final DeferredHolder<Item, Item> SPARTI_SPAWN_EGG = registerSpawnEgg("sparti_spawn_egg", EntityReg.SPARTI);
        public static final DeferredHolder<Item, Item> TRITON_SPAWN_EGG = registerSpawnEgg("triton_spawn_egg", EntityReg.TRITON);
        public static final DeferredHolder<Item, Item> GORGON_SPAWN_EGG = registerSpawnEgg("gorgon_spawn_egg", EntityReg.GORGON);
        public static final DeferredHolder<Item, Item> MINOTAUR_SPAWN_EGG = registerSpawnEgg("minotaur_spawn_egg", EntityReg.MINOTAUR);
        public static final DeferredHolder<Item, Item> SHADE_SPAWN_EGG = registerSpawnEgg("shade_spawn_egg", EntityReg.SHADE);
        public static final DeferredHolder<Item, Item> CERASTES_SPAWN_EGG = registerSpawnEgg("cerastes_spawn_egg", EntityReg.CERASTES);
        public static final DeferredHolder<Item, Item> AUTOMATON_SPAWN_EGG = registerSpawnEgg("automaton_spawn_egg", EntityReg.AUTOMATON);
        public static final DeferredHolder<Item, Item> ARION_SPAWN_EGG = registerSpawnEgg("arion_spawn_egg", EntityReg.ARION);
        public static final DeferredHolder<Item, Item> PEGASUS_SPAWN_EGG = registerSpawnEgg("pegasus_spawn_egg", EntityReg.PEGASUS);
        public static final DeferredHolder<Item, Item> UNICORN_SPAWN_EGG = registerSpawnEgg("unicorn_spawn_egg", EntityReg.UNICORN);
        public static final DeferredHolder<Item, Item> GOLDEN_RAM_SPAWN_EGG = registerSpawnEgg("golden_ram_spawn_egg", EntityReg.GOLDEN_RAM);
        public static final DeferredHolder<Item, Item> ORTHUS_SPAWN_EGG = registerSpawnEgg("orthus_spawn_egg", EntityReg.ORTHUS);
        public static final DeferredHolder<Item, Item> GIGANTE_SPAWN_EGG = registerSpawnEgg("gigante_spawn_egg", EntityReg.GIGANTE);
        public static final DeferredHolder<Item, Item> CRETAN_MINOTAUR_SPAWN_EGG = registerSpawnEgg("cretan_minotaur_spawn_egg", EntityReg.CRETAN_MINOTAUR);
        public static final DeferredHolder<Item, Item> ARACHNE_SPAWN_EGG = registerSpawnEgg("arachne_spawn_egg", EntityReg.ARACHNE);
        public static final DeferredHolder<Item, Item> TALOS_SPAWN_EGG = registerSpawnEgg("talos_spawn_egg", EntityReg.TALOS);
        public static final DeferredHolder<Item, Item> CERBERUS_SPAWN_EGG = registerSpawnEgg("cerberus_spawn_egg", EntityReg.CERBERUS);
        public static final DeferredHolder<Item, Item> BRONZE_BULL_SPAWN_EGG = registerSpawnEgg("bronze_bull_spawn_egg", EntityReg.BRONZE_BULL);
        public static final DeferredHolder<Item, Item> SCYLLA_SPAWN_EGG = registerSpawnEgg("scylla_spawn_egg", EntityReg.SCYLLA);
        public static final DeferredHolder<Item, Item> CHARYBDIS_SPAWN_EGG = registerSpawnEgg("charybdis_spawn_egg", EntityReg.CHARYBDIS);
        public static final DeferredHolder<Item, Item> GIANT_BOAR_SPAWN_EGG = registerSpawnEgg("giant_boar_spawn_egg", EntityReg.GIANT_BOAR);
        public static final DeferredHolder<Item, Item> PYTHON_SPAWN_EGG = registerSpawnEgg("python_spawn_egg", EntityReg.PYTHON);
        public static final DeferredHolder<Item, Item> NEMEAN_LION_SPAWN_EGG = registerSpawnEgg("nemean_lion_spawn_egg", EntityReg.NEMEAN_LION);
        public static final DeferredHolder<Item, Item> HYDRA_SPAWN_EGG = registerSpawnEgg("hydra_spawn_egg", EntityReg.HYDRA);
        public static final DeferredHolder<Item, Item> GERYON_SPAWN_EGG = registerSpawnEgg("geryon_spawn_egg", EntityReg.GERYON);
        public static final DeferredHolder<Item, Item> NEMEAN_LION_HIDE = registerItem("nemean_lion_hide", p ->
                new NemeanLionHideItem(HBArmorMaterials.NEMEAN, ArmorType.HELMET,
                        p.rarity(Rarity.RARE)));

        //// ITEM BLOCKS ////
        public static final DeferredHolder<Item, BlockItem> GIGANTE_HEAD = registerItemBlock("gigante_head", p ->
                new GiganteHeadItem(BlockReg.GIGANTE_HEAD.get(), p));
        public static final DeferredHolder<Item, BlockItem> ORTHUS_HEAD = registerItemBlock("orthus_head", p ->
                new OrthusHeadItem(BlockReg.ORTHUS_HEAD.get(), p));
        public static final DeferredHolder<Item, BlockItem> CERBERUS_HEAD = registerItemBlock("cerberus_head", p ->
                new CerberusHeadItem(BlockReg.CERBERUS_HEAD.get(), p));

        private static Item.Properties itemProperties(final Identifier id) {
            return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id));
        }

        private static DeferredHolder<Item, Item> registerItem(final String name, final Function<Item.Properties, Item> factory) {
            final DeferredHolder<Item, Item> item = ITEMS.register(name, id -> factory.apply(itemProperties(id)));
            ITEM_LIST.add(item);
            return item;
        }

        private static DeferredHolder<Item, Item> registerSpawnEgg(final String name, final Supplier<? extends EntityType<? extends Mob>> entityType) {
            final DeferredHolder<Item, Item> item = ITEMS.register(name, id ->
                    new SpawnEggItem(itemProperties(id).spawnEgg(entityType.get())));
            ITEM_LIST.add(item);
            return item;
        }

        /**
         * Registers a BlockItem for the given block.
         *
         * @param blockSupplier the block supplier
         * @return the BlockItem registry object
         */
        public static DeferredHolder<Item, BlockItem> registerItemBlock(final DeferredHolder<? extends Block, ? extends Block> blockSupplier) {
            return registerItemBlock(blockSupplier, p -> {
            });
        }

        /**
         * Registers a BlockItem for the given block with custom item properties.
         *
         * @param blockSupplier the block supplier
         * @param consumer      the item properties consumer
         * @return the BlockItem registry object
         */
        public static DeferredHolder<Item, BlockItem> registerItemBlock(final DeferredHolder<? extends Block, ? extends Block> blockSupplier,
                                                                  final Consumer<Item.Properties> consumer) {
            DeferredHolder<Item, BlockItem> item = ITEMS.register(blockSupplier.getId().getPath(), id -> {
                final Item.Properties props = itemProperties(id).useBlockDescriptionPrefix();
                consumer.accept(props);
                return new BlockItem(blockSupplier.get(), props);
            });
            BLOCK_ITEM_LIST.add(item);
            ITEM_LIST.add(item);
            return item;
        }

        private static DeferredHolder<Item, BlockItem> registerItemBlock(final String name, final Function<Item.Properties, BlockItem> factory) {
            DeferredHolder<Item, BlockItem> item = ITEMS.register(name, id -> factory.apply(itemProperties(id).useBlockDescriptionPrefix()));
            BLOCK_ITEM_LIST.add(item);
            ITEM_LIST.add(item);
            return item;
        }

        private static void registerComposterRecipes(final FMLCommonSetupEvent event) {
            event.enqueueWork(() -> {
                ComposterBlock.COMPOSTABLES.put(BlockReg.OLIVE_SAPLING.get().asItem(), 0.3F);
                ComposterBlock.COMPOSTABLES.put(BlockReg.POMEGRANATE_SAPLING.get().asItem(), 0.3F);
                ComposterBlock.COMPOSTABLES.put(BlockReg.GOLDEN_SAPLING.get().asItem(), 0.3F);
                ComposterBlock.COMPOSTABLES.put(OLIVES.get(), 0.3F);
                ComposterBlock.COMPOSTABLES.put(PINECONE.get(), 0.3F);
                ComposterBlock.COMPOSTABLES.put(POMEGRANATE.get(), 0.65F);
                ComposterBlock.COMPOSTABLES.put(BlockReg.REEDS.get().asItem(), 0.5F);
                ComposterBlock.COMPOSTABLES.put(BlockReg.WILD_ROSE.get().asItem(), 0.85F);
            });
        }
    }

    public static final class BannerPatternReg {
        public static final TagKey<net.minecraft.world.level.block.entity.BannerPattern> SPIDER_PATTERN_ITEM =
                TagKey.create(Registries.BANNER_PATTERN, Identifier.fromNamespaceAndPath(MODID, "pattern_item/spider"));
    }

    public static final class PotionReg {

        public static final DeferredHolder<Potion, Potion> MIRRORING = POTIONS.register("mirroring",
                () -> new Potion("mirroring", new MobEffectInstance(MobEffectReg.MIRRORING, 3600)));
        public static final DeferredHolder<Potion, Potion> LONG_MIRRORING = POTIONS.register("long_mirroring",
                () -> new Potion("long_mirroring", new MobEffectInstance(MobEffectReg.MIRRORING, 9600)));

        public static final DeferredHolder<Potion, Potion> CURSE_OF_CIRCE = POTIONS.register("curse_of_circe",
                () -> new Potion("curse_of_circe", new MobEffectInstance(MobEffectReg.CURSE_OF_CIRCE, 3600)));
        public static final DeferredHolder<Potion, Potion> LONG_CURSE_OF_CIRCE = POTIONS.register("long_curse_of_circe",
                () -> new Potion("long_curse_of_circe", new MobEffectInstance(MobEffectReg.CURSE_OF_CIRCE, 9600)));

        public static final DeferredHolder<Potion, Potion> SLOW_SWIM = POTIONS.register("slow_swim",
                () -> new Potion("slow_swim", new MobEffectInstance(MobEffectReg.SLOW_SWIM, 3600)));
        public static final DeferredHolder<Potion, Potion> LONG_SLOW_SWIM = POTIONS.register("long_slow_swim",
                () -> new Potion("long_slow_swim", new MobEffectInstance(MobEffectReg.SLOW_SWIM, 9600)));

        public static void register(final IEventBus modBus) {
            // RegisterBrewingRecipesEvent is fired on the Forge bus, not the mod bus.
            NeoForge.EVENT_BUS.addListener(PotionReg::registerBrewingRecipes);
        }

        public static void registerBrewingRecipes(final RegisterBrewingRecipesEvent event) {
            final PotionBrewing.Builder builder = event.getBuilder();

            if (HBConfig.CONFIG.isMirroringEffectEnabled()) {
                builder.addMix(Potions.AWKWARD, ItemReg.SNAKESKIN.get(), MIRRORING);
                builder.addMix(MIRRORING, Items.REDSTONE, LONG_MIRRORING);
            }

            if (HBConfig.CONFIG.isCurseOfCirceEnabled()) {
                builder.addMix(Potions.AWKWARD, ItemReg.BOAR_EAR.get(), CURSE_OF_CIRCE);
                builder.addMix(CURSE_OF_CIRCE, Items.REDSTONE, LONG_CURSE_OF_CIRCE);
            }

            builder.addMix(Potions.TURTLE_MASTER, Items.FERMENTED_SPIDER_EYE, SLOW_SWIM);
            builder.addMix(SLOW_SWIM, Items.REDSTONE, LONG_SLOW_SWIM);
        }
    }

    public static final class MobEffectReg {

        public static final DeferredHolder<MobEffect, MobEffect> CURSE_OF_CIRCE = MOB_EFFECTS.register("curse_of_circe", CurseOfCirceEffect::new);
        public static final DeferredHolder<MobEffect, MobEffect> MIRRORING = MOB_EFFECTS.register("mirroring", MirroringEffect::new);
        public static final DeferredHolder<MobEffect, MobEffect> PETRIFIED = MOB_EFFECTS.register("petrified", StunnedEffect::new);
        public static final DeferredHolder<MobEffect, MobEffect> PRISONER_OF_HADES = MOB_EFFECTS.register("prisoner_of_hades", PrisonerOfHadesEffect::new);
        public static final DeferredHolder<MobEffect, MobEffect> STUNNED = MOB_EFFECTS.register("stunned", StunnedEffect::new);
        public static final DeferredHolder<MobEffect, MobEffect> SLOW_SWIM = MOB_EFFECTS.register("slow_swim", SlowSwimEffect::new);

        public static void register() {
            // Force class initialization so all mob effect registry entries above are created.
        }
    }

    public static final class LootModifierReg {

        public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<ReplaceDropsLootModifier>> REPLACE_DROPS = LOOT_MODIFIER_SERIALIZERS.register(
                "replace_drops", () -> ReplaceDropsLootModifier.CODEC.get());

        public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<BronzeScrapLootModifier>> BRONZE_SCRAP = LOOT_MODIFIER_SERIALIZERS.register(
                "bronze_scrap", () -> BronzeScrapLootModifier.CODEC.get());

        public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<QuestLootModifier>> QUEST = LOOT_MODIFIER_SERIALIZERS.register(
                "quest", () -> QuestLootModifier.CODEC.get());

        public static void register() {
            // Force class initialization so all registry entries above are created.
        }
    }

    public static final class EnchantmentReg {

        public static final ResourceKey<Enchantment> BANE_OF_SERPENTS = key("bane_of_serpents");
        public static final ResourceKey<Enchantment> HUNTING = key("hunting");
        public static final ResourceKey<Enchantment> MIRRORING = key("mirroring");
        public static final ResourceKey<Enchantment> OVERSTEP = key("overstep");
        public static final ResourceKey<Enchantment> POISONING = key("poisoning");
        public static final ResourceKey<Enchantment> SILKSTEP = key("silkstep");
        public static final ResourceKey<Enchantment> SMASHING = key("smashing");
        public static final ResourceKey<Enchantment> DAYBREAK = key("daybreak");
        public static final ResourceKey<Enchantment> FIREFLASH = key("fireflash");
        public static final ResourceKey<Enchantment> FLYING = key("flying");
        public static final ResourceKey<Enchantment> LORD_OF_THE_SEA = key("lord_of_the_sea");
        public static final ResourceKey<Enchantment> RAISING = key("raising");

        public static final DeferredHolder<MapCodec<? extends EnchantmentEntityEffect>, MapCodec<? extends EnchantmentEntityEffect>> HUNTING_EFFECT =
                ENCHANTMENT_ENTITY_EFFECTS.register("hunting", () -> HuntingEffect.CODEC);
        public static final DeferredHolder<MapCodec<? extends EnchantmentEntityEffect>, MapCodec<? extends EnchantmentEntityEffect>> POISONING_EFFECT =
                ENCHANTMENT_ENTITY_EFFECTS.register("poisoning", () -> PoisoningEffect.CODEC);
        public static final DeferredHolder<MapCodec<? extends EnchantmentEntityEffect>, MapCodec<? extends EnchantmentEntityEffect>> SMASHING_EFFECT =
                ENCHANTMENT_ENTITY_EFFECTS.register("smashing", () -> SmashingEffect.CODEC);

        public static void register() {
            // Force class initialization so all registry entries above are created.
        }

        private static ResourceKey<Enchantment> key(final String name) {
            return ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(MODID, name));
        }
    }

    public static final class EntityReg {

        public static void register() {
            // Force class initialization so all registry entries above are created.
        }

        public static void registerEntityAttributes(final EntityAttributeCreationEvent event) {
            register(event, WHIRL.get(), Whirl::createAttributes);
            event.put(PALLADIUM.get(), Palladium.createAttributes().build());
            register(event, ARA.get(), Ara::createAttributes);
            register(event, BABY_SPIDER.get(), BabySpider::createAttributes);
            register(event, CIRCE.get(), Circe::createAttributes);
            register(event, CYCLOPS.get(), Cyclops::createAttributes);
            register(event, CYPRIAN.get(), Cyprian::createAttributes);
            register(event, CENTAUR.get(), Centaur::createAttributes);
            register(event, DRAKAINA.get(), Drakaina::createAttributes);
            register(event, EMPUSA.get(), Empusa::createAttributes);
            register(event, FURY.get(), Fury::createAttributes);
            register(event, HARPY.get(), Harpy::createAttributes);
            register(event, MAD_COW.get(), MadCow::createAttributes);
            register(event, SIREN.get(), Siren::createAttributes);
            register(event, STYMPHALIAN.get(), Stymphalian::createAttributes);
            register(event, DRYAD.get(), Dryad::createAttributes);
            register(event, ELPIS.get(), Elpis::createAttributes);
            register(event, LAMPAD.get(), Lampad::createAttributes);
            register(event, MAKHAI.get(), Makhai::createAttributes);
            register(event, NAIAD.get(), Naiad::createAttributes);
            register(event, SATYR.get(), Satyr::createAttributes);
            register(event, SPARTI.get(), Sparti::createAttributes);
            register(event, TRITON.get(), Triton::createAttributes);
            register(event, GORGON.get(), Gorgon::createAttributes);
            register(event, MINOTAUR.get(), Minotaur::createAttributes);
            register(event, SHADE.get(), Shade::createAttributes);
            register(event, CERASTES.get(), Cerastes::createAttributes);
            register(event, AUTOMATON.get(), Automaton::createAttributes);
            register(event, ARION.get(), Arion::createAttributes);
            register(event, PEGASUS.get(), Pegasus::createAttributes);
            register(event, UNICORN.get(), Unicorn::createAttributes);
            register(event, GOLDEN_RAM.get(), GoldenRam::createAttributes);
            register(event, ORTHUS.get(), Orthus::createAttributes);
            register(event, GIGANTE.get(), Gigante::createAttributes);
            register(event, CRETAN_MINOTAUR.get(), CretanMinotaur::createAttributes);
            register(event, ARACHNE.get(), Arachne::createAttributes);
            register(event, TALOS.get(), Talos::createAttributes);
            register(event, CERBERUS.get(), Cerberus::createAttributes);
            register(event, BRONZE_BULL.get(), BronzeBull::createAttributes);
            register(event, SCYLLA.get(), Scylla::createAttributes);
            register(event, GIANT_BOAR.get(), GiantBoar::createAttributes);
            register(event, PYTHON.get(), Python::createAttributes);
            register(event, NEMEAN_LION.get(), NemeanLion::createAttributes);
            register(event, HYDRA.get(), Hydra::createAttributes);
            register(event, HYDRA_HEAD.get(), HydraHead::createAttributes);
            register(event, CHARYBDIS.get(), Charybdis::createAttributes);
            register(event, GERYON.get(), Geryon::createAttributes);
        }

        public static void registerSpawnPlacements(final RegisterSpawnPlacementsEvent event) {
            registerSpawnPlacement(event, WHIRL.get(), SpawnRulesUtil::checkWaterMobSpawnRules);
            registerSpawnPlacement(event, ARA.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, BABY_SPIDER.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, CIRCE.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, CYCLOPS.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, CYPRIAN.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, CENTAUR.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, DRAKAINA.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, EMPUSA.get(), Empusa::checkEmpusaSpawnRules);
            registerSpawnPlacement(event, FURY.get(), SpawnRulesUtil::checkAnyLightMonsterSpawnRules);
            registerSpawnPlacement(event, HARPY.get(), SpawnRulesUtil::checkAnyLightMonsterSpawnRules);
            registerSpawnPlacement(event, MAD_COW.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, SIREN.get(), Siren::checkSirenSpawnRules);
            registerSpawnPlacement(event, STYMPHALIAN.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, DRYAD.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, LAMPAD.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, NAIAD.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, SATYR.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, TRITON.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, GORGON.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, MINOTAUR.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, SHADE.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, CERASTES.get(), Cerastes::checkCerastesSpawnRules);
            registerSpawnPlacement(event, AUTOMATON.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, ORTHUS.get(), SpawnRulesUtil::checkMonsterSpawnRules);
            registerSpawnPlacement(event, PEGASUS.get(), Mob::checkMobSpawnRules);
            registerSpawnPlacement(event, UNICORN.get(), Mob::checkMobSpawnRules);
            registerSpawnPlacement(event, GIGANTE.get(), SpawnRulesUtil::checkMonsterSpawnRules);
        }

        /**
         * Helper to register mob attributes.
         */
        private static <T extends Mob> void register(final EntityAttributeCreationEvent event, final EntityType<T> entityType,
                                                     final Supplier<AttributeSupplier.Builder> attributeSupplier) {
            event.put(entityType, attributeSupplier.get().build());
        }

        /**
         * Helper to register a single spawn placement during the Forge event.
         */
        private static <T extends Mob> void registerSpawnPlacement(final RegisterSpawnPlacementsEvent event, final EntityType<T> entityType,
                                                                   final SpawnPlacements.SpawnPredicate<T> placementPredicate) {
            final SpawnPlacementType placementType = entityType.getCategory() == MobCategory.WATER_CREATURE
                    ? SpawnPlacementTypes.IN_WATER : SpawnPlacementTypes.ON_GROUND;
            final SpawnPlacements.SpawnPredicate<T> placement = (entity, level, reason, pos, rand) ->
                    HBConfig.CONFIG.spawnMatchesDimension(level.getLevel()) && placementPredicate.test(entity, level, reason, pos, rand);
            event.register(entityType, placementType, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, placement, RegisterSpawnPlacementsEvent.Operation.AND);
        }

        // Projectiles / misc
        public static final DeferredHolder<EntityType<?>, EntityType<BronzeFeather>> BRONZE_FEATHER = register("bronze_feather", id ->
                EntityType.Builder.<BronzeFeather>of(BronzeFeather::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10));
        public static final DeferredHolder<EntityType<?>, EntityType<Curse>> CURSE = register("curse", id ->
                EntityType.Builder.<Curse>of(Curse::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10));
        public static final DeferredHolder<EntityType<?>, EntityType<CurseOfCirce>> CURSE_OF_CIRCE = register("curse_of_circe", id ->
                EntityType.Builder.<CurseOfCirce>of(CurseOfCirce::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10));
        public static final DeferredHolder<EntityType<?>, EntityType<Discus>> DISCUS = register("discus", id ->
                EntityType.Builder.<Discus>of(Discus::new, MobCategory.MISC)
                        .sized(0.45F, 0.45F).noSummon().clientTrackingRange(4).updateInterval(10));
        public static final DeferredHolder<EntityType<?>, EntityType<DragonTooth>> DRAGON_TOOTH = register("dragon_tooth", id ->
                EntityType.Builder.<DragonTooth>of(DragonTooth::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10));
        public static final DeferredHolder<EntityType<?>, EntityType<DragonToothHook>> DRAGON_TOOTH_HOOK = register("dragon_tooth_hook", id ->
                EntityType.Builder.<DragonToothHook>of(DragonToothHook::new, MobCategory.MISC)
                        .noSave().noSummon().sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(5));
        public static final DeferredHolder<EntityType<?>, EntityType<GreekFire>> GREEK_FIRE = register("greek_fire", id ->
                EntityType.Builder.<GreekFire>of(GreekFire::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10));
        public static final DeferredHolder<EntityType<?>, EntityType<HealingSpell>> HEALING_SPELL = register("healing_spell", id ->
                EntityType.Builder.<HealingSpell>of(HealingSpell::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10));
        public static final DeferredHolder<EntityType<?>, EntityType<OrthusHead>> ORTHUS_HEAD = register("orthus_head", id ->
                EntityType.Builder.<OrthusHead>of(OrthusHead::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10));
        public static final DeferredHolder<EntityType<?>, EntityType<PoisonSpit>> POISON_SPIT = register("poison_spit", id ->
                EntityType.Builder.<PoisonSpit>of(PoisonSpit::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10));
        public static final DeferredHolder<EntityType<?>, EntityType<Spear>> SPEAR = register("spear", id ->
                EntityType.Builder.<Spear>of(Spear::new, MobCategory.MISC)
                        .sized(0.5F, 0.5F).noSummon().clientTrackingRange(4).updateInterval(20));
        public static final DeferredHolder<EntityType<?>, EntityType<ThrowingAxe>> THROWING_AXE = register("throwing_axe", id ->
                EntityType.Builder.<ThrowingAxe>of(ThrowingAxe::new, MobCategory.MISC)
                        .sized(0.5F, 0.5F).noSummon().clientTrackingRange(4).updateInterval(20));
        public static final DeferredHolder<EntityType<?>, EntityType<WaterSpell>> WATER_SPELL = register("water_spell", id ->
                EntityType.Builder.<WaterSpell>of(WaterSpell::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10));
        public static final DeferredHolder<EntityType<?>, EntityType<WebBall>> WEB_BALL = register("web_ball", id ->
                EntityType.Builder.<WebBall>of(WebBall::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10));

        // Mobs registered in F5a
        public static final DeferredHolder<EntityType<?>, EntityType<Whirl>> WHIRL = register("whirl", id ->
                EntityType.Builder.of(Whirl::new, MobCategory.WATER_CREATURE)
                        .notInPeaceful().sized(2.9F, 5.0F));
        public static final DeferredHolder<EntityType<?>, EntityType<Palladium>> PALLADIUM = register("palladium", id ->
                EntityType.Builder.of(Palladium::new, MobCategory.MISC)
                        .sized(0.98F, 2.24F).fireImmune());

        // Mobs (F5b-1)
        public static final DeferredHolder<EntityType<?>, EntityType<Ara>> ARA = register("ara", id ->
                EntityType.Builder.of(Ara::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.8F));
        public static final DeferredHolder<EntityType<?>, EntityType<BabySpider>> BABY_SPIDER = register("baby_spider", id ->
                EntityType.Builder.of(BabySpider::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(0.8F, 0.4F));
        public static final DeferredHolder<EntityType<?>, EntityType<Circe>> CIRCE = register("circe", id ->
                EntityType.Builder.of(Circe::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(0.6F, 1.8F));
        public static final DeferredHolder<EntityType<?>, EntityType<Cyclops>> CYCLOPS = register("cyclops", id ->
                EntityType.Builder.of(Cyclops::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(0.99F, 2.79F));
        public static final DeferredHolder<EntityType<?>, EntityType<Cyprian>> CYPRIAN = register("cyprian", id ->
                EntityType.Builder.of(Cyprian::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(1.39F, 2.49F));
        public static final DeferredHolder<EntityType<?>, EntityType<Centaur>> CENTAUR = register("centaur", id ->
                EntityType.Builder.of(Centaur::new, MobCategory.MONSTER)
                        .sized(1.39F, 2.49F));
        public static final DeferredHolder<EntityType<?>, EntityType<Drakaina>> DRAKAINA = register("drakaina", id ->
                EntityType.Builder.of(Drakaina::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(0.96F, 1.68F));
        public static final DeferredHolder<EntityType<?>, EntityType<Empusa>> EMPUSA = register("empusa", id ->
                EntityType.Builder.of(Empusa::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(0.67F, 1.98F));
        public static final DeferredHolder<EntityType<?>, EntityType<Fury>> FURY = register("fury", id ->
                EntityType.Builder.of(Fury::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(0.67F, 1.8F));
        public static final DeferredHolder<EntityType<?>, EntityType<Harpy>> HARPY = register("harpy", id ->
                EntityType.Builder.of(Harpy::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(0.67F, 1.8F));
        public static final DeferredHolder<EntityType<?>, EntityType<MadCow>> MAD_COW = register("mad_cow", id ->
                EntityType.Builder.of(MadCow::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(0.9F, 1.4F));
        public static final DeferredHolder<EntityType<?>, EntityType<Siren>> SIREN = register("siren", id ->
                EntityType.Builder.of(Siren::new, MobCategory.WATER_CREATURE)
                        .sized(0.67F, 1.8F));
        public static final DeferredHolder<EntityType<?>, EntityType<Stymphalian>> STYMPHALIAN = register("stymphalian", id ->
                EntityType.Builder.of(Stymphalian::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(0.6F, 0.9F));
        public static final DeferredHolder<EntityType<?>, EntityType<Dryad>> DRYAD = register("dryad", id ->
                EntityType.Builder.of(Dryad::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.8F));
        public static final DeferredHolder<EntityType<?>, EntityType<Elpis>> ELPIS = register("elpis", id ->
                EntityType.Builder.of(Elpis::new, MobCategory.CREATURE)
                        .sized(0.45F, 1.24F));
        public static final DeferredHolder<EntityType<?>, EntityType<Lampad>> LAMPAD = register("lampad", id ->
                EntityType.Builder.of(Lampad::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.8F));
        public static final DeferredHolder<EntityType<?>, EntityType<Makhai>> MAKHAI = register("makhai", id ->
                EntityType.Builder.of(Makhai::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.9F));
        public static final DeferredHolder<EntityType<?>, EntityType<Naiad>> NAIAD = register("naiad", id ->
                EntityType.Builder.of(Naiad::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.8F));
        public static final DeferredHolder<EntityType<?>, EntityType<Satyr>> SATYR = register("satyr", id ->
                EntityType.Builder.of(Satyr::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.8F));
        public static final DeferredHolder<EntityType<?>, EntityType<Sparti>> SPARTI = register("sparti", id ->
                EntityType.Builder.of(Sparti::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.98F));
        public static final DeferredHolder<EntityType<?>, EntityType<Triton>> TRITON = register("triton", id ->
                EntityType.Builder.of(Triton::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.8F));
        public static final DeferredHolder<EntityType<?>, EntityType<Gorgon>> GORGON = register("gorgon", id ->
                EntityType.Builder.of(Gorgon::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(0.8F, 1.9F));
        public static final DeferredHolder<EntityType<?>, EntityType<Minotaur>> MINOTAUR = register("minotaur", id ->
                EntityType.Builder.of(Minotaur::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(0.9F, 2.6F));
        public static final DeferredHolder<EntityType<?>, EntityType<Shade>> SHADE = register("shade", id ->
                EntityType.Builder.of(Shade::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(0.6F, 1.95F));
        public static final DeferredHolder<EntityType<?>, EntityType<Cerastes>> CERASTES = register("cerastes", id ->
                EntityType.Builder.of(Cerastes::new, MobCategory.CREATURE)
                        .notInPeaceful().sized(0.8F, 0.4F));
        public static final DeferredHolder<EntityType<?>, EntityType<Automaton>> AUTOMATON = register("automaton", id ->
                EntityType.Builder.of(Automaton::new, MobCategory.MONSTER)
                        .sized(1.6F, 3.2F));
        public static final DeferredHolder<EntityType<?>, EntityType<Arion>> ARION = register("arion", id ->
                EntityType.Builder.of(Arion::new, MobCategory.CREATURE)
                        .sized(1.3964844F, 1.6F));
        public static final DeferredHolder<EntityType<?>, EntityType<Pegasus>> PEGASUS = register("pegasus", id ->
                EntityType.Builder.of(Pegasus::new, MobCategory.CREATURE)
                        .sized(1.39F, 1.6F));
        public static final DeferredHolder<EntityType<?>, EntityType<Unicorn>> UNICORN = register("unicorn", id ->
                EntityType.Builder.of(Unicorn::new, MobCategory.CREATURE)
                        .sized(1.39F, 1.6F));
        public static final DeferredHolder<EntityType<?>, EntityType<GoldenRam>> GOLDEN_RAM = register("golden_ram", id ->
                EntityType.Builder.of(GoldenRam::new, MobCategory.CREATURE)
                        .sized(0.9F, 1.3F));
        public static final DeferredHolder<EntityType<?>, EntityType<Orthus>> ORTHUS = register("orthus", id ->
                EntityType.Builder.of(Orthus::new, MobCategory.CREATURE)
                        .sized(0.9F, 1.15F));

        public static final DeferredHolder<EntityType<?>, EntityType<Gigante>> GIGANTE = register("gigante", id ->
                EntityType.Builder.of(Gigante::new, MobCategory.MONSTER)
                        .sized(1.2F, 4.8F));

        public static final DeferredHolder<EntityType<?>, EntityType<CretanMinotaur>> CRETAN_MINOTAUR = register("cretan_minotaur", id ->
                EntityType.Builder.of(CretanMinotaur::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(1.575F, 4.44F));
        public static final DeferredHolder<EntityType<?>, EntityType<Arachne>> ARACHNE = register("arachne", id ->
                EntityType.Builder.of(Arachne::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(1.6F, 1.4F));
        public static final DeferredHolder<EntityType<?>, EntityType<Talos>> TALOS = register("talos", id ->
                EntityType.Builder.of(Talos::new, MobCategory.MONSTER)
                        .sized(3.2F, 6.4F));
        public static final DeferredHolder<EntityType<?>, EntityType<Cerberus>> CERBERUS = register("cerberus", id ->
                EntityType.Builder.of(Cerberus::new, MobCategory.MONSTER)
                        .sized(1.38F, 1.8F)
                        .fireImmune());
        public static final DeferredHolder<EntityType<?>, EntityType<BronzeBull>> BRONZE_BULL = register("bronze_bull", id ->
                EntityType.Builder.of(BronzeBull::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(1.68F, 1.6F)
                        .fireImmune());
        public static final DeferredHolder<EntityType<?>, EntityType<Scylla>> SCYLLA = register("scylla", id ->
                EntityType.Builder.of(Scylla::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(1.8F, 2.8F));
        public static final DeferredHolder<EntityType<?>, EntityType<GiantBoar>> GIANT_BOAR = register("giant_boar", id ->
                EntityType.Builder.of(GiantBoar::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(2.646F, 2.66F));
        public static final DeferredHolder<EntityType<?>, EntityType<Python>> PYTHON = register("python", id ->
                EntityType.Builder.of(Python::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(1.39F, 0.98F)
                        .clientTrackingRange(10));
        public static final DeferredHolder<EntityType<?>, EntityType<NemeanLion>> NEMEAN_LION = register("nemean_lion", id ->
                EntityType.Builder.of(NemeanLion::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(1.79F, 1.8F)
                        .clientTrackingRange(10));
        public static final DeferredHolder<EntityType<?>, EntityType<Hydra>> HYDRA = register("hydra", id ->
                EntityType.Builder.of(Hydra::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(3.8F, 3.2F)
                        .clientTrackingRange(10)
                        .fireImmune());
        public static final DeferredHolder<EntityType<?>, EntityType<HydraHead>> HYDRA_HEAD = register("hydra_head", id ->
                EntityType.Builder.of(HydraHead::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(0.96F, 1.48F)
                        .fireImmune()
                        .clientTrackingRange(10));
        public static final DeferredHolder<EntityType<?>, EntityType<Charybdis>> CHARYBDIS = register("charybdis", id ->
                EntityType.Builder.of(Charybdis::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(3.0F, 3.0F)
                        .fireImmune()
                        .clientTrackingRange(10));
        public static final DeferredHolder<EntityType<?>, EntityType<Geryon>> GERYON = register("geryon", id ->
                EntityType.Builder.of(Geryon::new, MobCategory.MONSTER)
                        .notInPeaceful().sized(1.98F, 4.96F)
                        .fireImmune()
                        .clientTrackingRange(10));

        private static <T extends net.minecraft.world.entity.Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(final String name, final Function<Identifier, EntityType.Builder<T>> factory) {
            return ENTITY_TYPES.register(name, id -> factory.apply(id).build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
        }
    }

    public static final class BlockEntityReg {

        public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MobHeadBlockEntity>> CERBERUS_HEAD = BLOCK_ENTITY_TYPES.register("cerberus_head", () ->
                new BlockEntityType<>((pos, state) ->
                                new MobHeadBlockEntity(BlockEntityReg.CERBERUS_HEAD.get(), pos, state),
                        BlockReg.CERBERUS_HEAD.get()));

        public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MobHeadBlockEntity>> GIGANTE_HEAD = BLOCK_ENTITY_TYPES.register("gigante_head", () ->
                new BlockEntityType<>((pos, state) ->
                                new MobHeadBlockEntity(BlockEntityReg.GIGANTE_HEAD.get(), pos, state),
                        BlockReg.GIGANTE_HEAD.get()));

        public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MobHeadBlockEntity>> ORTHUS_HEAD = BLOCK_ENTITY_TYPES.register("orthus_head", () ->
                new BlockEntityType<>((pos, state) ->
                                new MobHeadBlockEntity(BlockEntityReg.ORTHUS_HEAD.get(), pos, state),
                        BlockReg.ORTHUS_HEAD.get()));

        public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VaseBlockEntity>> VASE = BLOCK_ENTITY_TYPES.register("vase", () -> {
            // create set of vase blocks using registry objects
            final Set<Block> vaseBlocks = new HashSet<>();
            for (final DeferredHolder<Block, Block> vase : BlockReg.TERRACOTTA_VASES) {
                vaseBlocks.add(vase.get());
            }
            // create block entity type
            return new BlockEntityType<>(VaseBlockEntity::new, vaseBlocks.toArray(new Block[0]));
        });

        public static void register() {
            // Force class initialization so all block entity types above are created.
        }
    }

    public static final class RecipeReg {

        public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SalveRecipe>> OLIVE_SALVE = RECIPE_SERIALIZERS.register("olive_salve",
                () -> SalveRecipe.SERIALIZER);

        public static void register() {
            // Force class initialization so all registry entries above are created.
        }
    }

    public static final class DataComponentReg {

        public static final DeferredHolder<DataComponentType<?>, DataComponentType<SalveData>> SALVE_DATA = DATA_COMPONENT_TYPES.register("salve_data",
                () -> DataComponentType.<SalveData>builder()
                        .persistent(SalveData.CODEC)
                        .networkSynchronized(SalveData.STREAM_CODEC)
                        .build());

        public static void register() {
            // Force class initialization so all registry entries above are created.
        }
    }

    public static final class ParticleReg {
        public static final DeferredHolder<net.minecraft.core.particles.ParticleType<?>, net.minecraft.core.particles.SimpleParticleType> GORGON = PARTICLE_TYPES.register(
                "gorgon", () -> new net.minecraft.core.particles.SimpleParticleType(false));

        public static void register() {
            // loads the class so its entries are added before the RegisterEvent fires
        }
    }

    public static final class StructureReg {
        public static final DeferredHolder<StructureType<?>, StructureType<MazeStructure>> MAZE_TYPE = STRUCTURE_TYPES.register("maze", () -> () -> MazeStructure.CODEC);
        public static final DeferredHolder<StructurePieceType, StructurePieceType> MAZE_PIECE = STRUCTURE_PIECE_TYPES.register("maze", () -> MazePiece::new);
        public static final DeferredHolder<StructureType<?>, StructureType<OceanVillageStructure>> OCEAN_VILLAGE = STRUCTURE_TYPES.register("ocean_village", () -> () -> OceanVillageStructure.CODEC);

        public static void register() {
            // Force class initialization so all registry entries above are created.
        }
    }

    public static final class StructureProcessorReg {
        public static final DeferredHolder<MapCodec<? extends StructureProcessor>, MapCodec<CentaurStructureProcessor>> CENTAUR = STRUCTURE_PROCESSOR_TYPES.register(
                "centaur", () -> CentaurStructureProcessor.CODEC);
        public static final DeferredHolder<MapCodec<? extends StructureProcessor>, MapCodec<SatyrStructureProcessor>> SATYR = STRUCTURE_PROCESSOR_TYPES.register(
                "satyr", () -> SatyrStructureProcessor.CODEC);
        public static final DeferredHolder<MapCodec<? extends StructureProcessor>, MapCodec<LocStructureProcessor>> LOC = STRUCTURE_PROCESSOR_TYPES.register(
                "loc", () -> LocStructureProcessor.CODEC);
        public static final DeferredHolder<MapCodec<? extends StructureProcessor>, MapCodec<OceanVillageStructureProcessor>> OCEAN_VILLAGE = STRUCTURE_PROCESSOR_TYPES.register(
                "ocean_village", () -> OceanVillageStructureProcessor.CODEC);

        public static void register() {
            // Force class initialization so all registry entries above are created.
        }
    }

    public static final class FeatureReg {
        public static final DeferredHolder<Feature<?>, Feature<TreeConfiguration>> OLIVE_TREE = FEATURES.register("olive_tree",
                () -> new OliveTreeFeature(TreeConfiguration.CODEC));
        public static final DeferredHolder<Feature<?>, Feature<TreeConfiguration>> HARPY_NEST = FEATURES.register("harpy_nest",
                () -> new HarpyNestFeature(TreeConfiguration.CODEC));

        public static void register() {
            // Force class initialization so all registry entries above are created.
        }
    }

    public static final class PlacementTypeReg {
        public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<DimensionFilter>> DIMENSION_FILTER = PLACEMENT_MODIFIER_TYPES.register(
                "dimension", () -> () -> DimensionFilter.CODEC);

        public static void register() {
            // Force class initialization so all registry entries above are created.
        }
    }

    public static final class StructureModifierReg {
        public static final DeferredHolder<MapCodec<? extends StructureModifier>, MapCodec<AddSpawnsStructureModifier>> ADD_SPAWN = STRUCTURE_MODIFIERS.register(
                "add_spawn", () -> AddSpawnsStructureModifier.CODEC);

        public static void register() {
            // Force class initialization so all registry entries above are created.
        }
    }
}

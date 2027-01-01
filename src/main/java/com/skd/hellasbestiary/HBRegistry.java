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
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.enchantment.Enchantment;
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
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LightBlock;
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
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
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
    private static final DeferredRegister<StructureProcessorType<?>> STRUCTURE_PROCESSOR_TYPES = DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, MODID);
    private static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_MODIFIER_TYPES = DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, MODID);
    private static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);
    private static final DeferredRegister<MapCodec<? extends StructureModifier>> STRUCTURE_MODIFIERS = DeferredRegister.create(NeoForgeRegistries.Keys.STRUCTURE_MODIFIER_SERIALIZERS, MODID);
    private static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, MODID);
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
        final List<ResourceLocation> questIds = new ArrayList<>();
        // add each non-disabled quest to the list
        for (final Map.Entry<ResourceLocation, Quest> entry : HellasBestiary.QUEST_MAP.entrySet()) {
            if (!entry.getValue().isDisabled()) {
                questIds.add(entry.getKey());
            }
        }
        // sort by namespace and path
        questIds.sort(ResourceLocation::compareNamespaced);
        // add itemstack for each quest
        for (final ResourceLocation questId : questIds) {
            output.accept(Quest.createQuestItemStack(questId));
        }
    }

    private static void addEnchantedBook(final CreativeModeTab.Output output,
                                         final net.minecraft.core.HolderLookup.RegistryLookup<Enchantment> enchantments,
                                         final ResourceKey<Enchantment> key, final int level) {
        enchantments.get(key).ifPresent(holder -> output.accept(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(holder, level))));
    }

    private HBRegistry() {
    }

    public static void register(final IEventBus modBus) {
        BlockReg.register();
        BlockEntityReg.register();
        HBArmorMaterials.register(modBus);
        BLOCKS.register(modBus);
        ARMOR_MATERIALS.register(modBus);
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
                BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SoundType.STONE));
        public static final PolishedFamily MARBLE = registerBlockPolishedEtc("marble",
                BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SoundType.STONE));
        public static final ChiseledFamily CRETAN_STONE = registerBlockPolishedChiseledAndBricks("cretan_stone",
                BlockBehaviour.Properties.of().mapColor(MapColor.CLAY).requiresCorrectToolForDrops().strength(80.0F, 3600.0F).sound(SoundType.STONE));

        public static final WoodFamily OLIVE = registerLogsPlanksEtc("olive", 2.0F, 3.0F,
                MapColor.WOOD, MapColor.SAND, 5, 5, 20, OLIVE_SET_TYPE);
        public static final WoodFamily POMEGRANATE = registerLogsPlanksEtc("pomegranate", 2.2F, 3.0F,
                MapColor.TERRACOTTA_PURPLE, MapColor.CRIMSON_STEM, 0, 0, 0, POMEGRANATE_SET_TYPE);

        public static final DeferredHolder<Block, Block> OLIVE_LEAVES = registerLeaves("olive", 30, 60);
        public static final DeferredHolder<Block, Block> POMEGRANATE_LEAVES = registerLeaves("pomegranate", 0, 0);
        public static final DeferredHolder<Block, Block> GOLDEN_LEAVES = registerLeaves("golden", 30, 60);

        public static final DeferredHolder<Block, Block> BRONZE_BLOCK = BLOCKS.register("bronze_block", () ->
                new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN)
                        .requiresCorrectToolForDrops().strength(3.0F, 6.0F)
                        .sound(SoundType.METAL)));
        public static final DeferredHolder<Block, Block> ICHOR_INFUSED_GEARBOX = BLOCKS.register("ichor_infused_gearbox", () ->
                new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE)
                        .requiresCorrectToolForDrops().strength(3.0F, 6.0F)
                        .sound(SoundType.METAL)));
        public static final DeferredHolder<Block, Block> LIGHT = BLOCKS.register("light", () ->
                new LightBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LIGHT)));
        public static final DeferredHolder<Block, Block> PALLADIUM_LIGHT = BLOCKS.register("palladium_light", () ->
                new PalladiumLightBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LIGHT)
                        .lightLevel(b -> b.getValue(PalladiumLightBlock.LEVEL))));
        public static final DeferredHolder<Block, Block> NEST = BLOCKS.register("nest", () ->
                new NestBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN)
                        .strength(0.5F).sound(SoundType.GRASS)
                        .hasPostProcess((s, r, p) -> true).noOcclusion()));
        public static final DeferredHolder<Block, Block> WILD_ROSE = BLOCKS.register("wild_rose", () ->
                new WildRoseBlock(MobEffects.SATURATION, 9,
                        BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak()
                                .pushReaction(PushReaction.DESTROY).sound(SoundType.GRASS)));
        public static final DeferredHolder<Block, Block> REEDS = BLOCKS.register("reeds", () ->
                new ReedsBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WATER).noCollission().instabreak()
                        .offsetType(BlockBehaviour.OffsetType.XZ).randomTicks().replaceable()
                        .pushReaction(PushReaction.DESTROY).sound(SoundType.CROP)));

        public static final DeferredHolder<Block, Block> TERRACOTTA_VASE = BLOCKS.register("terracotta_vase", () ->
                new VaseBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE)
                        .strength(0.5F, 1.0F).noOcclusion()));
        public static final List<DeferredHolder<Block, Block>> TERRACOTTA_VASES = new ArrayList<>();
        public static final DeferredHolder<Block, Block> MYSTERIOUS_BOX = BLOCKS.register("mysterious_box", () ->
                new MysteriousBoxBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                        .strength(0.8F, 3.0F).sound(SoundType.WOOD).noOcclusion()));
        public static final DeferredHolder<Block, Block> GIGANTE_HEAD = BLOCKS.register("gigante_head", () ->
                new MobHeadBlock(BlockEntityReg.GIGANTE_HEAD, BlockBehaviour.Properties.of().strength(1.0F).noOcclusion()));
        public static final DeferredHolder<Block, Block> ORTHUS_HEAD = BLOCKS.register("orthus_head", () ->
                new OrthusHeadBlock(BlockEntityReg.ORTHUS_HEAD, BlockBehaviour.Properties.of().strength(1.0F).noOcclusion()));
        public static final DeferredHolder<Block, Block> CERBERUS_HEAD = BLOCKS.register("cerberus_head", () ->
                new CerberusHeadBlock(BlockEntityReg.CERBERUS_HEAD, BlockBehaviour.Properties.of().strength(1.0F).noOcclusion()));
        public static final DeferredHolder<Block, Block> OIL_LAMP = BLOCKS.register("oil_lamp", () ->
                new OilLampBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN)
                        .noOcclusion().lightLevel(b -> b.getValue(OilLampBlock.LIT) ? 11 : 0).strength(0.2F, 0.1F)));
        public static final DeferredHolder<Block, Block> OLIVE_OIL = BLOCKS.register("olive_oil", () ->
                new OliveOilBlock(BlockBehaviour.Properties.of().mapColor(MapColor.FIRE)
                        .noOcclusion().noCollission().instabreak()
                        .randomTicks().lightLevel(b -> b.getValue(OliveOilBlock.LIT) ? 11 : 0).sound(SoundType.WET_GRASS)));
        public static final DeferredHolder<Block, Block> GOLDEN_STRING = BLOCKS.register("golden_string", () ->
                new GoldenStringBlock(BlockBehaviour.Properties.of()
                        .lightLevel(b -> 8).instabreak().noCollission().noOcclusion().sound(SoundType.WOOL)));
        public static final DeferredHolder<Block, Block> OLIVE_SAPLING = BLOCKS.register("olive_sapling", () ->
                new SaplingBlock(OliveTreeGrower.GROWER, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT)
                        .noCollission().randomTicks().instabreak().pushReaction(PushReaction.DESTROY).sound(SoundType.GRASS)));
        public static final DeferredHolder<Block, Block> POMEGRANATE_SAPLING = BLOCKS.register("pomegranate_sapling", () ->
                new PomegranateSaplingBlock(PomegranateTreeGrower.GROWER, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT)
                        .noCollission().randomTicks().instabreak().pushReaction(PushReaction.DESTROY).sound(SoundType.GRASS)));
        public static final DeferredHolder<Block, Block> GOLDEN_SAPLING = BLOCKS.register("golden_sapling", () ->
                new SaplingBlock(GoldenTreeGrower.GROWER, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT)
                        .noCollission().randomTicks().instabreak().pushReaction(PushReaction.DESTROY).sound(SoundType.GRASS)));

        static {
            TERRACOTTA_VASES.add(TERRACOTTA_VASE);
            ItemReg.registerItemBlock(TERRACOTTA_VASE);
            for (DyeColor dyeColor : DyeColor.values()) {
                final DeferredHolder<Block, Block> vase = BLOCKS.register(dyeColor.getSerializedName() + "_terracotta_vase", () ->
                        new VaseBlock(BlockBehaviour.Properties.of().mapColor(dyeColor.getMapColor())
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
            final BlockBehaviour.Properties woodProperties = BlockBehaviour.Properties.of()
                    .mapColor(side)
                    .strength(strength, hardness).sound(SoundType.WOOD);
            // create properties to apply to log (multiple material colors)
            final BlockBehaviour.Properties logProperties = BlockBehaviour.Properties.of()
                    .mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? top : side)
                    .strength(strength, hardness).sound(SoundType.WOOD);
            // create properties to apply to doors and trapdoors
            final BlockBehaviour.Properties doorProperties = BlockBehaviour.Properties.of()
                    .mapColor(side)
                    .strength(strength, hardness).sound(SoundType.WOOD)
                    .noOcclusion().isValidSpawn((b, i, p, a) -> false);

            // register blocks
            final DeferredHolder<Block, Block> strippedLog = BLOCKS.register("stripped_" + registryName + "_log", () ->
                    new RotatedPillarBlock(woodProperties) {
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
            final DeferredHolder<Block, Block> strippedWood = BLOCKS.register("stripped_" + registryName + "_wood", () ->
                    new RotatedPillarBlock(woodProperties) {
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
            final DeferredHolder<Block, Block> log = BLOCKS.register(registryName + "_log", () ->
                    new RotatedPillarBlock(logProperties) {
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
            final DeferredHolder<Block, Block> wood = BLOCKS.register(registryName + "_wood", () ->
                    new RotatedPillarBlock(woodProperties) {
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
            final DeferredHolder<Block, Block> planks = BLOCKS.register(registryName + "_planks", () ->
                    new Block(woodProperties) {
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
            final DeferredHolder<Block, Block> slab = BLOCKS.register(registryName + "_slab", () ->
                    new SlabBlock(woodProperties) {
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
            final DeferredHolder<Block, Block> stairs = BLOCKS.register(registryName + "_stairs", () ->
                    new StairBlock(planks.get().defaultBlockState(), woodProperties) {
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
            final DeferredHolder<Block, Block> door = BLOCKS.register(registryName + "_door", () -> new DoorBlock(blockSetType, doorProperties));
            final DeferredHolder<Block, Block> trapdoor = BLOCKS.register(registryName + "_trapdoor", () -> new TrapDoorBlock(blockSetType, doorProperties));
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
            final DeferredHolder<Block, Block> leaves = BLOCKS.register(registryName + "_leaves", () ->
                    new LeavesBlock(BlockBehaviour.Properties.of()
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
                    }
            );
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
        private static PolishedFamily registerBlockPolishedEtc(final String registryName, final BlockBehaviour.Properties properties) {
            // raw, slab, and stairs
            final DeferredHolder<Block, Block> raw = BLOCKS.register(registryName, () -> new Block(properties));
            final DeferredHolder<Block, Block> slab = BLOCKS.register(registryName + "_slab", () -> new SlabBlock(properties));
            final DeferredHolder<Block, Block> stairs = BLOCKS.register(registryName + "_stairs", () -> new StairBlock(raw.get().defaultBlockState(), properties));
            // polished, slab, and stairs
            final DeferredHolder<Block, Block> polished = BLOCKS.register("polished_" + registryName, () -> new Block(properties));
            final DeferredHolder<Block, Block> polishedSlab = BLOCKS.register("polished_" + registryName + "_slab", () -> new SlabBlock(properties));
            final DeferredHolder<Block, Block> polishedStairs = BLOCKS.register("polished_" + registryName + "_stairs", () -> new StairBlock(polished.get().defaultBlockState(), properties));
            // pillar
            final DeferredHolder<Block, Block> pillar = BLOCKS.register(registryName + "_pillar", () -> new PillarBlock(properties));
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
        private static ChiseledFamily registerBlockPolishedChiseledAndBricks(final String registryName, final BlockBehaviour.Properties properties) {
            // raw, polished, chiseled, brick, and chiseled_brick
            final DeferredHolder<Block, Block> raw = BLOCKS.register(registryName, () -> new Block(properties));
            final DeferredHolder<Block, Block> chiseled = BLOCKS.register("chiseled_" + registryName, () -> new Block(properties));
            final DeferredHolder<Block, Block> polished = BLOCKS.register("polished_" + registryName, () -> new Block(properties));
            final DeferredHolder<Block, Block> crackedPolished = BLOCKS.register("cracked_polished_" + registryName, () -> new Block(properties));
            final DeferredHolder<Block, Block> brick = BLOCKS.register(registryName + "_brick", () -> new Block(properties));
            final DeferredHolder<Block, Block> chiseledBrick = BLOCKS.register("chiseled_" + registryName + "_brick", () -> new Block(properties));
            final DeferredHolder<Block, Block> crackedBrick = BLOCKS.register("cracked_" + registryName + "_brick", () -> new Block(properties));
            ItemReg.registerItemBlock(raw);
            ItemReg.registerItemBlock(chiseled);
            ItemReg.registerItemBlock(polished);
            ItemReg.registerItemBlock(crackedPolished);
            ItemReg.registerItemBlock(brick);
            ItemReg.registerItemBlock(chiseledBrick);
            ItemReg.registerItemBlock(crackedBrick);
            return new ChiseledFamily(raw, chiseled, polished, crackedPolished, brick, chiseledBrick, crackedBrick);
        }

        private static Boolean allowsSpawnOnLeaves(BlockState state, BlockGetter reader, BlockPos pos, EntityType<?> entity) {
            return entity == EntityType.OCELOT || entity == EntityType.PARROT || entity == EntityReg.DRYAD.get() || entity == EntityReg.LAMPAD.get();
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
        private static final java.util.function.Supplier<FoodProperties> POMEGRANATE_FOOD = () -> new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F)
                .effect(new MobEffectInstance(MobEffectReg.PRISONER_OF_HADES, 6000), 1.0F)
                .build();
        private static final FoodProperties AMBROSIA_FOOD = new FoodProperties.Builder().nutrition(4).saturationModifier(1.2F).alwaysEdible()
                .effect(new MobEffectInstance(MobEffects.REGENERATION, 400, 1), 1.0F)
                .effect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 800, 0), 1.0F)
                .effect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0), 1.0F)
                .effect(new MobEffectInstance(MobEffects.ABSORPTION, 2400, 3), 1.0F).build();
        private static final FoodProperties OLIVE_SALVE_FOOD = new FoodProperties.Builder().alwaysEdible().build();
        private static final FoodProperties PINECONE_FOOD = new FoodProperties.Builder().nutrition(1).saturationModifier(0.0125F).build();

        public static final List<DeferredHolder<? extends Item, ? extends Item>> ITEM_LIST = new ArrayList<>();
        public static final List<DeferredHolder<Item, BlockItem>> BLOCK_ITEM_LIST = new ArrayList<>();

        //// LEGENDARY TOOLS AND ITEMS (partial - F3a only) ////
        public static final DeferredHolder<Item, Item> MIRROR = registerItem("mirror", () -> new Item(new Item.Properties().stacksTo(1)));
        // HORN is referenced by AMBROSIA; declared here to avoid forward reference.
        public static final DeferredHolder<Item, Item> HORN = registerItem("horn", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> AMBROSIA = registerItem("ambrosia", () ->
                new HasCraftRemainderItem(() -> HORN.get(), new Item.Properties().food(AMBROSIA_FOOD).rarity(Rarity.EPIC)));
        public static final DeferredHolder<Item, Item> GOLDEN_FLEECE = registerItem("golden_fleece", () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredHolder<Item, Item> PALLADIUM = registerItem("palladium", () ->
                new com.skd.hellasbestiary.item.PalladiumItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(1)));
        public static final DeferredHolder<Item, Item> ICHOR = registerItem("ichor", () -> new Item(new Item.Properties().rarity(Rarity.RARE)) {
            @Override
            public boolean isFoil(ItemStack stack) {
                return true;
            }
        });
        public static final DeferredHolder<Item, Item> BRONZE_FEATHER = registerItem("bronze_feather", () ->
                new BronzeFeatherItem(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredHolder<Item, Item> DRAGON_TOOTH = registerItem("dragon_tooth", () ->
                new DragonToothItem(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredHolder<Item, Item> CONCH = registerItem("conch", () ->
                new ConchItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(1).durability(64)));
        public static final DeferredHolder<Item, Item> UNICORN_HORN = registerItem("unicorn_horn", () ->
                new UnicornHornItem(new Item.Properties().rarity(Rarity.UNCOMMON).durability(44)));
        public static final DeferredHolder<Item, Item> BAG_OF_WIND = registerItem("bag_of_wind", () ->
                new BagOfWindItem(new Item.Properties().rarity(Rarity.RARE).durability(24)));
        public static final DeferredHolder<Item, Item> STAFF_OF_HEALING = registerItem("staff_of_healing", () ->
                new StaffOfHealingItem(new Item.Properties().rarity(Rarity.RARE).durability(384)));
        public static final DeferredHolder<Item, Item> HORN_OF_PLENTY = registerItem("horn_of_plenty", () ->
                new HornOfPlentyItem(() -> HORN.get(), new Item.Properties().durability(24).rarity(Rarity.UNCOMMON)));
        public static final DeferredHolder<Item, Item> GOLDEN_BALL = registerItem("golden_ball", () ->
                new GoldenBallItem(new Item.Properties().rarity(Rarity.UNCOMMON).durability(680)));
        public static final DeferredHolder<Item, Item> SPIDER_BANNER_PATTERN = registerItem("spider_banner_pattern", () ->
                new net.minecraft.world.item.BannerPatternItem(BannerPatternReg.SPIDER_PATTERN_ITEM,
                        new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

        //// MISC ITEMS ////
        public static final DeferredHolder<Item, Item> OLIVES = registerItem("olives", () -> new Item(new Item.Properties().food(OLIVES_FOOD)));
        public static final DeferredHolder<Item, Item> OLIVE_OIL = registerItem("olive_oil", () ->
                new OliveOilItem(BlockReg.OLIVE_OIL.get(), new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)));
        public static final DeferredHolder<Item, Item> OLIVE_SALVE = registerItem("olive_salve", () ->
                new OliveSalveItem(new Item.Properties().stacksTo(1).food(OLIVE_SALVE_FOOD)));
        public static final DeferredHolder<Item, Item> POMEGRANATE = registerItem("pomegranate", () -> new Item(new Item.Properties().food(POMEGRANATE_FOOD.get())));
        public static final DeferredHolder<Item, Item> QUEST = registerItem("quest", () -> new QuestItem(new Item.Properties()));
        public static final DeferredHolder<Item, Item> PANFLUTE = registerItem("panflute", () ->
                new InstrumentItem(new Item.Properties().stacksTo(1), () -> SoundEvents.NOTE_BLOCK_FLUTE.value()));
        public static final DeferredHolder<Item, Item> WOODEN_LYRE = registerItem("wooden_lyre", () ->
                new InstrumentItem(new Item.Properties().stacksTo(1), () -> SoundEvents.NOTE_BLOCK_HARP.value()));
        public static final DeferredHolder<Item, Item> GOLDEN_LYRE = registerItem("golden_lyre", () ->
                new InstrumentItem(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1), () -> SoundEvents.NOTE_BLOCK_GUITAR.value()));

        //// CRAFTING MATERIALS ////
        public static final DeferredHolder<Item, Item> AVERNAL_FEATHER = registerItem("avernal_feather", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> AVERNAL_HAIR = registerItem("avernal_hair", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> AVERNAL_WING = registerItem("avernal_wing", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> AVERNAL_HIDE = registerItem("avernal_hide", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> AVERNAL_CLAW = registerItem("avernal_claw", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> AVERNAL_SHARD = registerItem("avernal_shard", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> ICHOR_INFUSED_GEAR = registerItem("ichor_infused_gear", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> GOLDEN_STRING = registerItem("golden_string", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> GORGON_BLOOD = registerItem("gorgon_blood", () ->
                new GorgonBloodItem(new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)
                        .food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.1F).alwaysEdible().build())));
        public static final DeferredHolder<Item, Item> BOAR_EAR = registerItem("boar_ear", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> BOAR_TUSK = registerItem("boar_tusk", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> DEADLY_FANG = registerItem("deadly_fang", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> GOLDEN_BRIDLE = registerItem("golden_bridle", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> PINECONE = registerItem("pinecone", () -> new Item(new Item.Properties().food(PINECONE_FOOD)));
        public static final DeferredHolder<Item, Item> SCYLLA_BONE = registerItem("scylla_bone", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> SNAKESKIN = registerItem("snakeskin", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> TOUGH_SNAKESKIN = registerItem("tough_snakeskin", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

        //// SPECIAL MATERIALS ////
        public static final DeferredHolder<Item, Item> HEART_OF_TALOS = registerItem("heart_of_talos", () ->
                new Item(new Item.Properties().rarity(Rarity.RARE).stacksTo(16)));

        //// BRONZE SCRAP ////
        public static final DeferredHolder<Item, Item> BRONZE_INGOT = registerItem("bronze_ingot", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> BRONZE_NUGGET = registerItem("bronze_nugget", () -> new Item(new Item.Properties()));
        public static final DeferredHolder<Item, Item> BRONZE_BOWL = registerItem("bronze_bowl", () -> new BronzeScrapItem(new Item.Properties()));
        public static final DeferredHolder<Item, Item> BRONZE_COINS = registerItem("bronze_coins", () -> new BronzeScrapItem(new Item.Properties()));
        public static final DeferredHolder<Item, Item> BRONZE_CUIRASS = registerItem("bronze_cuirass", () -> new BronzeScrapItem(new Item.Properties()));
        public static final DeferredHolder<Item, Item> BRONZE_FIGURINE = registerItem("bronze_figurine", () -> new BronzeScrapItem(new Item.Properties()));
        public static final DeferredHolder<Item, Item> BRONZE_GOBLET = registerItem("bronze_goblet", () -> new BronzeScrapItem(new Item.Properties()));
        public static final DeferredHolder<Item, Item> BRONZE_HELMET = registerItem("bronze_helmet", () -> new BronzeScrapItem(new Item.Properties()));
        public static final DeferredHolder<Item, Item> BRONZE_SHIELD = registerItem("bronze_shield", () -> new BronzeScrapItem(new Item.Properties()));
        public static final DeferredHolder<Item, Item> BRONZE_VASE = registerItem("bronze_vase", () -> new BronzeScrapItem(new Item.Properties()));

        //// WEAPONS ////
        public static final DeferredHolder<Item, Item> WOODEN_CLUB = registerItem("wooden_club", () ->
                new ClubItem(Tiers.WOOD, new Item.Properties().stacksTo(1)));
        public static final DeferredHolder<Item, Item> STONE_CLUB = registerItem("stone_club", () ->
                new ClubItem(Tiers.STONE, new Item.Properties().stacksTo(1)));
        public static final DeferredHolder<Item, Item> IRON_CLUB = registerItem("iron_club", () ->
                new ClubItem(Tiers.IRON, new Item.Properties().stacksTo(1)));
        public static final DeferredHolder<Item, Item> BIDENT = registerItem("bident", () ->
                new BidentItem(HBTiers.BIDENT, new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredHolder<Item, Item> WOODEN_SPEAR = registerItem("wooden_spear", () ->
                new SpearItem(Tiers.WOOD, new Item.Properties()));
        public static final DeferredHolder<Item, Item> FLINT_SPEAR = registerItem("flint_spear", () ->
                new SpearItem(HBTiers.FLINT, new Item.Properties()));
        public static final DeferredHolder<Item, Item> STONE_SPEAR = registerItem("stone_spear", () ->
                new SpearItem(Tiers.STONE, new Item.Properties()));
        public static final DeferredHolder<Item, Item> IRON_SPEAR = registerItem("iron_spear", () ->
                new SpearItem(Tiers.IRON, new Item.Properties()));
        public static final DeferredHolder<Item, Item> GOLDEN_SPEAR = registerItem("golden_spear", () ->
                new SpearItem(Tiers.GOLD, new Item.Properties()));
        public static final DeferredHolder<Item, Item> DIAMOND_SPEAR = registerItem("diamond_spear", () ->
                new SpearItem(Tiers.DIAMOND, new Item.Properties()));
        public static final DeferredHolder<Item, Item> NETHERITE_SPEAR = registerItem("netherite_spear", () ->
                new SpearItem(Tiers.NETHERITE, new Item.Properties()));
        public static final DeferredHolder<Item, Item> FLINT_KNIFE = registerItem("flint_knife", () ->
                new KnifeItem(HBTiers.FLINT, 3, -1.7F, -1.0F, new Item.Properties().stacksTo(1)));
        public static final DeferredHolder<Item, Item> IVORY_SWORD = registerItem("ivory_sword", () ->
                new IvorySwordItem(HBTiers.IVORY, 3, -2.2F, new Item.Properties().stacksTo(1)));
        public static final DeferredHolder<Item, Item> THROWING_AXE = registerItem("throwing_axe", () ->
                new ThrowingAxeItem(Tiers.IRON, 6.0F, -3.1F, new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredHolder<Item, Item> THYRSUS = registerItem("thyrsus", () ->
                new ThyrsusItem(HBTiers.THYRSUS, 2.5F, -2.2F, new Item.Properties()));

        //// LEGENDARY WEAPONS ////
        public static final DeferredHolder<Item, Item> THUNDERBOLT = registerItem("thunderbolt", () ->
                new ThunderboltItem(new Item.Properties().rarity(Rarity.UNCOMMON).durability(170)));
        public static final DeferredHolder<Item, Item> WAND_OF_CIRCE = registerItem("wand_of_circe", () ->
                new WandOfCirceItem(new Item.Properties().rarity(Rarity.RARE).durability(54)));
        public static final DeferredHolder<Item, Item> AVERNAL_BOW = registerItem("avernal_bow", () ->
                new EnchantedBowItem.AvernalBowItem(new Item.Properties().rarity(Rarity.UNCOMMON).durability(384)));
        public static final DeferredHolder<Item, Item> APOLLO_BOW = registerItem("apollo_bow", () ->
                new EnchantedBowItem.ApolloBowItem(new Item.Properties().rarity(Rarity.EPIC).durability(434)));
        public static final DeferredHolder<Item, Item> ARTEMIS_BOW = registerItem("artemis_bow", () ->
                new EnchantedBowItem.ArtemisBowItem(new Item.Properties().rarity(Rarity.EPIC).durability(434)));
        public static final DeferredHolder<Item, Item> DISCUS = registerItem("discus", () ->
                new DiscusItem(new Item.Properties().stacksTo(16)));
        public static final DeferredHolder<Item, Item> GREEK_FIRE = registerItem("greek_fire", () ->
                new GreekFireItem(new Item.Properties().stacksTo(16)));
        public static final DeferredHolder<Item, Item> WEB_BALL = registerItem("web_ball", () ->
                new WebBallItem(new Item.Properties().stacksTo(16)));
        public static final DeferredHolder<Item, Item> DRAGON_TOOTH_ROD = registerItem("dragon_tooth_rod", () ->
                new DragonToothRodItem(new Item.Properties().rarity(Rarity.EPIC).durability(128)));

        //// ARMOR ////
        public static final DeferredHolder<Item, Item> HELLENIC_HELMET = registerItem("hellenic_helmet", () ->
                new HellenicArmorItem(HBArmorMaterials.HELLENIC, ArmorItem.Type.HELMET,
                        new Item.Properties().rarity(Rarity.UNCOMMON).durability(ArmorItem.Type.HELMET.getDurability(26))));
        public static final DeferredHolder<Item, Item> HELLENIC_CHESTPLATE = registerItem("hellenic_chestplate", () ->
                new HellenicArmorItem(HBArmorMaterials.HELLENIC, ArmorItem.Type.CHESTPLATE,
                        new Item.Properties().rarity(Rarity.UNCOMMON).durability(ArmorItem.Type.CHESTPLATE.getDurability(26))));
        public static final DeferredHolder<Item, Item> HELLENIC_LEGGINGS = registerItem("hellenic_leggings", () ->
                new HellenicArmorItem(HBArmorMaterials.HELLENIC, ArmorItem.Type.LEGGINGS,
                        new Item.Properties().rarity(Rarity.UNCOMMON).durability(ArmorItem.Type.LEGGINGS.getDurability(26))));
        public static final DeferredHolder<Item, Item> HELLENIC_BOOTS = registerItem("hellenic_boots", () ->
                new HellenicArmorItem(HBArmorMaterials.HELLENIC, ArmorItem.Type.BOOTS,
                        new Item.Properties().rarity(Rarity.UNCOMMON).durability(ArmorItem.Type.BOOTS.getDurability(26))));
        public static final DeferredHolder<Item, Item> SNAKESKIN_HELMET = registerItem("snakeskin_helmet", () ->
                new SnakeskinArmorItem(HBArmorMaterials.SNAKESKIN, ArmorItem.Type.HELMET,
                        new Item.Properties().rarity(Rarity.UNCOMMON).durability(ArmorItem.Type.HELMET.getDurability(16))));
        public static final DeferredHolder<Item, Item> SNAKESKIN_CHESTPLATE = registerItem("snakeskin_chestplate", () ->
                new SnakeskinArmorItem(HBArmorMaterials.SNAKESKIN, ArmorItem.Type.CHESTPLATE,
                        new Item.Properties().rarity(Rarity.UNCOMMON).durability(ArmorItem.Type.CHESTPLATE.getDurability(16))));
        public static final DeferredHolder<Item, Item> SNAKESKIN_LEGGINGS = registerItem("snakeskin_leggings", () ->
                new SnakeskinArmorItem(HBArmorMaterials.SNAKESKIN, ArmorItem.Type.LEGGINGS,
                        new Item.Properties().rarity(Rarity.UNCOMMON).durability(ArmorItem.Type.LEGGINGS.getDurability(16))));
        public static final DeferredHolder<Item, Item> SNAKESKIN_BOOTS = registerItem("snakeskin_boots", () ->
                new SnakeskinArmorItem(HBArmorMaterials.SNAKESKIN, ArmorItem.Type.BOOTS,
                        new Item.Properties().rarity(Rarity.UNCOMMON).durability(ArmorItem.Type.BOOTS.getDurability(16))));
        public static final DeferredHolder<Item, Item> HELM_OF_DARKNESS = registerItem("helm_of_darkness", () ->
                new HelmOfDarknessItem(HBArmorMaterials.AVERNAL,
                        new Item.Properties().rarity(Rarity.EPIC).durability(ArmorItem.Type.HELMET.getDurability(22))));
        public static final DeferredHolder<Item, Item> WINGED_SANDALS = registerItem("winged_sandals", () ->
                new WingedSandalsItem(HBArmorMaterials.WINGED,
                        new Item.Properties().rarity(Rarity.EPIC).durability(ArmorItem.Type.BOOTS.getDurability(12))));
        public static final DeferredHolder<Item, Item> ARA_SPAWN_EGG = registerSpawnEgg("ara_spawn_egg", EntityReg.ARA, 0xffffff, 0xbbbbbb);
        public static final DeferredHolder<Item, Item> BABY_SPIDER_SPAWN_EGG = registerSpawnEgg("baby_spider_spawn_egg", EntityReg.BABY_SPIDER, 0x1a1111, 0xa80e0e);
        public static final DeferredHolder<Item, Item> CIRCE_SPAWN_EGG = registerSpawnEgg("circe_spawn_egg", EntityReg.CIRCE, 0x844797, 0xe8c669);
        public static final DeferredHolder<Item, Item> CYCLOPS_SPAWN_EGG = registerSpawnEgg("cyclops_spawn_egg", EntityReg.CYCLOPS, 0xda662c, 0x2c1e0e);
        public static final DeferredHolder<Item, Item> CYPRIAN_SPAWN_EGG = registerSpawnEgg("cyprian_spawn_egg", EntityReg.CYPRIAN, 0x443626, 0x83251f);
        public static final DeferredHolder<Item, Item> CENTAUR_SPAWN_EGG = registerSpawnEgg("centaur_spawn_egg", EntityReg.CENTAUR, 0x734933, 0x83251f);
        public static final DeferredHolder<Item, Item> DRAKAINA_SPAWN_EGG = registerSpawnEgg("drakaina_spawn_egg", EntityReg.DRAKAINA, 0x724e36, 0x398046);
        public static final DeferredHolder<Item, Item> EMPUSA_SPAWN_EGG = registerSpawnEgg("empusa_spawn_egg", EntityReg.EMPUSA, 0x222222, 0x83251f);
        public static final DeferredHolder<Item, Item> FURY_SPAWN_EGG = registerSpawnEgg("fury_spawn_egg", EntityReg.FURY, 0xbd4444, 0x6c2426);
        public static final DeferredHolder<Item, Item> HARPY_SPAWN_EGG = registerSpawnEgg("harpy_spawn_egg", EntityReg.HARPY, 0x724e36, 0x332411);
        public static final DeferredHolder<Item, Item> MAD_COW_SPAWN_EGG = registerSpawnEgg("mad_cow_spawn_egg", EntityReg.MAD_COW, 0x443626, 0xcf9797);
        public static final DeferredHolder<Item, Item> SIREN_SPAWN_EGG = registerSpawnEgg("siren_spawn_egg", EntityReg.SIREN, 0x729f92, 0x398046);
        public static final DeferredHolder<Item, Item> STYMPHALIAN_SPAWN_EGG = registerSpawnEgg("stymphalian_spawn_egg", EntityReg.STYMPHALIAN, 0x684822, 0xc08845);
        public static final DeferredHolder<Item, Item> WHIRL_SPAWN_EGG = registerSpawnEgg("whirl_spawn_egg", EntityReg.WHIRL, 0x0055FF, 0xDDDDFF);
        public static final DeferredHolder<Item, Item> DRYAD_SPAWN_EGG = registerSpawnEgg("dryad_spawn_egg", EntityReg.DRYAD, 0x7a5230, 0x5d9c4a);
        public static final DeferredHolder<Item, Item> ELPIS_SPAWN_EGG = registerSpawnEgg("elpis_spawn_egg", EntityReg.ELPIS, 0xf6e6c4, 0xe6a9c5);
        public static final DeferredHolder<Item, Item> LAMPAD_SPAWN_EGG = registerSpawnEgg("lampad_spawn_egg", EntityReg.LAMPAD, 0x2e1e3a, 0xc7492e);
        public static final DeferredHolder<Item, Item> MAKHAI_SPAWN_EGG = registerSpawnEgg("makhai_spawn_egg", EntityReg.MAKHAI, 0x6b3d2e, 0xcaa76a);
        public static final DeferredHolder<Item, Item> NAIAD_SPAWN_EGG = registerSpawnEgg("naiad_spawn_egg", EntityReg.NAIAD, 0x4b8fbd, 0x7bc8e8);
        public static final DeferredHolder<Item, Item> SATYR_SPAWN_EGG = registerSpawnEgg("satyr_spawn_egg", EntityReg.SATYR, 0x8b5a2b, 0x5c3b1e);
        public static final DeferredHolder<Item, Item> SPARTI_SPAWN_EGG = registerSpawnEgg("sparti_spawn_egg", EntityReg.SPARTI, 0xa89c7c, 0x6a5b3c);
        public static final DeferredHolder<Item, Item> TRITON_SPAWN_EGG = registerSpawnEgg("triton_spawn_egg", EntityReg.TRITON, 0x2f7d6d, 0xc0d4b3);
        public static final DeferredHolder<Item, Item> GORGON_SPAWN_EGG = registerSpawnEgg("gorgon_spawn_egg", EntityReg.GORGON, 0x3d6b3f, 0xc7d8c0);
        public static final DeferredHolder<Item, Item> MINOTAUR_SPAWN_EGG = registerSpawnEgg("minotaur_spawn_egg", EntityReg.MINOTAUR, 0x6b4a2d, 0xd8c4a3);
        public static final DeferredHolder<Item, Item> SHADE_SPAWN_EGG = registerSpawnEgg("shade_spawn_egg", EntityReg.SHADE, 0x2a2a2a, 0x6a6a6a);
        public static final DeferredHolder<Item, Item> CERASTES_SPAWN_EGG = registerSpawnEgg("cerastes_spawn_egg", EntityReg.CERASTES, 0xbfa97a, 0x7a6a45);
        public static final DeferredHolder<Item, Item> AUTOMATON_SPAWN_EGG = registerSpawnEgg("automaton_spawn_egg", EntityReg.AUTOMATON, 0x8a6b3f, 0x2f2f2f);
        public static final DeferredHolder<Item, Item> ARION_SPAWN_EGG = registerSpawnEgg("arion_spawn_egg", EntityReg.ARION, 0x8c6239, 0xe8e2c8);
        public static final DeferredHolder<Item, Item> PEGASUS_SPAWN_EGG = registerSpawnEgg("pegasus_spawn_egg", EntityReg.PEGASUS, 0xe8e8e8, 0xb9d1e6);
        public static final DeferredHolder<Item, Item> UNICORN_SPAWN_EGG = registerSpawnEgg("unicorn_spawn_egg", EntityReg.UNICORN, 0xf7f2e6, 0xd9cfa6);
        public static final DeferredHolder<Item, Item> GOLDEN_RAM_SPAWN_EGG = registerSpawnEgg("golden_ram_spawn_egg", EntityReg.GOLDEN_RAM, 0xd4af37, 0xf3d46b);
        public static final DeferredHolder<Item, Item> ORTHUS_SPAWN_EGG = registerSpawnEgg("orthus_spawn_egg", EntityReg.ORTHUS, 0x4a3a24, 0x7a2e2e);
        public static final DeferredHolder<Item, Item> GIGANTE_SPAWN_EGG = registerSpawnEgg("gigante_spawn_egg", EntityReg.GIGANTE, 0x9c8c74, 0x4a3e2e);
        public static final DeferredHolder<Item, Item> CRETAN_MINOTAUR_SPAWN_EGG = registerSpawnEgg("cretan_minotaur_spawn_egg", EntityReg.CRETAN_MINOTAUR, 0x6b4a2d, 0xb38a4b);
        public static final DeferredHolder<Item, Item> ARACHNE_SPAWN_EGG = registerSpawnEgg("arachne_spawn_egg", EntityReg.ARACHNE, 0x1f1f1f, 0x6b1e1e);
        public static final DeferredHolder<Item, Item> TALOS_SPAWN_EGG = registerSpawnEgg("talos_spawn_egg", EntityReg.TALOS, 0x8b6b3e, 0x3f2f1f);
        public static final DeferredHolder<Item, Item> CERBERUS_SPAWN_EGG = registerSpawnEgg("cerberus_spawn_egg", EntityReg.CERBERUS, 0x3b2a1c, 0xa33a2b);
        public static final DeferredHolder<Item, Item> BRONZE_BULL_SPAWN_EGG = registerSpawnEgg("bronze_bull_spawn_egg", EntityReg.BRONZE_BULL, 0x8b5a2b, 0xc86b1d);
        public static final DeferredHolder<Item, Item> SCYLLA_SPAWN_EGG = registerSpawnEgg("scylla_spawn_egg", EntityReg.SCYLLA, 0x4a7a6b, 0x2f3a4f);
        public static final DeferredHolder<Item, Item> CHARYBDIS_SPAWN_EGG = registerSpawnEgg("charybdis_spawn_egg", EntityReg.CHARYBDIS, 0xb4936d, 0x35241b);
        public static final DeferredHolder<Item, Item> GIANT_BOAR_SPAWN_EGG = registerSpawnEgg("giant_boar_spawn_egg", EntityReg.GIANT_BOAR, 0x5b3a22, 0x2e1b10);
        public static final DeferredHolder<Item, Item> PYTHON_SPAWN_EGG = registerSpawnEgg("python_spawn_egg", EntityReg.PYTHON, 0x486b3e, 0xc7c25a);
        public static final DeferredHolder<Item, Item> NEMEAN_LION_SPAWN_EGG = registerSpawnEgg("nemean_lion_spawn_egg", EntityReg.NEMEAN_LION, 0xb8893a, 0x4f3215);
        public static final DeferredHolder<Item, Item> HYDRA_SPAWN_EGG = registerSpawnEgg("hydra_spawn_egg", EntityReg.HYDRA, 0x2f5a3a, 0x0e1d12);
        public static final DeferredHolder<Item, Item> GERYON_SPAWN_EGG = registerSpawnEgg("geryon_spawn_egg", EntityReg.GERYON, 0x8f5422, 0x491509);
        public static final DeferredHolder<Item, Item> NEMEAN_LION_HIDE = registerItem("nemean_lion_hide", () ->
                new NemeanLionHideItem(HBArmorMaterials.NEMEAN, ArmorItem.Type.HELMET,
                        new Item.Properties().rarity(Rarity.RARE).durability(ArmorItem.Type.HELMET.getDurability(37))));

        //// ITEM BLOCKS ////
        public static final DeferredHolder<Item, BlockItem> GIGANTE_HEAD = registerItemBlock("gigante_head", () ->
                new GiganteHeadItem(BlockReg.GIGANTE_HEAD.get(), new Item.Properties()));
        public static final DeferredHolder<Item, BlockItem> ORTHUS_HEAD = registerItemBlock("orthus_head", () ->
                new OrthusHeadItem(BlockReg.ORTHUS_HEAD.get(), new Item.Properties()));
        public static final DeferredHolder<Item, BlockItem> CERBERUS_HEAD = registerItemBlock("cerberus_head", () ->
                new CerberusHeadItem(BlockReg.CERBERUS_HEAD.get(), new Item.Properties()));

        private static DeferredHolder<Item, Item> registerItem(final String name, final Supplier<Item> supplier) {
            final DeferredHolder<Item, Item> item = ITEMS.register(name, supplier);
            ITEM_LIST.add(item);
            return item;
        }

        private static DeferredHolder<Item, Item> registerSpawnEgg(final String name, final Supplier<? extends EntityType<? extends Mob>> entityType,
                                                             final int primaryColor, final int secondaryColor) {
            final DeferredHolder<Item, Item> item = ITEMS.register(name, () ->
                    new DeferredSpawnEggItem(entityType, primaryColor, secondaryColor, new Item.Properties()));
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
            DeferredHolder<Item, BlockItem> item = ITEMS.register(blockSupplier.getId().getPath(), () -> {
                final Item.Properties props = new Item.Properties();
                consumer.accept(props);
                return new BlockItem(blockSupplier.get(), props);
            });
            BLOCK_ITEM_LIST.add(item);
            ITEM_LIST.add(item);
            return item;
        }

        private static DeferredHolder<Item, BlockItem> registerItemBlock(final String name, final Supplier<BlockItem> supplier) {
            DeferredHolder<Item, BlockItem> item = ITEMS.register(name, supplier);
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
                TagKey.create(Registries.BANNER_PATTERN, ResourceLocation.fromNamespaceAndPath(MODID, "pattern_item/spider"));
    }

    public static final class PotionReg {

        public static final DeferredHolder<Potion, Potion> MIRRORING = POTIONS.register("mirroring",
                () -> new Potion(new MobEffectInstance(MobEffectReg.MIRRORING, 3600)));
        public static final DeferredHolder<Potion, Potion> LONG_MIRRORING = POTIONS.register("long_mirroring",
                () -> new Potion(new MobEffectInstance(MobEffectReg.MIRRORING, 9600)));

        public static final DeferredHolder<Potion, Potion> CURSE_OF_CIRCE = POTIONS.register("curse_of_circe",
                () -> new Potion(new MobEffectInstance(MobEffectReg.CURSE_OF_CIRCE, 3600)));
        public static final DeferredHolder<Potion, Potion> LONG_CURSE_OF_CIRCE = POTIONS.register("long_curse_of_circe",
                () -> new Potion(new MobEffectInstance(MobEffectReg.CURSE_OF_CIRCE, 9600)));

        public static final DeferredHolder<Potion, Potion> SLOW_SWIM = POTIONS.register("slow_swim",
                () -> new Potion(new MobEffectInstance(MobEffectReg.SLOW_SWIM, 3600)));
        public static final DeferredHolder<Potion, Potion> LONG_SLOW_SWIM = POTIONS.register("long_slow_swim",
                () -> new Potion(new MobEffectInstance(MobEffectReg.SLOW_SWIM, 9600)));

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
            return ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(MODID, name));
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
        public static final DeferredHolder<EntityType<?>, EntityType<BronzeFeather>> BRONZE_FEATHER = register("bronze_feather", () ->
                EntityType.Builder.<BronzeFeather>of(BronzeFeather::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10)
                        .build("bronze_feather"));
        public static final DeferredHolder<EntityType<?>, EntityType<Curse>> CURSE = register("curse", () ->
                EntityType.Builder.<Curse>of(Curse::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10)
                        .build("curse"));
        public static final DeferredHolder<EntityType<?>, EntityType<CurseOfCirce>> CURSE_OF_CIRCE = register("curse_of_circe", () ->
                EntityType.Builder.<CurseOfCirce>of(CurseOfCirce::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10)
                        .build("curse_of_circe"));
        public static final DeferredHolder<EntityType<?>, EntityType<Discus>> DISCUS = register("discus", () ->
                EntityType.Builder.<Discus>of(Discus::new, MobCategory.MISC)
                        .sized(0.45F, 0.45F).noSummon().clientTrackingRange(4).updateInterval(10)
                        .build("discus"));
        public static final DeferredHolder<EntityType<?>, EntityType<DragonTooth>> DRAGON_TOOTH = register("dragon_tooth", () ->
                EntityType.Builder.<DragonTooth>of(DragonTooth::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10)
                        .build("dragon_tooth"));
        public static final DeferredHolder<EntityType<?>, EntityType<DragonToothHook>> DRAGON_TOOTH_HOOK = register("dragon_tooth_hook", () ->
                EntityType.Builder.<DragonToothHook>of(DragonToothHook::new, MobCategory.MISC)
                        .noSave().noSummon().sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(5)
                        .build("dragon_tooth_hook"));
        public static final DeferredHolder<EntityType<?>, EntityType<GreekFire>> GREEK_FIRE = register("greek_fire", () ->
                EntityType.Builder.<GreekFire>of(GreekFire::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10)
                        .build("greek_fire"));
        public static final DeferredHolder<EntityType<?>, EntityType<HealingSpell>> HEALING_SPELL = register("healing_spell", () ->
                EntityType.Builder.<HealingSpell>of(HealingSpell::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10)
                        .build("healing_spell"));
        public static final DeferredHolder<EntityType<?>, EntityType<OrthusHead>> ORTHUS_HEAD = register("orthus_head", () ->
                EntityType.Builder.<OrthusHead>of(OrthusHead::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
                        .build("orthus_head"));
        public static final DeferredHolder<EntityType<?>, EntityType<PoisonSpit>> POISON_SPIT = register("poison_spit", () ->
                EntityType.Builder.<PoisonSpit>of(PoisonSpit::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10)
                        .build("poison_spit"));
        public static final DeferredHolder<EntityType<?>, EntityType<Spear>> SPEAR = register("spear", () ->
                EntityType.Builder.<Spear>of(Spear::new, MobCategory.MISC)
                        .sized(0.5F, 0.5F).noSummon().clientTrackingRange(4).updateInterval(20)
                        .build("spear"));
        public static final DeferredHolder<EntityType<?>, EntityType<ThrowingAxe>> THROWING_AXE = register("throwing_axe", () ->
                EntityType.Builder.<ThrowingAxe>of(ThrowingAxe::new, MobCategory.MISC)
                        .sized(0.5F, 0.5F).noSummon().clientTrackingRange(4).updateInterval(20)
                        .build("throwing_axe"));
        public static final DeferredHolder<EntityType<?>, EntityType<WaterSpell>> WATER_SPELL = register("water_spell", () ->
                EntityType.Builder.<WaterSpell>of(WaterSpell::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10)
                        .build("water_spell"));
        public static final DeferredHolder<EntityType<?>, EntityType<WebBall>> WEB_BALL = register("web_ball", () ->
                EntityType.Builder.<WebBall>of(WebBall::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F).fireImmune().noSummon().clientTrackingRange(4).updateInterval(10)
                        .build("web_ball"));

        // Mobs registered in F5a
        public static final DeferredHolder<EntityType<?>, EntityType<Whirl>> WHIRL = register("whirl", () ->
                EntityType.Builder.of(Whirl::new, MobCategory.WATER_CREATURE)
                        .sized(2.9F, 5.0F)
                        .build("whirl"));
        public static final DeferredHolder<EntityType<?>, EntityType<Palladium>> PALLADIUM = register("palladium", () ->
                EntityType.Builder.of(Palladium::new, MobCategory.MISC)
                        .sized(0.98F, 2.24F).fireImmune()
                        .build("palladium"));

        // Mobs (F5b-1)
        public static final DeferredHolder<EntityType<?>, EntityType<Ara>> ARA = register("ara", () ->
                EntityType.Builder.of(Ara::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.8F)
                        .build("ara"));
        public static final DeferredHolder<EntityType<?>, EntityType<BabySpider>> BABY_SPIDER = register("baby_spider", () ->
                EntityType.Builder.of(BabySpider::new, MobCategory.MONSTER)
                        .sized(0.8F, 0.4F)
                        .build("baby_spider"));
        public static final DeferredHolder<EntityType<?>, EntityType<Circe>> CIRCE = register("circe", () ->
                EntityType.Builder.of(Circe::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.8F)
                        .build("circe"));
        public static final DeferredHolder<EntityType<?>, EntityType<Cyclops>> CYCLOPS = register("cyclops", () ->
                EntityType.Builder.of(Cyclops::new, MobCategory.MONSTER)
                        .sized(0.99F, 2.79F)
                        .build("cyclops"));
        public static final DeferredHolder<EntityType<?>, EntityType<Cyprian>> CYPRIAN = register("cyprian", () ->
                EntityType.Builder.of(Cyprian::new, MobCategory.MONSTER)
                        .sized(1.39F, 2.49F)
                        .build("cyprian"));
        public static final DeferredHolder<EntityType<?>, EntityType<Centaur>> CENTAUR = register("centaur", () ->
                EntityType.Builder.of(Centaur::new, MobCategory.MONSTER)
                        .sized(1.39F, 2.49F)
                        .build("centaur"));
        public static final DeferredHolder<EntityType<?>, EntityType<Drakaina>> DRAKAINA = register("drakaina", () ->
                EntityType.Builder.of(Drakaina::new, MobCategory.MONSTER)
                        .sized(0.96F, 1.68F)
                        .build("drakaina"));
        public static final DeferredHolder<EntityType<?>, EntityType<Empusa>> EMPUSA = register("empusa", () ->
                EntityType.Builder.of(Empusa::new, MobCategory.MONSTER)
                        .sized(0.67F, 1.98F)
                        .build("empusa"));
        public static final DeferredHolder<EntityType<?>, EntityType<Fury>> FURY = register("fury", () ->
                EntityType.Builder.of(Fury::new, MobCategory.MONSTER)
                        .sized(0.67F, 1.8F)
                        .build("fury"));
        public static final DeferredHolder<EntityType<?>, EntityType<Harpy>> HARPY = register("harpy", () ->
                EntityType.Builder.of(Harpy::new, MobCategory.MONSTER)
                        .sized(0.67F, 1.8F)
                        .build("harpy"));
        public static final DeferredHolder<EntityType<?>, EntityType<MadCow>> MAD_COW = register("mad_cow", () ->
                EntityType.Builder.of(MadCow::new, MobCategory.MONSTER)
                        .sized(0.9F, 1.4F)
                        .build("mad_cow"));
        public static final DeferredHolder<EntityType<?>, EntityType<Siren>> SIREN = register("siren", () ->
                EntityType.Builder.of(Siren::new, MobCategory.WATER_CREATURE)
                        .sized(0.67F, 1.8F)
                        .build("siren"));
        public static final DeferredHolder<EntityType<?>, EntityType<Stymphalian>> STYMPHALIAN = register("stymphalian", () ->
                EntityType.Builder.of(Stymphalian::new, MobCategory.MONSTER)
                        .sized(0.6F, 0.9F)
                        .build("stymphalian"));
        public static final DeferredHolder<EntityType<?>, EntityType<Dryad>> DRYAD = register("dryad", () ->
                EntityType.Builder.of(Dryad::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.8F)
                        .build("dryad"));
        public static final DeferredHolder<EntityType<?>, EntityType<Elpis>> ELPIS = register("elpis", () ->
                EntityType.Builder.of(Elpis::new, MobCategory.CREATURE)
                        .sized(0.45F, 1.24F)
                        .build("elpis"));
        public static final DeferredHolder<EntityType<?>, EntityType<Lampad>> LAMPAD = register("lampad", () ->
                EntityType.Builder.of(Lampad::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.8F)
                        .build("lampad"));
        public static final DeferredHolder<EntityType<?>, EntityType<Makhai>> MAKHAI = register("makhai", () ->
                EntityType.Builder.of(Makhai::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.9F)
                        .build("makhai"));
        public static final DeferredHolder<EntityType<?>, EntityType<Naiad>> NAIAD = register("naiad", () ->
                EntityType.Builder.of(Naiad::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.8F)
                        .build("naiad"));
        public static final DeferredHolder<EntityType<?>, EntityType<Satyr>> SATYR = register("satyr", () ->
                EntityType.Builder.of(Satyr::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.8F)
                        .build("satyr"));
        public static final DeferredHolder<EntityType<?>, EntityType<Sparti>> SPARTI = register("sparti", () ->
                EntityType.Builder.of(Sparti::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.98F)
                        .build("sparti"));
        public static final DeferredHolder<EntityType<?>, EntityType<Triton>> TRITON = register("triton", () ->
                EntityType.Builder.of(Triton::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.8F)
                        .build("triton"));
        public static final DeferredHolder<EntityType<?>, EntityType<Gorgon>> GORGON = register("gorgon", () ->
                EntityType.Builder.of(Gorgon::new, MobCategory.MONSTER)
                        .sized(0.8F, 1.9F)
                        .build("gorgon"));
        public static final DeferredHolder<EntityType<?>, EntityType<Minotaur>> MINOTAUR = register("minotaur", () ->
                EntityType.Builder.of(Minotaur::new, MobCategory.MONSTER)
                        .sized(0.9F, 2.6F)
                        .build("minotaur"));
        public static final DeferredHolder<EntityType<?>, EntityType<Shade>> SHADE = register("shade", () ->
                EntityType.Builder.of(Shade::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.95F)
                        .build("shade"));
        public static final DeferredHolder<EntityType<?>, EntityType<Cerastes>> CERASTES = register("cerastes", () ->
                EntityType.Builder.of(Cerastes::new, MobCategory.CREATURE)
                        .sized(0.8F, 0.4F)
                        .build("cerastes"));
        public static final DeferredHolder<EntityType<?>, EntityType<Automaton>> AUTOMATON = register("automaton", () ->
                EntityType.Builder.of(Automaton::new, MobCategory.MONSTER)
                        .sized(1.6F, 3.2F)
                        .build("automaton"));
        public static final DeferredHolder<EntityType<?>, EntityType<Arion>> ARION = register("arion", () ->
                EntityType.Builder.of(Arion::new, MobCategory.CREATURE)
                        .sized(1.3964844F, 1.6F)
                        .build("arion"));
        public static final DeferredHolder<EntityType<?>, EntityType<Pegasus>> PEGASUS = register("pegasus", () ->
                EntityType.Builder.of(Pegasus::new, MobCategory.CREATURE)
                        .sized(1.39F, 1.6F)
                        .build("pegasus"));
        public static final DeferredHolder<EntityType<?>, EntityType<Unicorn>> UNICORN = register("unicorn", () ->
                EntityType.Builder.of(Unicorn::new, MobCategory.CREATURE)
                        .sized(1.39F, 1.6F)
                        .build("unicorn"));
        public static final DeferredHolder<EntityType<?>, EntityType<GoldenRam>> GOLDEN_RAM = register("golden_ram", () ->
                EntityType.Builder.of(GoldenRam::new, MobCategory.CREATURE)
                        .sized(0.9F, 1.3F)
                        .build("golden_ram"));
        public static final DeferredHolder<EntityType<?>, EntityType<Orthus>> ORTHUS = register("orthus", () ->
                EntityType.Builder.of(Orthus::new, MobCategory.CREATURE)
                        .sized(0.9F, 1.15F)
                        .build("orthus"));

        public static final DeferredHolder<EntityType<?>, EntityType<Gigante>> GIGANTE = register("gigante", () ->
                EntityType.Builder.of(Gigante::new, MobCategory.MONSTER)
                        .sized(1.2F, 4.8F)
                        .build("gigante"));

        public static final DeferredHolder<EntityType<?>, EntityType<CretanMinotaur>> CRETAN_MINOTAUR = register("cretan_minotaur", () ->
                EntityType.Builder.of(CretanMinotaur::new, MobCategory.MONSTER)
                        .sized(1.575F, 4.44F)
                        .build("cretan_minotaur"));
        public static final DeferredHolder<EntityType<?>, EntityType<Arachne>> ARACHNE = register("arachne", () ->
                EntityType.Builder.of(Arachne::new, MobCategory.MONSTER)
                        .sized(1.6F, 1.4F)
                        .build("arachne"));
        public static final DeferredHolder<EntityType<?>, EntityType<Talos>> TALOS = register("talos", () ->
                EntityType.Builder.of(Talos::new, MobCategory.MONSTER)
                        .sized(3.2F, 6.4F)
                        .build("talos"));
        public static final DeferredHolder<EntityType<?>, EntityType<Cerberus>> CERBERUS = register("cerberus", () ->
                EntityType.Builder.of(Cerberus::new, MobCategory.MONSTER)
                        .sized(1.38F, 1.8F)
                        .fireImmune()
                        .build("cerberus"));
        public static final DeferredHolder<EntityType<?>, EntityType<BronzeBull>> BRONZE_BULL = register("bronze_bull", () ->
                EntityType.Builder.of(BronzeBull::new, MobCategory.MONSTER)
                        .sized(1.68F, 1.6F)
                        .fireImmune()
                        .build("bronze_bull"));
        public static final DeferredHolder<EntityType<?>, EntityType<Scylla>> SCYLLA = register("scylla", () ->
                EntityType.Builder.of(Scylla::new, MobCategory.MONSTER)
                        .sized(1.8F, 2.8F)
                        .build("scylla"));
        public static final DeferredHolder<EntityType<?>, EntityType<GiantBoar>> GIANT_BOAR = register("giant_boar", () ->
                EntityType.Builder.of(GiantBoar::new, MobCategory.MONSTER)
                        .sized(2.646F, 2.66F)
                        .build("giant_boar"));
        public static final DeferredHolder<EntityType<?>, EntityType<Python>> PYTHON = register("python", () ->
                EntityType.Builder.of(Python::new, MobCategory.MONSTER)
                        .sized(1.39F, 0.98F)
                        .clientTrackingRange(10)
                        .build("python"));
        public static final DeferredHolder<EntityType<?>, EntityType<NemeanLion>> NEMEAN_LION = register("nemean_lion", () ->
                EntityType.Builder.of(NemeanLion::new, MobCategory.MONSTER)
                        .sized(1.79F, 1.8F)
                        .clientTrackingRange(10)
                        .build("nemean_lion"));
        public static final DeferredHolder<EntityType<?>, EntityType<Hydra>> HYDRA = register("hydra", () ->
                EntityType.Builder.of(Hydra::new, MobCategory.MONSTER)
                        .sized(3.8F, 3.2F)
                        .clientTrackingRange(10)
                        .fireImmune()
                        .build("hydra"));
        public static final DeferredHolder<EntityType<?>, EntityType<HydraHead>> HYDRA_HEAD = register("hydra_head", () ->
                EntityType.Builder.of(HydraHead::new, MobCategory.MONSTER)
                        .sized(0.96F, 1.48F)
                        .fireImmune()
                        .clientTrackingRange(10)
                        .build("hydra_head"));
        public static final DeferredHolder<EntityType<?>, EntityType<Charybdis>> CHARYBDIS = register("charybdis", () ->
                EntityType.Builder.of(Charybdis::new, MobCategory.MONSTER)
                        .sized(3.0F, 3.0F)
                        .fireImmune()
                        .clientTrackingRange(10)
                        .build("charybdis"));
        public static final DeferredHolder<EntityType<?>, EntityType<Geryon>> GERYON = register("geryon", () ->
                EntityType.Builder.of(Geryon::new, MobCategory.MONSTER)
                        .sized(1.98F, 4.96F)
                        .fireImmune()
                        .clientTrackingRange(10)
                        .build("geryon"));

        private static <T extends net.minecraft.world.entity.Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(final String name, final Supplier<EntityType<T>> supplier) {
            return ENTITY_TYPES.register(name, supplier);
        }
    }

    public static final class BlockEntityReg {

        public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MobHeadBlockEntity>> CERBERUS_HEAD = BLOCK_ENTITY_TYPES.register("cerberus_head", () ->
                BlockEntityType.Builder.of((pos, state) ->
                                new MobHeadBlockEntity(BlockEntityReg.CERBERUS_HEAD.get(), pos, state),
                        BlockReg.CERBERUS_HEAD.get())
                .build(null)
        );

        public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MobHeadBlockEntity>> GIGANTE_HEAD = BLOCK_ENTITY_TYPES.register("gigante_head", () ->
                BlockEntityType.Builder.of((pos, state) ->
                                new MobHeadBlockEntity(BlockEntityReg.GIGANTE_HEAD.get(), pos, state),
                        BlockReg.GIGANTE_HEAD.get())
                .build(null)
        );

        public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MobHeadBlockEntity>> ORTHUS_HEAD = BLOCK_ENTITY_TYPES.register("orthus_head", () ->
                BlockEntityType.Builder.of((pos, state) ->
                                new MobHeadBlockEntity(BlockEntityReg.ORTHUS_HEAD.get(), pos, state),
                        BlockReg.ORTHUS_HEAD.get())
                .build(null)
        );

        public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VaseBlockEntity>> VASE = BLOCK_ENTITY_TYPES.register("vase", () -> {
            // create set of vase blocks using registry objects
            final Set<Block> vaseBlocks = new HashSet<>();
            for (final DeferredHolder<Block, Block> vase : BlockReg.TERRACOTTA_VASES) {
                vaseBlocks.add(vase.get());
            }
            // create block entity type
            return BlockEntityType.Builder.of(VaseBlockEntity::new, vaseBlocks.toArray(new Block[0]))
                    .build(null);
        });

        public static void register() {
            // Force class initialization so all block entity types above are created.
        }
    }

    public static final class RecipeReg {

        public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SalveRecipe>> OLIVE_SALVE = RECIPE_SERIALIZERS.register("olive_salve",
                () -> new SalveRecipe.Serializer());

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
        public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<CentaurStructureProcessor>> CENTAUR = STRUCTURE_PROCESSOR_TYPES.register(
                "centaur", () -> () -> CentaurStructureProcessor.CODEC);
        public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<SatyrStructureProcessor>> SATYR = STRUCTURE_PROCESSOR_TYPES.register(
                "satyr", () -> () -> SatyrStructureProcessor.CODEC);
        public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<LocStructureProcessor>> LOC = STRUCTURE_PROCESSOR_TYPES.register(
                "loc", () -> () -> LocStructureProcessor.CODEC);
        public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<OceanVillageStructureProcessor>> OCEAN_VILLAGE = STRUCTURE_PROCESSOR_TYPES.register(
                "ocean_village", () -> () -> OceanVillageStructureProcessor.CODEC);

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

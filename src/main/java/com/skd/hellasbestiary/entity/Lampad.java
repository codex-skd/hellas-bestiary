package com.skd.hellasbestiary.entity;

import com.google.common.collect.ImmutableMap;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.util.NymphVariant;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.function.Supplier;

public class Lampad extends Dryad {

    protected static final TagKey<Item> LAMPAD_TRADE = ItemTags.create(ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "lampad_trade"));

    public Lampad(final EntityType<? extends Lampad> type, final Level level) {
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
    public NymphVariant getVariantByName(final String name) {
        return Variant.getByName(name);
    }

    @Override
    public NymphVariant getRandomVariant(final RandomSource rand) {
        return Variant.getRandom(rand);
    }

    @Override
    public NymphVariant getVariantForBiome(final Holder<Biome> biome) {
        return Variant.getForBiome(biome);
    }

    @Override
    public TagKey<Item> getTradeTag() {
        return LAMPAD_TRADE;
    }

    public static class Variant extends Dryad.Variant {
        public static final Variant CRIMSON = new Variant("crimson", "minecraft:is_crimson_forest", () -> Blocks.CRIMSON_FUNGUS);
        public static final Variant WARPED = new Variant("warped", "minecraft:is_warped_forest", () -> Blocks.WARPED_FUNGUS);
        public static final Variant POMEGRANATE = new Variant(HellasBestiary.MOD_ID, "pomegranate", "minecraft:is_nether", "lampad", "logs", () -> Blocks.OAK_SAPLING);

        public static final ImmutableMap<String, Variant> NETHER = ImmutableMap.<String, Variant>builder()
                .put(CRIMSON.getSerializedName(), CRIMSON)
                .put(POMEGRANATE.getSerializedName(), POMEGRANATE)
                .put(WARPED.getSerializedName(), WARPED)
                .build();

        protected Variant(final String nameIn, final String biomeTag, final Supplier<Block> saplingIn) {
            this("minecraft", nameIn, biomeTag, "lampad", "stems", saplingIn);
        }

        protected Variant(final String modid, final String nameIn, final String biomeTag, final Supplier<Block> saplingIn) {
            this(modid, nameIn, biomeTag, "lampad", "stems", saplingIn);
        }

        protected Variant(final String modid, final String nameIn, final String biomeTagPath,
                          final String entityIn, final String tagSuffixIn,
                          final Supplier<Block> saplingIn) {
            super(modid, nameIn, biomeTagPath, entityIn, tagSuffixIn, saplingIn);
        }

        public static Variant getForBiome(final Holder<Biome> biome) {
            for (Variant variant : NETHER.values()) {
                if (biome.is(variant.biomeTag)) {
                    return variant;
                }
            }
            return Variant.CRIMSON;
        }

        public static Variant getRandom(final RandomSource rand) {
            int len = NETHER.size();
            return len > 0 ? NETHER.entrySet().asList().get(rand.nextInt(len)).getValue() : CRIMSON;
        }

        public static Variant getByName(final String n) {
            return NETHER.getOrDefault(n, CRIMSON);
        }
    }
}

package com.skd.hellasbestiary.entity.util;

import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;

public interface NymphVariant extends StringRepresentable {

    TagKey<Block> getLogs();

    TagKey<Biome> getBiome();

    BlockState getSapling();

    ResourceKey<LootTable> getDeathLootTable();

    ResourceKey<LootTable> getTradeLootTable();
}

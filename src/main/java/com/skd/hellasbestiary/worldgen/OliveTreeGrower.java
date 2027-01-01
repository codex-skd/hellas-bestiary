package com.skd.hellasbestiary.worldgen;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;

public final class OliveTreeGrower {
    public static final ResourceKey<Feature> OLIVE_TREE = ResourceKey.create(
            Registries.FEATURE, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "olive_tree"));
    public static final TreeGrower GROWER = new TreeGrower(
            "olive",
            WeightedList.of(OLIVE_TREE),
            WeightedList.of(),
            WeightedList.of(),
            OLIVE_TREE
    );

    private OliveTreeGrower() {
    }
}

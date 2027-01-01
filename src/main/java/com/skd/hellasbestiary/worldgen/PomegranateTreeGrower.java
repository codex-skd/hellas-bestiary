package com.skd.hellasbestiary.worldgen;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;

public final class PomegranateTreeGrower {
    public static final ResourceKey<Feature> POMEGRANATE_TREE = ResourceKey.create(
            Registries.FEATURE, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "pomegranate_tree"));
    public static final TreeGrower GROWER = new TreeGrower(
            "pomegranate",
            WeightedList.of(POMEGRANATE_TREE),
            WeightedList.of(),
            WeightedList.of(),
            POMEGRANATE_TREE
    );

    private PomegranateTreeGrower() {
    }
}

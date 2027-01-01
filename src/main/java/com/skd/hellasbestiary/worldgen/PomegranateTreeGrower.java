package com.skd.hellasbestiary.worldgen;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.Optional;

public final class PomegranateTreeGrower {
    public static final ResourceKey<ConfiguredFeature<?, ?>> POMEGRANATE_TREE = ResourceKey.create(
            Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "pomegranate_tree"));
    public static final TreeGrower GROWER = new TreeGrower(
            "pomegranate",
            Optional.empty(),
            Optional.of(POMEGRANATE_TREE),
            Optional.empty()
    );

    private PomegranateTreeGrower() {
    }
}

package com.skd.hellasbestiary.worldgen;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.Optional;

public final class GoldenTreeGrower {
    public static final ResourceKey<ConfiguredFeature<?, ?>> GOLDEN_TREE = ResourceKey.create(
            Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "golden_tree"));
    public static final TreeGrower GROWER = new TreeGrower(
            "golden",
            Optional.empty(),
            Optional.of(GOLDEN_TREE),
            Optional.empty()
    );

    private GoldenTreeGrower() {
    }
}

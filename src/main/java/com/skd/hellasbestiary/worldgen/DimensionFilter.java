package com.skd.hellasbestiary.worldgen;

import com.mojang.serialization.MapCodec;
import com.skd.hellasbestiary.HBConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;

public class DimensionFilter implements PlacementFilter {
    private static final DimensionFilter INSTANCE = new DimensionFilter();
    public static final MapCodec<DimensionFilter> CODEC = MapCodec.unit(() -> INSTANCE);

    private DimensionFilter() {
    }

    public static DimensionFilter dimension() {
        return INSTANCE;
    }

    @Override
    public boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        return HBConfig.CONFIG.featureMatchesDimension(context.getLevel().getLevel());
    }

    @Override
    public MapCodec<DimensionFilter> codec() {
        return CODEC;
    }
}

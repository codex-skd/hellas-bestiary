package com.skd.hellasbestiary.worldgen;

import com.mojang.serialization.MapCodec;
import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

public class DimensionFilter extends PlacementFilter {
    private static final DimensionFilter INSTANCE = new DimensionFilter();
    public static final MapCodec<DimensionFilter> CODEC = MapCodec.unit(INSTANCE);

    private DimensionFilter() {
    }

    public static DimensionFilter dimension() {
        return INSTANCE;
    }

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        return HBConfig.CONFIG.featureMatchesDimension(context.getLevel().getLevel());
    }

    @Override
    public PlacementModifierType<?> type() {
        return HBRegistry.PlacementTypeReg.DIMENSION_FILTER.get();
    }
}

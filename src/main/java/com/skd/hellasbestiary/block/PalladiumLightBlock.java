package com.skd.hellasbestiary.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;

public class PalladiumLightBlock extends LightBlock {

    public PalladiumLightBlock(final Properties properties) {
        super(properties);
    }

    @Override
    protected void onPlace(final BlockState state, final Level worldIn, final BlockPos pos, final BlockState oldState, final boolean isMoving) {
        worldIn.scheduleTick(pos, this, 9);
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            worldIn.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(worldIn));
        }
    }

    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource rand) {
        super.tick(state, level, pos, rand);
        level.scheduleTick(pos, this, 9);
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        final boolean hasPalladium = !level.getEntitiesOfClass(com.skd.hellasbestiary.entity.Palladium.class,
                new net.minecraft.world.phys.AABB(pos).inflate(2.0D), Entity::isAlive).isEmpty();
        if (!hasPalladium) {
            level.removeBlock(pos, false);
        }
    }
}

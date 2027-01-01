package com.skd.hellasbestiary.util;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;

public final class SpawnRulesUtil {

    public static boolean checkMonsterSpawnRules(final EntityType<? extends PathfinderMob> entityType, final ServerLevelAccessor level,
                                                  final EntitySpawnReason mobSpawnType, final BlockPos pos, final RandomSource rand) {
        return level.getDifficulty() != Difficulty.PEACEFUL
                && Monster.isDarkEnoughToSpawn(level, pos, rand)
                && Mob.checkMobSpawnRules(entityType, level, mobSpawnType, pos, rand);
    }

    public static boolean checkAnyLightMonsterSpawnRules(final EntityType<? extends PathfinderMob> entityType, final LevelAccessor level,
                                                          final EntitySpawnReason mobSpawnType, final BlockPos pos, final RandomSource rand) {
        return level.getDifficulty() != Difficulty.PEACEFUL
                && Mob.checkMobSpawnRules(entityType, level, mobSpawnType, pos, rand);
    }

    public static boolean checkWaterMobSpawnRules(final EntityType<? extends PathfinderMob> entityType, final ServerLevelAccessor level,
                                                   final EntitySpawnReason mobSpawnType, final BlockPos pos, final RandomSource rand) {
        if (!level.getFluidState(pos.below()).is(FluidTags.WATER)) {
            return false;
        }
        final boolean flag = mobSpawnType == EntitySpawnReason.SPAWNER || level.getFluidState(pos).is(FluidTags.WATER);
        return rand.nextInt(30) == 0 && isDeepEnoughToSpawn(level, pos) && flag;
    }

    public static boolean checkSurfaceWaterMobSpawnRules(final EntityType<? extends PathfinderMob> entityType, final LevelAccessor level,
                                                          final EntitySpawnReason mobSpawnType, final BlockPos pos, final RandomSource rand) {
        final int seaLevel = level.getSeaLevel();
        final int belowSeaLevel = seaLevel - 13;
        return pos.getY() >= belowSeaLevel && pos.getY() <= seaLevel
                && level.getFluidState(pos.below()).is(FluidTags.WATER)
                && level.getBlockState(pos.above()).is(Blocks.WATER);
    }

    public static boolean checkWaterMonsterSpawnRules(final EntityType<? extends PathfinderMob> entityType, final ServerLevelAccessor level,
                                                       final EntitySpawnReason mobSpawnType, final BlockPos pos, final RandomSource rand) {
        return level.getDifficulty() != Difficulty.PEACEFUL && checkWaterMobSpawnRules(entityType, level, mobSpawnType, pos, rand);
    }

    private static boolean isDeepEnoughToSpawn(final LevelAccessor level, final BlockPos pos) {
        return pos.getY() < level.getSeaLevel() - 5;
    }
}

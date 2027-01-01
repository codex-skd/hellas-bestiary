package com.skd.hellasbestiary.worldgen;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.monster.Harpy;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record HarpyNestFeature(Holder<BlockStateProvider> trunkProvider, Holder<BlockStateProvider> foliageProvider) implements Feature {

    public static final MapCodec<HarpyNestFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockStateProvider.CODEC.fieldOf("trunk_provider").forGetter(HarpyNestFeature::trunkProvider),
            BlockStateProvider.CODEC.fieldOf("foliage_provider").forGetter(HarpyNestFeature::foliageProvider)
    ).apply(instance, HarpyNestFeature::new));

    @Override
    public MapCodec<HarpyNestFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
        final Rotation rotation = Rotation.getRandom(random);
        return switch (random.nextInt(2)) {
            case 0 -> buildTallVariant(level, random, origin, rotation);
            default -> buildShortVariant(level, random, origin, rotation);
        };
    }

    public boolean buildTallVariant(final WorldGenLevel level, final RandomSource rand, final BlockPos origin, final Rotation rotation) {
        BlockPos.MutableBlockPos pos = origin.mutable();
        int dHeight = rand.nextInt(3) - 1;
        for (int i = 0, n = 14 + dHeight; i < n; i++) {
            level.setBlock(pos, trunkProvider.value().getState(level, rand, pos), Block.UPDATE_CLIENTS);
            pos.move(Direction.UP, 1);
        }
        pos.setWithOffset(origin, 0, dHeight, 0);
        level.setBlock(rot(pos.move(Direction.UP, 4), 0, 1, rotation), trunkProvider.value().getState(level, rand, pos), Block.UPDATE_CLIENTS);
        level.setBlock(rot(pos.move(Direction.UP, 1), 0, 1, rotation), trunkProvider.value().getState(level, rand, pos), Block.UPDATE_CLIENTS);
        level.setBlock(rot(pos, 0, 1, rotation), trunkProvider.value().getState(level, rand, pos), Block.UPDATE_CLIENTS);
        pos.setWithOffset(origin, 0, 3 + dHeight, 0);
        generateLeavesAround(level, rand, pos.move(Direction.UP), foliageProvider.value(), 2);
        generateLeavesAround(level, rand, pos.move(Direction.UP), foliageProvider.value(), 2);
        generateLeavesAround(level, rand, pos.move(Direction.UP), foliageProvider.value(), 1);
        generateLeavesAround(level, rand, rot(pos.move(Direction.DOWN), 0, 2, rotation), foliageProvider.value(), 1);
        generateLeavesAround(level, rand, rot(pos, 0, 1, rotation), foliageProvider.value(), 1);
        pos.setWithOffset(origin, 0, 8 + dHeight, 0);
        generateLeavesAround(level, rand, pos.move(Direction.UP, 2), foliageProvider.value(), 1);
        generateLeavesAround(level, rand, pos.move(Direction.UP), foliageProvider.value(), 2);
        generateLeavesAround(level, rand, pos.move(Direction.UP), foliageProvider.value(), 2);
        generateLeavesAround(level, rand, pos.move(Direction.UP), foliageProvider.value(), 2);
        generateLeavesAround(level, rand, pos.move(Direction.UP), foliageProvider.value(), 1);
        if (rand.nextBoolean()) {
            level.setBlock(pos.move(Direction.UP), foliageProvider.value().getState(level, rand, pos), Block.UPDATE_CLIENTS);
        }
        rot(pos.setWithOffset(origin, 0, 6 + dHeight, 0), 0, 2, rotation);
        generateNestAround(level, pos);
        addHarpy(level, rand, pos.move(Direction.UP));
        if (rand.nextBoolean()) {
            addHarpy(level, rand, pos);
        }
        return true;
    }

    public boolean buildShortVariant(final WorldGenLevel level, final RandomSource rand, final BlockPos origin, final Rotation rotation) {
        BlockPos.MutableBlockPos pos = origin.mutable();
        int dHeight = rand.nextInt(3) - 1;
        for (int i = 0, n = 6 + dHeight; i < n; i++) {
            level.setBlock(pos, trunkProvider.value().getState(level, rand, pos), Block.UPDATE_CLIENTS);
            pos.move(Direction.UP, 1);
        }
        pos.setWithOffset(origin, 0, 4 + dHeight, 0);
        level.setBlock(rot(pos, 0, -1, rotation), trunkProvider.value().getState(level, rand, pos), Block.UPDATE_CLIENTS);
        level.setBlock(rot(pos.move(Direction.UP), 0, -1, rotation), trunkProvider.value().getState(level, rand, pos), Block.UPDATE_CLIENTS);
        pos.setWithOffset(origin, 0, 4 + dHeight, 0);
        level.setBlock(rot(pos, 0, 1, rotation), trunkProvider.value().getState(level, rand, pos), Block.UPDATE_CLIENTS);
        level.setBlock(rot(pos.move(Direction.UP), 0, 1, rotation), trunkProvider.value().getState(level, rand, pos), Block.UPDATE_CLIENTS);
        pos.setWithOffset(origin, 0, 4 + dHeight, 0);
        level.setBlock(rot(pos, -1, 0, rotation), trunkProvider.value().getState(level, rand, pos), Block.UPDATE_CLIENTS);
        level.setBlock(rot(pos.move(Direction.UP), -1, 0, rotation), trunkProvider.value().getState(level, rand, pos), Block.UPDATE_CLIENTS);
        level.setBlock(rot(pos, 0, -1, rotation), trunkProvider.value().getState(level, rand, pos), Block.UPDATE_CLIENTS);
        level.setBlock(rot(pos.move(Direction.UP), -1, 1, rotation), trunkProvider.value().getState(level, rand, pos), Block.UPDATE_CLIENTS);
        pos.setWithOffset(origin, 0, 5 + dHeight, 0);
        level.setBlock(rot(pos, 1, 0, rotation), trunkProvider.value().getState(level, rand, pos), Block.UPDATE_CLIENTS);
        level.setBlock(rot(pos, 1, 0, rotation), trunkProvider.value().getState(level, rand, pos), Block.UPDATE_CLIENTS);
        pos.setWithOffset(origin, 0, 3 + dHeight, 0);
        generateLeavesAround(level, rand, pos.move(Direction.UP), foliageProvider.value(), 2);
        generateLeavesAround(level, rand, pos.move(Direction.UP), foliageProvider.value(), 3);
        pos.setWithOffset(origin, 0, 5 + dHeight, 0);
        generateLeavesAround(level, rand, rot(pos, -2, 0, rotation), foliageProvider.value(), 1);
        generateLeavesAround(level, rand, rot(pos.move(Direction.UP), -1, 0, rotation), foliageProvider.value(), 1);
        generateLeavesAround(level, rand, rot(pos, 1, 1, rotation), foliageProvider.value(), 1);
        generateLeavesAround(level, rand, pos.move(Direction.UP), foliageProvider.value(), 1);
        generateLeavesAround(level, rand, rot(pos, 0, -1, rotation), foliageProvider.value(), 1);
        generateLeavesAround(level, rand, rot(pos.move(Direction.DOWN), 0, -1, rotation), foliageProvider.value(), 1);
        rot(pos.setWithOffset(origin, 0, 5 + dHeight, 0), 2, 0, rotation);
        generateLeavesAround(level, rand, pos, foliageProvider.value(), 1);
        generateLeavesAround(level, rand, pos.move(Direction.UP), foliageProvider.value(), 1);
        rot(pos.setWithOffset(origin, 0, 6 + dHeight, 0), 0, -2, rotation);
        generateLeavesAround(level, rand, pos, foliageProvider.value(), 1);
        generateLeavesAround(level, rand, pos.move(Direction.UP), foliageProvider.value(), 1);
        rot(pos.setWithOffset(origin, 0, 6 + dHeight, 0), 0, 2, rotation);
        generateLeavesAround(level, rand, pos, foliageProvider.value(), 1);
        generateLeavesAround(level, rand, pos.move(Direction.UP), foliageProvider.value(), 1);
        pos.setWithOffset(origin, 0, 6 + dHeight, 0);
        generateNestAround(level, pos);
        pos.move(Direction.UP);
        addHarpy(level, rand, pos);
        if (rand.nextBoolean()) {
            addHarpy(level, rand, pos);
        }
        rot(pos.move(Direction.DOWN, 2), -1, 1, rotation);
        for (int i = 0; i < 3; i++) {
            level.setBlock(pos.move(Direction.UP), foliageProvider.value().getState(level, rand, pos), Block.UPDATE_ALL);
        }
        return true;
    }

    protected static BlockPos rot(final BlockPos.MutableBlockPos origin, final int x, final int z, final Rotation rot) {
        return origin.move(new BlockPos(x, 0, z).rotate(rot));
    }

    protected static boolean isReplaceableAt(LevelAccessor level, BlockPos pos) {
        return level.isStateAtPosition(pos, state -> state.isAir() || state.canBeReplaced() || state.is(BlockTags.LEAVES));
    }

    protected static void generateLeavesAround(WorldGenLevel level, RandomSource rand, BlockPos pos, BlockStateProvider leaf, int radius) {
        BlockPos.MutableBlockPos p = pos.mutable();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                p.setWithOffset(pos, x, 0, z);
                if (shouldGenerateLeaf(x, z, radius, rand) && isReplaceableAt(level, p)) {
                    level.setBlock(p, leaf.getState(level, rand, p), Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    protected static void generateNestAround(LevelAccessor level, BlockPos pos) {
        BlockPos.MutableBlockPos p = pos.mutable();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                p.setWithOffset(pos, x, 0, z);
                level.setBlock(p, HBRegistry.BlockReg.NEST.get().defaultBlockState(), Block.UPDATE_ALL);
                level.setBlock(p.move(Direction.UP), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                level.setBlock(p.move(Direction.UP), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    protected static void addHarpy(final ServerLevelAccessor level, final RandomSource rand, final BlockPos pos) {
        final Harpy entity = HBRegistry.EntityReg.HARPY.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (entity == null) {
            return;
        }
        entity.snapTo(pos.getX() + rand.nextDouble(), pos.getY() + 0.5D, pos.getZ() + rand.nextDouble(), 0.0F, 0.0F);
        entity.setPersistenceRequired();
        level.addFreshEntity(entity);
    }

    protected static boolean shouldGenerateLeaf(final int x, final int z, final int radius, final RandomSource rand) {
        return !(Math.abs(x) == radius && Math.abs(z) == radius && rand.nextInt(2) == 0);
    }
}

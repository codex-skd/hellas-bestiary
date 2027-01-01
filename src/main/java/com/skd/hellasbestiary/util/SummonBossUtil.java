package com.skd.hellasbestiary.util;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.entity.Automaton;
import com.skd.hellasbestiary.entity.boss.BronzeBull;
import com.skd.hellasbestiary.entity.boss.Cerberus;
import com.skd.hellasbestiary.entity.boss.Talos;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.UUID;

public final class SummonBossUtil {

    public static final TagKey<Block> BRONZE_BLOCK = TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/bronze"));
    public static final TagKey<Block> COPPER_BLOCK = TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/copper"));
    public static final TagKey<Block> CERBERUS_FRAME = TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "cerberus_frame"));

    private static final BlockPattern TALOS_PATTERN = BlockPatternBuilder.start()
            .aisle("~^~", "###", "###")
            .where('^', BlockInWorld.hasState(state -> state.is(BRONZE_BLOCK)))
            .where('#', BlockInWorld.hasState(state -> state.is(COPPER_BLOCK)))
            .where('~', BlockInWorld.hasState(state -> state.isAir()))
            .build();

    private static final BlockPattern BRONZE_BULL_PATTERN = BlockPatternBuilder.start()
            .aisle("^##^", "~##~")
            .aisle("~##~", "~##~")
            .where('^', BlockInWorld.hasState(state -> state.is(BRONZE_BLOCK)))
            .where('#', BlockInWorld.hasState(state -> state.is(COPPER_BLOCK)))
            .where('~', BlockInWorld.hasState(state -> state.isAir()))
            .build();

    private static final BlockPattern CERBERUS_PATTERN = BlockPatternBuilder.start()
            .aisle("~##~", "~~~~", "~~~~")
            .aisle("#^^#", "~OO~", "~OO~")
            .aisle("#^^#", "~OO~", "~OO~")
            .aisle("~##~", "~~~~", "~~~~")
            .where('#', BlockInWorld.hasState(state -> state.is(CERBERUS_FRAME)))
            .where('^', BlockInWorld.hasState(state -> state.is(Blocks.LAVA)))
            .where('O', BlockInWorld.hasState(state -> state.isAir()))
            .where('~', BlockInWorld.hasState(state -> true))
            .build();

    private static final BlockPattern AUTOMATON_PATTERN = BlockPatternBuilder.start()
            .aisle("^", "#")
            .where('^', BlockInWorld.hasState(state -> state.is(BRONZE_BLOCK)))
            .where('#', BlockInWorld.hasState(state -> state.is(HBRegistry.BlockReg.ICHOR_INFUSED_GEARBOX.get())))
            .build();

    private SummonBossUtil() {
    }

    public static boolean onPlaceBronzeBlock(final Level level, final BlockPos pos, final BlockState state, @Nullable final Entity placer) {
        if (!state.is(BRONZE_BLOCK)) {
            return false;
        }

        BlockPattern.BlockPatternMatch helper = AUTOMATON_PATTERN.find(level, pos);
        if (helper != null) {
            clearPattern(level, AUTOMATON_PATTERN, helper);
            Automaton.spawnAutomaton(level, helper.getBlock(0, 1, 0).getPos(), 0);
            return true;
        }

        helper = TALOS_PATTERN.find(level, pos);
        if (helper != null) {
            clearPattern(level, TALOS_PATTERN, helper);
            Talos.spawnTalos(level, helper.getBlock(1, 2, 0).getPos(), 0);
            return true;
        }

        helper = BRONZE_BULL_PATTERN.find(level, pos);
        if (helper != null) {
            clearPattern(level, BRONZE_BULL_PATTERN, helper);
            BronzeBull.spawnBronzeBull(level, helper.getBlock(1, 1, 0).getPos(), 0);
            return true;
        }

        return false;
    }

    public static boolean onOrthusHeadBurned(final Level level, final BlockPos pos, @Nullable final UUID thrower) {
        BlockPattern.BlockPatternMatch helper = CERBERUS_PATTERN.find(level, pos);
        if (helper == null) {
            return false;
        }
        for (int i = 1; i < CERBERUS_PATTERN.getWidth() - 1; ++i) {
            for (int k = 1; k < CERBERUS_PATTERN.getDepth() - 1; ++k) {
                BlockInWorld cached = helper.getBlock(i, 0, k);
                level.setBlock(cached.getPos(), Blocks.MAGMA_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        Cerberus.spawnCerberus(level, Vec3.atBottomCenterOf(pos.above()));
        return true;
    }

    private static void clearPattern(final Level level, final BlockPattern pattern, final BlockPattern.BlockPatternMatch helper) {
        for (int i = 0; i < pattern.getWidth(); ++i) {
            for (int j = 0; j < pattern.getHeight(); ++j) {
                for (int k = 0; k < pattern.getDepth(); ++k) {
                    BlockInWorld cached = helper.getBlock(i, j, k);
                    level.destroyBlock(cached.getPos(), false);
                }
            }
        }
    }
}

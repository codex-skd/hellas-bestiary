package com.skd.hellasbestiary.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import javax.annotation.Nullable;

public class LocStructureProcessor extends StructureProcessor {

    public static final MapCodec<LocStructureProcessor> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            RuleTest.CODEC.fieldOf("loc_predicate").forGetter(LocStructureProcessor::getLocPredicate)
    ).apply(instance, LocStructureProcessor::new));

    public static final LocStructureProcessor REQUIRE_AIR = new LocStructureProcessor(new BlockMatchTest(Blocks.AIR));

    private final RuleTest locPredicate;

    public LocStructureProcessor(RuleTest locPredicate) {
        this.locPredicate = locPredicate;
    }

    public RuleTest getLocPredicate() {
        return locPredicate;
    }

    @Nullable
    @Override
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader level, BlockPos rawPos, BlockPos pos,
                                                             StructureTemplate.StructureBlockInfo rawBlockInfo,
                                                             StructureTemplate.StructureBlockInfo blockInfo,
                                                             StructurePlaceSettings placementSettings) {
        RandomSource random = placementSettings.getRandom(blockInfo.pos());
        BlockState blockState = level.getBlockState(blockInfo.pos());
        if (locPredicate.test(blockState, random)) {
            return blockInfo;
        }
        return null;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return HBRegistry.StructureProcessorReg.LOC.get();
    }
}

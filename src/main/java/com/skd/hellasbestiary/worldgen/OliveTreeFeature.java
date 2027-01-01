package com.skd.hellasbestiary.worldgen;

import com.mojang.serialization.MapCodec;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.Optional;

public record OliveTreeFeature() implements Feature {

    private static final Identifier[] OLIVE_TREES = {
            Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "olive_tree/olive_tree_0"),
            Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "olive_tree/olive_tree_1"),
            Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "olive_tree/olive_tree_2")
    };

    public static final MapCodec<OliveTreeFeature> CODEC = MapCodec.unit(OliveTreeFeature::new);

    @Override
    public MapCodec<OliveTreeFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
        final Mirror mirror = Mirror.NONE;
        final Rotation rotation = Rotation.getRandom(random);

        final StructureTemplateManager manager = level.getLevel().getStructureTemplateManager();
        final Optional<StructureTemplate> optional = manager.get(OLIVE_TREES[random.nextInt(OLIVE_TREES.length)]);
        if (optional.isEmpty()) {
            return false;
        }
        final StructureTemplate template = optional.get();

        final BlockPos offset = new BlockPos(-3, 0, -3);
        final BlockPos pos = origin.offset(offset.rotate(rotation));

        final BoundingBox mbb = new BoundingBox(pos.getX() - 8, pos.getY() - 16, pos.getZ() - 8, pos.getX() + 8, pos.getY() + 16, pos.getZ() + 8);
        final StructurePlaceSettings placement = new StructurePlaceSettings()
                .setRotation(rotation).setMirror(mirror).setRandom(random).setBoundingBox(mbb)
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
        template.placeInWorld(level, pos, pos, placement, random, 2);
        return true;
    }
}

package com.skd.hellasbestiary.worldgen;

import com.mojang.serialization.Codec;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.Optional;

public class OliveTreeFeature extends Feature<TreeConfiguration> {

    private static final ResourceLocation[] OLIVE_TREES = {
            ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "olive_tree/olive_tree_0"),
            ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "olive_tree/olive_tree_1"),
            ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "olive_tree/olive_tree_2")
    };

    public OliveTreeFeature(final Codec<TreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<TreeConfiguration> context) {
        final Mirror mirror = Mirror.NONE;
        final Rotation rotation = Rotation.getRandom(context.random());
        final RandomSource random = context.random();

        final StructureTemplateManager manager = context.level().getLevel().getServer().getStructureManager();
        final Optional<StructureTemplate> optional = manager.get(OLIVE_TREES[random.nextInt(OLIVE_TREES.length)]);
        if (optional.isEmpty()) {
            return false;
        }
        final StructureTemplate template = optional.get();

        final BlockPos offset = new BlockPos(-3, 0, -3);
        final BlockPos pos = context.origin().offset(offset.rotate(rotation));

        final BoundingBox mbb = new BoundingBox(pos.getX() - 8, pos.getY() - 16, pos.getZ() - 8, pos.getX() + 8, pos.getY() + 16, pos.getZ() + 8);
        final StructurePlaceSettings placement = new StructurePlaceSettings()
                .setRotation(rotation).setMirror(mirror).setRandom(random).setBoundingBox(mbb)
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
        template.placeInWorld(context.level(), pos, pos, placement, random, 2);
        return true;
    }
}

package com.skd.hellasbestiary.worldgen;

import com.mojang.serialization.MapCodec;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.entity.monster.Centaur;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.Markings;
import net.minecraft.world.entity.animal.horse.Variant;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.Optional;

public class CentaurStructureProcessor extends StructureProcessor {

    public static final CentaurStructureProcessor INSTANCE = new CentaurStructureProcessor();
    public static final MapCodec<CentaurStructureProcessor> CODEC = MapCodec.unit(() -> INSTANCE);

    public CentaurStructureProcessor() {
        super();
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return HBRegistry.StructureProcessorReg.CENTAUR.get();
    }

    @Override
    public StructureTemplate.StructureEntityInfo processEntity(LevelReader level, BlockPos seedPos,
                                                               StructureTemplate.StructureEntityInfo rawEntityInfo,
                                                               StructureTemplate.StructureEntityInfo entityInfo,
                                                               StructurePlaceSettings placementSettings,
                                                               StructureTemplate template) {
        CompoundTag tag = entityInfo.nbt.copy();
        Optional<EntityType<?>> entityType = EntityType.by(tag);
        if (entityType.isPresent() && entityType.get() == HBRegistry.EntityReg.CENTAUR.get()) {
            final long seed = placementSettings.getBoundingBox().getCenter().asLong();
            RandomSource random = RandomSource.create(seed);
            Variant variant = Util.getRandom(Variant.values(), random);
            Markings markings = Util.getRandom(Markings.values(), random);
            tag.putInt(Centaur.KEY_VARIANT, variant.getId() & 255 | markings.getId() << 8 & '\uff00');
            return new StructureTemplate.StructureEntityInfo(entityInfo.pos, entityInfo.blockPos, tag);
        }
        return entityInfo;
    }
}

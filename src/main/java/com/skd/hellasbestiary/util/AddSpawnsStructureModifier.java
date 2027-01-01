package com.skd.hellasbestiary.util;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.common.world.ModifiableStructureInfo;
import net.neoforged.neoforge.common.world.StructureModifier;

public class AddSpawnsStructureModifier implements StructureModifier {

    private static final MapCodec<Weighted<MobSpawnSettings.SpawnerData>> SPAWN_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("type").forGetter(weighted -> weighted.value().type()),
            ExtraCodecs.POSITIVE_INT.fieldOf("weight").forGetter(Weighted::weight),
            IntProviders.CODEC.fieldOf("count").forGetter(weighted -> weighted.value().count())
    ).apply(instance, (type, weight, count) -> new Weighted<>(new MobSpawnSettings.SpawnerData(type, count), weight)));

    public static final MapCodec<AddSpawnsStructureModifier> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            RegistryCodecs.holderSet(Registries.STRUCTURE).fieldOf("structures").forGetter(AddSpawnsStructureModifier::getStructures),
            MobCategory.CODEC.fieldOf("category").forGetter(AddSpawnsStructureModifier::getCategory),
            SPAWN_CODEC.fieldOf("spawn").forGetter(AddSpawnsStructureModifier::getSpawn)
    ).apply(builder, AddSpawnsStructureModifier::new));

    protected final HolderSet<Structure> structures;
    protected final MobCategory category;
    protected final Weighted<MobSpawnSettings.SpawnerData> spawn;

    public AddSpawnsStructureModifier(HolderSet<Structure> structures, MobCategory category, Weighted<MobSpawnSettings.SpawnerData> spawn) {
        this.structures = structures;
        this.category = category;
        this.spawn = spawn;
    }

    public HolderSet<Structure> getStructures() {
        return structures;
    }

    public MobCategory getCategory() {
        return category;
    }

    public Weighted<MobSpawnSettings.SpawnerData> getSpawn() {
        return spawn;
    }

    @Override
    public void modify(RegistryAccess registries, Holder<Structure> structure, Phase phase, ModifiableStructureInfo.StructureInfo.Builder builder) {
        if (phase == Phase.ADD && this.structures.contains(structure)) {
            builder.getStructureSettings()
                    .getOrAddSpawnOverrides(category)
                    .addSpawn(spawn);
        }
    }

    @Override
    public MapCodec<? extends StructureModifier> codec() {
        return HBRegistry.StructureModifierReg.ADD_SPAWN.get();
    }
}

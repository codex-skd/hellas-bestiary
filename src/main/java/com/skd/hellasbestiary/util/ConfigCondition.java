package com.skd.hellasbestiary.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skd.hellasbestiary.HBConfig;
import net.neoforged.neoforge.common.conditions.ICondition;

public record ConfigCondition(String config) implements ICondition {
    public static final MapCodec<ConfigCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("config").forGetter(ConfigCondition::config)
    ).apply(instance, ConfigCondition::new));

    @Override
    public boolean test(final IContext context) {
        return switch (this.config) {
            case "mirroring_effect_enabled" -> HBConfig.CONFIG.isMirroringEffectEnabled();
            case "curse_of_circe_enabled" -> HBConfig.CONFIG.isCurseOfCirceEnabled();
            default -> false;
        };
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}

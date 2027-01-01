package com.skd.hellasbestiary.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

public record SalveData(WeightedMobEffectInstance useEffect, List<WeightedMobEffectInstance> bonusEffects, int rolls) {

    public static final Codec<SalveData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            WeightedMobEffectInstance.CODEC.fieldOf("use_effect").forGetter(SalveData::useEffect),
            WeightedMobEffectInstance.CODEC.listOf().optionalFieldOf("bonus_effects", List.of()).forGetter(SalveData::bonusEffects),
            Codec.INT.optionalFieldOf("rolls", 0).forGetter(SalveData::rolls)
    ).apply(instance, SalveData::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, List<WeightedMobEffectInstance>> BONUS_EFFECTS_STREAM_CODEC =
            WeightedMobEffectInstance.STREAM_CODEC.apply(ByteBufCodecs.list(8));

    public static final StreamCodec<RegistryFriendlyByteBuf, SalveData> STREAM_CODEC =
            StreamCodec.ofMember(SalveData::write, SalveData::read);

    private void write(final RegistryFriendlyByteBuf buffer) {
        WeightedMobEffectInstance.STREAM_CODEC.encode(buffer, useEffect);
        BONUS_EFFECTS_STREAM_CODEC.encode(buffer, bonusEffects);
        ByteBufCodecs.VAR_INT.encode(buffer, rolls);
    }

    private static SalveData read(final RegistryFriendlyByteBuf buffer) {
        return new SalveData(
                WeightedMobEffectInstance.STREAM_CODEC.decode(buffer),
                BONUS_EFFECTS_STREAM_CODEC.decode(buffer),
                ByteBufCodecs.VAR_INT.decode(buffer));
    }
}

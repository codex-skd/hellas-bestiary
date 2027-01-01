package com.skd.hellasbestiary.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.random.Weight;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class WeightedMobEffectInstance extends WeightedEntry.IntrusiveBase {

    public static final WeightedMobEffectInstance EMPTY = new WeightedMobEffectInstance(MobEffects.REGENERATION, 0, 0, Weight.of(1));

    public static final Codec<WeightedMobEffectInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            MobEffect.CODEC.fieldOf("mob_effect").forGetter(WeightedMobEffectInstance::getMobEffect),
            Codec.INT.optionalFieldOf("duration", 1).forGetter(WeightedMobEffectInstance::getDuration),
            Codec.INT.optionalFieldOf("amplifier", 1).forGetter(WeightedMobEffectInstance::getAmplifier),
            Weight.CODEC.optionalFieldOf("weight", Weight.of(1)).forGetter(WeightedMobEffectInstance::getWeight)
    ).apply(instance, WeightedMobEffectInstance::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, WeightedMobEffectInstance> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    private final MobEffectInstance effectInstance;

    public WeightedMobEffectInstance(final Holder<MobEffect> effect, int duration, int amplifier, Weight weight) {
        this(new MobEffectInstance(effect, duration, amplifier), weight);
    }

    public WeightedMobEffectInstance(final MobEffectInstance effect, Weight weight) {
        super(weight);
        this.effectInstance = new MobEffectInstance(effect);
    }

    public Holder<MobEffect> getMobEffect() {
        return effectInstance.getEffect();
    }

    public int getDuration() {
        return effectInstance.getDuration();
    }

    public int getAmplifier() {
        return effectInstance.getAmplifier();
    }

    public MobEffectInstance createMobEffectInstance() {
        return new MobEffectInstance(effectInstance);
    }
}

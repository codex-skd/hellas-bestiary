package com.skd.hellasbestiary.worldgen.maze;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skd.hellasbestiary.util.WeightedUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;

public class WeightedTemplate implements WeightedUtil.Entry {

    public static final Codec<WeightedTemplate> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("location").forGetter(WeightedTemplate::getLocation),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("weight", 1).forGetter(WeightedTemplate::getWeight)
    ).apply(instance, WeightedTemplate::new));

    private final Identifier location;
    private final int weight;

    public WeightedTemplate(Identifier location, int weight) {
        this.location = location;
        this.weight = weight;
    }

    @Override
    public int getWeight() {
        return weight;
    }

    /**
     * @return the Identifier ID of the structure template NBT
     */
    public Identifier getLocation() {
        return location;
    }
}

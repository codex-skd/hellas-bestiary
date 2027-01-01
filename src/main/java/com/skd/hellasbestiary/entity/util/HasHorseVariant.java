package com.skd.hellasbestiary.entity.util;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.equine.Markings;
import net.minecraft.world.entity.animal.equine.Variant;

public interface HasHorseVariant {

    int getPackedVariant();

    void setPackedVariant(int packedVariant);

    default Variant getVariant() {
        return Variant.byId(this.getPackedVariant() & 255);
    }

    default void setVariant(Variant variant) {
        this.setPackedVariant(variant.getId() & 255 | this.getPackedVariant() & -256);
    }

    default Markings getMarkings() {
        return Markings.byId((this.getPackedVariant() & '\uff00') >> 8);
    }

    default void setMarkings(Markings markings) {
        this.setPackedVariant(this.getPackedVariant() & 255 | markings.getId() << 8 & '\uff00');
    }

    default void setVariant(Variant variant, Markings markings) {
        this.setPackedVariant(variant.getId() & 255 | markings.getId() << 8 & '\uff00');
    }

    default float getRearingAmount(float partialTick) {
        return 0.0F;
    }

    default boolean isRearing() {
        return false;
    }

    default int getTailCounter() {
        return 0;
    }

    static float getTailRotation(final float ageInTicks) {
        return Mth.cos(ageInTicks * 0.7F) * 0.1F;
    }
}

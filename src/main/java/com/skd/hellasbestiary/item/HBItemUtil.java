package com.skd.hellasbestiary.item;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class HBItemUtil {

    private HBItemUtil() {
    }

    public static BlockHitResult raytraceFromEntity(final LivingEntity entity, final float range) {
        return raytraceFromEntity(entity, range, ClipContext.Fluid.SOURCE_ONLY);
    }

    public static BlockHitResult raytraceFromEntity(final LivingEntity entity, final float range,
                                                    final ClipContext.Fluid fluidMode) {
        final Vec3 startVec = entity.getEyePosition(1.0F);
        final float pitch = (float) Math.toRadians(-entity.getXRot());
        final float yaw = (float) Math.toRadians(-entity.getYRot());
        final float cosYaw = Mth.cos(yaw - (float) Math.PI);
        final float sinYaw = Mth.sin(yaw - (float) Math.PI);
        final float cosPitch = -Mth.cos(pitch);
        final float sinPitch = Mth.sin(pitch);
        final Vec3 endVec = startVec.add(
                sinYaw * cosPitch * range,
                sinPitch * range,
                cosYaw * cosPitch * range);
        return entity.level().clip(new ClipContext(startVec, endVec, ClipContext.Block.OUTLINE, fluidMode, entity));
    }
}

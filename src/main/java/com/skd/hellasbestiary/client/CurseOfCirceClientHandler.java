package com.skd.hellasbestiary.client;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.network.SCurseOfCircePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class CurseOfCirceClientHandler {

    private CurseOfCirceClientHandler() {
    }

    public static void handle(final SCurseOfCircePacket msg) {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        final Entity entity = mc.level.getEntity(msg.entityId);
        if (!(entity instanceof LivingEntity livingEntity)) {
            return;
        }
        if (msg.duration > 0) {
            livingEntity.addEffect(new MobEffectInstance(
                    HBRegistry.MobEffectReg.CURSE_OF_CIRCE.getHolder().orElseThrow(), msg.duration));
            livingEntity.playSound(SoundEvents.CHORUS_FRUIT_TELEPORT, 1.0F,
                    0.9F + livingEntity.getRandom().nextFloat() * 0.2F);
            if (livingEntity instanceof Mob mob) {
                mob.setPersistenceRequired();
            }
        } else {
            livingEntity.removeEffect(HBRegistry.MobEffectReg.CURSE_OF_CIRCE.getHolder().orElseThrow());
            livingEntity.playSound(SoundEvents.CHORUS_FRUIT_TELEPORT, 1.0F,
                    0.9F + livingEntity.getRandom().nextFloat() * 0.2F);
        }
    }
}

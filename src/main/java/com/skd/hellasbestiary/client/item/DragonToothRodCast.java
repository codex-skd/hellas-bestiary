package com.skd.hellasbestiary.client.item;

import com.mojang.serialization.MapCodec;
import com.skd.hellasbestiary.entity.misc.DragonToothHook;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Item model property that is true while the hook of the dragon tooth rod is thrown.
 */
public record DragonToothRodCast() implements ConditionalItemModelProperty {
    public static final MapCodec<DragonToothRodCast> MAP_CODEC = MapCodec.unit(new DragonToothRodCast());

    @Override
    public boolean get(final ItemStack itemStack, @Nullable final ClientLevel level, @Nullable final LivingEntity owner, final int seed, final ItemDisplayContext displayContext) {
        return owner instanceof Player player && !player.level().getEntitiesOfClass(DragonToothHook.class,
                player.getBoundingBox().inflate(128.0D),
                hook -> hook.getPlayerOwner() == player && hook.isAlive()).isEmpty();
    }

    @Override
    public MapCodec<DragonToothRodCast> type() {
        return MAP_CODEC;
    }
}

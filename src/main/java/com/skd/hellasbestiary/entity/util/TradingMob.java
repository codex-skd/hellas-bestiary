package com.skd.hellasbestiary.entity.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public interface TradingMob {

    @Nullable
    Player getTradingPlayer();

    void setTradingPlayer(@Nullable Player player);

    default boolean canPlayerTrade(final PathfinderMob self, final Player player) {
        return self.isAlive() && !self.isAggressive() && player.isAlive()
                && self.distanceToSqr(player) < 16.0D;
    }

    default boolean isTrading() {
        return getTradingPlayer() != null;
    }

    TagKey<net.minecraft.world.item.Item> getTradeTag();

    ResourceKey<LootTable> getTradeLootTable();

    default boolean sendAngryParticlesOnFail() {
        return false;
    }

    default List<ItemStack> getTradeResult(final PathfinderMob self, @Nullable final Player player, final ItemStack tradeItem) {
        if (!(self.level() instanceof ServerLevel serverLevel)) {
            return Collections.emptyList();
        }
        final LootTable lootTable = serverLevel.getServer().reloadableRegistries().getLootTable(getTradeLootTable());
        final LootParams.Builder builder = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.THIS_ENTITY, self);
        if (player != null) {
            builder.withOptionalParameter(LootContextParams.LAST_DAMAGE_PLAYER, player);
        }
        final LootParams params = builder.create(LootContextParamSets.PIGLIN_BARTER);
        return lootTable.getRandomItems(params);
    }

    default void trade(final PathfinderMob self, @Nullable final Player player, final ItemStack tradeItem) {
        if (!tradeItem.is(getTradeTag())) {
            return;
        }
        if (player == null) {
            return;
        }
        final List<ItemStack> results = getTradeResult(self, player, tradeItem);
        if (results.isEmpty()) {
            return;
        }
        tradeItem.shrink(1);
        for (final ItemStack stack : results) {
            net.minecraft.world.entity.ai.behavior.BehaviorUtils.throwItem(self, stack,
                    self.position().add(0.0D, self.getEyeHeight(), 0.0D));
        }
        if (tradeItem.isEmpty()) {
            ((TradingMob) self).setTradingPlayer(null);
        }
    }

    default InteractionResult startTrading(final PathfinderMob self, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        if (stack.is(getTradeTag()) && self.getOffhandItem().isEmpty()) {
            self.setItemInHand(InteractionHand.OFF_HAND, stack.split(1));
            ((TradingMob) self).setTradingPlayer(player);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    default Vec3 getTradeTargetPosition(final PathfinderMob self, @Nullable final Player player) {
        return self.position().add(0.0D, self.getEyeHeight(), 0.0D);
    }
}

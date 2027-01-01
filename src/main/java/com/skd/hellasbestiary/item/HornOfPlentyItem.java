package com.skd.hellasbestiary.item;

import java.util.function.Consumer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.component.TooltipDisplay;
import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;
import java.util.function.Supplier;

public class HornOfPlentyItem extends HasCraftRemainderItem {

    private static final ResourceKey<net.minecraft.world.level.storage.loot.LootTable> LOOT_TABLE =
            ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "gameplay/horn_of_plenty"));

    public HornOfPlentyItem(final Supplier<net.minecraft.world.item.Item> craftRemainderSupplier, final Item.Properties properties) {
        super(craftRemainderSupplier, properties);
    }

    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack itemStack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            sampleLoot(player, itemStack, serverLevel).forEach(item -> {
                final ItemEntity itemEntity = player.spawnAtLocation(serverLevel, item);
                if (itemEntity != null) {
                    itemEntity.setNoPickUpDelay();
                }
            });
        }
        final ItemStack container = new ItemStack(craftRemainderSupplier.get());
        final int damage = HBConfig.CONFIG.HORN_OF_PLENTY_DURABILITY_ON_USE.get();
        player.getCooldowns().addCooldown(itemStack, 5);
        if (!player.isCreative() && damage > 0) {
            itemStack.hurtAndBreak(damage, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
        return itemStack.isEmpty() ? InteractionResult.SUCCESS.heldItemTransformedTo(container) : InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final TooltipDisplay display,
                                final Consumer<Component> tooltip, final TooltipFlag flag) {
        tooltip.accept(Component.translatable(getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
    }

    protected List<ItemStack> sampleLoot(final Player player, final ItemStack itemStack, final ServerLevel level) {
        final LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(LOOT_TABLE);
        final LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, player.position())
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .withParameter(LootContextParams.TOOL, itemStack)
                .create(LootContextParamSets.GIFT);
        return lootTable.getRandomItems(params);
    }
}

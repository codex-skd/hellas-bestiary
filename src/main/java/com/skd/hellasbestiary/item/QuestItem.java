package com.skd.hellasbestiary.item;

import java.util.function.Consumer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.component.TooltipDisplay;
import com.skd.hellasbestiary.client.screen.ScreenLoader;
import com.skd.hellasbestiary.util.Quest;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.FuelValues;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;


public class QuestItem extends Item {

    public static final String KEY_QUEST = "quest_id";

    public QuestItem(final Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        if (level.isClientSide()) {
            openQuestScreenSafe(player, player.getInventory().getSelectedSlot(), stack);
        }
        return InteractionResult.CONSUME;
    }

    /**
     * Opens the quest screen on the client without class-loading client-only classes on a dedicated server.
     */
    private static void openQuestScreenSafe(final Player player, final int itemSlot, final ItemStack itemStack) {
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            ClientOnly.openQuestScreen(player, itemSlot, itemStack);
        }
    }

    /**
     * Holds references to client-only classes; never class-loaded on a dedicated server.
     */
    private static final class ClientOnly {

        private static void openQuestScreen(final Player player, final int itemSlot, final ItemStack itemStack) {
            ScreenLoader.openQuestScreen(player, itemSlot, itemStack);
        }
    }

    @Override
    public Component getName(final ItemStack stack) {
        final CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData != null) {
            final CompoundTag tag = customData.copyTag();
            if (tag.contains(KEY_QUEST)) {
                final Identifier questId = Identifier.tryParse(tag.getStringOr(KEY_QUEST, ""));
                if (questId != null) {
                    return Component.translatable(Quest.getDescriptionFromKey(questId));
                }
            }
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final TooltipDisplay display,
                                final Consumer<Component> tooltip, final TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.hellas_bestiary.quest.tooltip").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public int getBurnTime(final ItemStack itemStack, final net.minecraft.world.item.crafting.RecipeType<?> recipeType, final FuelValues fuelValues) {
        return 67;
    }
}

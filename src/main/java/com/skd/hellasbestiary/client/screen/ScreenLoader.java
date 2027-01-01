package com.skd.hellasbestiary.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class ScreenLoader {

    private ScreenLoader() {
    }

    public static void openQuestScreen(final Player player, final int itemSlot, final ItemStack itemStack) {
        // only load client-side, of course
        if (!player.level().isClientSide()) {
            return;
        }
        // open the gui
        Minecraft.getInstance().gui.setScreen(new QuestScreen(itemSlot, itemStack));
    }

    public static void openInstrumentScreen(final Player player, final int itemSlot, final ItemStack itemStack) {
        // only load client-side, of course
        if (!player.level().isClientSide()) {
            return;
        }
        // open the gui
        Minecraft.getInstance().gui.setScreen(new InstrumentScreen(itemSlot, itemStack));
    }
}

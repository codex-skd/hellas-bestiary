package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.client.screen.ScreenLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public class InstrumentItem extends Item {

    protected final Supplier<SoundEvent> sound;

    public InstrumentItem(final Item.Properties properties, final Supplier<SoundEvent> sound) {
        super(properties);
        this.sound = sound;
    }

    public float getVolume() {
        return 1.25F;
    }

    public SoundEvent getSound() {
        return sound.get();
    }

    @Override
    public int getUseDuration(final ItemStack stack, final net.minecraft.world.entity.LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(final ItemStack stack) {
        return UseAnim.CROSSBOW;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        if (level.isClientSide()) {
            openInstrumentScreenSafe(player, player.getInventory().selected, stack);
        }
        return InteractionResultHolder.consume(stack);
    }

    /**
     * Opens the instrument screen on the client without class-loading client-only classes on a dedicated server.
     */
    private static void openInstrumentScreenSafe(final Player player, final int itemSlot, final ItemStack itemStack) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientOnly.openInstrumentScreen(player, itemSlot, itemStack);
        }
    }

    /**
     * Holds references to client-only classes; never class-loaded on a dedicated server.
     */
    private static final class ClientOnly {

        private static void openInstrumentScreen(final Player player, final int itemSlot, final ItemStack itemStack) {
            ScreenLoader.openInstrumentScreen(player, itemSlot, itemStack);
        }
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final List<Component> tooltip, final TooltipFlag flag) {
        tooltip.add(Component.translatable("item.tooltip.right_click_instrument").withStyle(ChatFormatting.AQUA));
    }
}

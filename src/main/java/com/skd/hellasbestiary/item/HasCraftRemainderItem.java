package com.skd.hellasbestiary.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

public class HasCraftRemainderItem extends Item {

    protected Supplier<Item> craftRemainderSupplier;

    public HasCraftRemainderItem(final Supplier<Item> craftRemainderSupplier, Properties properties) {
        super(properties);
        this.craftRemainderSupplier = craftRemainderSupplier;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack item, Level level, LivingEntity entity) {
        ItemStack container = new ItemStack(craftRemainderSupplier.get());
        ItemStack result = super.finishUsingItem(item, level, entity);
        if (result.isEmpty()) {
            return container;
        }
        if (entity instanceof Player player && !player.isCreative()) {
            player.getInventory().add(container);
        }
        return result;
    }

    @Override
    public ItemStackTemplate getCraftingRemainder(final ItemInstance instance) {
        return new ItemStackTemplate(craftRemainderSupplier.get());
    }
}

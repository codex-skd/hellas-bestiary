package com.skd.hellasbestiary.util;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import javax.annotation.Nonnull;
import java.util.Optional;
import java.util.function.Supplier;

public class ReplaceDropsLootModifier extends LootModifier {

    public static final Supplier<MapCodec<ReplaceDropsLootModifier>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.mapCodec(inst ->
                    codecStart(inst)
                            .and(ItemStackTemplate.CODEC.fieldOf("itemstack").forGetter(ReplaceDropsLootModifier::getItemStack))
                            .and(Codec.BOOL.optionalFieldOf("replace", true).forGetter(ReplaceDropsLootModifier::isReplace))
                            .apply(inst, ReplaceDropsLootModifier::new)));

    private final ItemStackTemplate itemStack;
    private final boolean replace;

    protected ReplaceDropsLootModifier(final Optional<Holder<LootItemCondition>> condition, final int priority,
                                       final ItemStackTemplate itemStack, final boolean replace) {
        super(condition, priority);
        this.itemStack = itemStack;
        this.replace = replace;
    }

    public ItemStackTemplate getItemStack() {
        return itemStack;
    }

    public boolean isReplace() {
        return replace;
    }

    @Nonnull
    @Override
    protected ObjectArrayList<ItemStack> doApply(final ObjectArrayList<ItemStack> generatedLoot, final LootContext context) {
        // replace loot with item
        if (isReplace()) {
            return ObjectArrayList.of(itemStack.create());
        }
        // add loot to drops
        generatedLoot.add(itemStack.create());
        return generatedLoot;
    }

    @Nonnull
    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}

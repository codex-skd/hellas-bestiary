package com.skd.hellasbestiary.util;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class BronzeScrapLootModifier extends LootModifier {

    public static final Supplier<MapCodec<BronzeScrapLootModifier>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.mapCodec(inst ->
                    codecStart(inst)
                            .and(Codec.STRING.listOf().fieldOf("paths").forGetter(BronzeScrapLootModifier::getPaths))
                            .and(TagKey.codec(BuiltInRegistries.ITEM.key()).fieldOf("item_tag").forGetter(BronzeScrapLootModifier::getItemTag))
                            .and(IntProviders.CODEC.fieldOf("count").forGetter(BronzeScrapLootModifier::getCount))
                            .apply(inst, BronzeScrapLootModifier::new)));

    private final List<String> paths;
    private final TagKey<Item> itemTag;
    private final IntProvider count;

    protected BronzeScrapLootModifier(final Optional<Holder<LootItemCondition>> condition, final int priority,
                                      final List<String> paths, final TagKey<Item> itemTag, final IntProvider count) {
        super(condition, priority);
        this.paths = ImmutableList.copyOf(paths);
        this.itemTag = itemTag;
        this.count = count;
    }

    public List<String> getPaths() {
        return paths;
    }

    public TagKey<Item> getItemTag() {
        return itemTag;
    }

    public IntProvider getCount() {
        return count;
    }

    @Nonnull
    @Override
    protected ObjectArrayList<ItemStack> doApply(final ObjectArrayList<ItemStack> generatedLoot, final LootContext context) {
        final Identifier lootTable = context.getQueriedLootTableId();
        boolean matchesPath = false;
        // iterate over each path to check if this modifier can apply
        final String lootTableName = lootTable.toString();
        for (final String path : paths) {
            if (lootTableName.contains(path)) {
                matchesPath = true;
                break;
            }
        }
        if (!matchesPath) {
            return generatedLoot;
        }
        // resolve item tag
        final Optional<HolderSet.Named<Item>> items = BuiltInRegistries.ITEM.get(this.itemTag);
        if (items.isEmpty()) {
            return generatedLoot;
        }
        // add items from the item tag
        final HolderSet.Named<Item> tag = items.get();
        for (int i = 0, n = count.sample(context.getRandom()); i < n; i++) {
            final Optional<Holder<Item>> item = tag.getRandomElement(context.getRandom());
            item.ifPresent(holder -> generatedLoot.add(new ItemStack(holder)));
        }
        return generatedLoot;
    }

    @Nonnull
    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}

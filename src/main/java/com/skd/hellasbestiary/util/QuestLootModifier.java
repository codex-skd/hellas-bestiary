package com.skd.hellasbestiary.util;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class QuestLootModifier extends LootModifier {

    public static final Supplier<MapCodec<QuestLootModifier>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.mapCodec(inst ->
                    codecStart(inst)
                            .and(Codec.STRING.listOf().fieldOf("paths").forGetter(QuestLootModifier::getPaths))
                            .and(IntProviders.CODEC.fieldOf("count").forGetter(QuestLootModifier::getCount))
                            .apply(inst, QuestLootModifier::new)));

    private final List<String> paths;
    private final IntProvider count;

    protected QuestLootModifier(final Optional<Holder<LootItemCondition>> condition, final int priority,
                                final List<String> paths, final IntProvider count) {
        super(condition, priority);
        this.paths = ImmutableList.copyOf(paths);
        this.count = count;
    }

    public List<String> getPaths() {
        return paths;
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
        // add the given number of random quests
        for (int i = 0, n = count.sample(context.getRandom()); i < n; i++) {
            final ItemStack itemStack = Quest.createQuestItemStack(Quest.getRandomQuestId(context.getRandom()));
            generatedLoot.add(itemStack);
        }
        return generatedLoot;
    }

    @Nonnull
    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}

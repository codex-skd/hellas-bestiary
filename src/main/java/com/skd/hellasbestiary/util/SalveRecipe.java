package com.skd.hellasbestiary.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

import java.util.List;

public class SalveRecipe extends ShapelessRecipe {

    private final WeightedMobEffectInstance useEffect;
    private final List<WeightedMobEffectInstance> bonusEffects;
    private final int rolls;

    public SalveRecipe(final String group, final CraftingBookCategory category, final List<Ingredient> ingredients,
                       final ItemStack result, final WeightedMobEffectInstance useEffect,
                       final List<WeightedMobEffectInstance> bonusEffects, final int rolls) {
        super(group, category, result, NonNullList.of(Ingredient.EMPTY, ingredients.toArray(Ingredient[]::new)));
        this.useEffect = useEffect;
        this.bonusEffects = bonusEffects;
        this.rolls = rolls;
    }

    @Override
    public ItemStack assemble(final CraftingInput inv, final HolderLookup.Provider registries) {
        final ItemStack result = super.assemble(inv, registries);
        result.set(HBRegistry.DataComponentReg.SALVE_DATA.get(), new SalveData(useEffect, bonusEffects, rolls));
        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return HBRegistry.RecipeReg.OLIVE_SALVE.get();
    }

    public WeightedMobEffectInstance getUseEffect() {
        return useEffect;
    }

    public List<WeightedMobEffectInstance> getBonusEffects() {
        return bonusEffects;
    }

    public int getRolls() {
        return rolls;
    }

    public static class Serializer implements RecipeSerializer<SalveRecipe> {

        public static final MapCodec<SalveRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(SalveRecipe::getGroup),
                CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC).forGetter(SalveRecipe::category),
                Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").forGetter(SalveRecipe::getIngredients),
                ItemStack.CODEC.fieldOf("result").forGetter(recipe -> recipe.getResultItem(null)),
                WeightedMobEffectInstance.CODEC.fieldOf("use_effect").forGetter(SalveRecipe::getUseEffect),
                WeightedMobEffectInstance.CODEC.listOf().optionalFieldOf("bonus_effects", List.of()).forGetter(SalveRecipe::getBonusEffects),
                Codec.INT.optionalFieldOf("rolls", 0).forGetter(SalveRecipe::getRolls)
        ).apply(instance, SalveRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, List<WeightedMobEffectInstance>> BONUS_EFFECTS_STREAM_CODEC =
                WeightedMobEffectInstance.STREAM_CODEC.apply(ByteBufCodecs.list(8));

        public static final StreamCodec<RegistryFriendlyByteBuf, SalveRecipe> STREAM_CODEC =
                StreamCodec.ofMember(Serializer::write, Serializer::read);

        @Override
        public MapCodec<SalveRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SalveRecipe> streamCodec() {
            return STREAM_CODEC;
        }

        private static void write(final SalveRecipe recipe, final RegistryFriendlyByteBuf buffer) {
            ShapelessRecipe.Serializer.STREAM_CODEC.encode(buffer, recipe);
            WeightedMobEffectInstance.STREAM_CODEC.encode(buffer, recipe.getUseEffect());
            BONUS_EFFECTS_STREAM_CODEC.encode(buffer, recipe.getBonusEffects());
            ByteBufCodecs.VAR_INT.encode(buffer, recipe.getRolls());
        }

        private static SalveRecipe read(final RegistryFriendlyByteBuf buffer) {
            final ShapelessRecipe base = ShapelessRecipe.Serializer.STREAM_CODEC.decode(buffer);
            final WeightedMobEffectInstance useEffect = WeightedMobEffectInstance.STREAM_CODEC.decode(buffer);
            final List<WeightedMobEffectInstance> bonusEffects = BONUS_EFFECTS_STREAM_CODEC.decode(buffer);
            final int rolls = ByteBufCodecs.VAR_INT.decode(buffer);
            return new SalveRecipe(base.getGroup(), base.category(), base.getIngredients(), base.getResultItem(null),
                    useEffect, bonusEffects, rolls);
        }
    }
}

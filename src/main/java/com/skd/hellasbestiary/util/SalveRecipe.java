package com.skd.hellasbestiary.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.NormalCraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

import java.util.List;

public class SalveRecipe extends ShapelessRecipe {

    private final WeightedMobEffectInstance useEffect;
    private final List<WeightedMobEffectInstance> bonusEffects;
    private final int rolls;
    private final List<Ingredient> ingredients;
    private final ItemStackTemplate resultTemplate;

    public SalveRecipe(final String group, final CraftingBookCategory category, final List<Ingredient> ingredients,
                       final ItemStackTemplate result, final WeightedMobEffectInstance useEffect,
                       final List<WeightedMobEffectInstance> bonusEffects, final int rolls) {
        super(new Recipe.CommonInfo(true),
              new CraftingRecipe.CraftingBookInfo(category, group),
              result,
              ingredients);
        this.useEffect = useEffect;
        this.bonusEffects = bonusEffects;
        this.rolls = rolls;
        this.ingredients = List.copyOf(ingredients);
        this.resultTemplate = result;
    }

    @Override
    public ItemStack assemble(final CraftingInput inv) {
        final ItemStack result = super.assemble(inv);
        result.set(HBRegistry.DataComponentReg.SALVE_DATA.get(), new SalveData(useEffect, bonusEffects, rolls));
        return result;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RecipeSerializer<ShapelessRecipe> getSerializer() {
        return (RecipeSerializer<ShapelessRecipe>) (RecipeSerializer<?>) HBRegistry.RecipeReg.OLIVE_SALVE.get();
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

    public String getGroup() {
        return group();
    }

    public CraftingBookCategory getCategory() {
        return category();
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public ItemStackTemplate getResultTemplate() {
        return resultTemplate;
    }

    public static final MapCodec<SalveRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(SalveRecipe::getGroup),
            CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC).forGetter(SalveRecipe::getCategory),
            Ingredient.CODEC.listOf(1, 9).fieldOf("ingredients").forGetter(SalveRecipe::getIngredients),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(SalveRecipe::getResultTemplate),
            WeightedMobEffectInstance.CODEC.fieldOf("use_effect").forGetter(SalveRecipe::getUseEffect),
            WeightedMobEffectInstance.CODEC.listOf().optionalFieldOf("bonus_effects", List.of()).forGetter(SalveRecipe::getBonusEffects),
            Codec.INT.optionalFieldOf("rolls", 0).forGetter(SalveRecipe::getRolls)
    ).apply(instance, SalveRecipe::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, List<Ingredient>> INGREDIENTS_STREAM_CODEC =
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list());

    private static final StreamCodec<RegistryFriendlyByteBuf, List<WeightedMobEffectInstance>> BONUS_EFFECTS_STREAM_CODEC =
            WeightedMobEffectInstance.STREAM_CODEC.apply(ByteBufCodecs.list(8));

    public static final StreamCodec<RegistryFriendlyByteBuf, SalveRecipe> STREAM_CODEC =
            StreamCodec.ofMember(SalveRecipe::write, SalveRecipe::read);

    public static final RecipeSerializer<SalveRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    private static void write(final SalveRecipe recipe, final RegistryFriendlyByteBuf buffer) {
        buffer.writeUtf(recipe.getGroup());
        CraftingBookCategory.STREAM_CODEC.encode(buffer, recipe.getCategory());
        INGREDIENTS_STREAM_CODEC.encode(buffer, recipe.getIngredients());
        ItemStackTemplate.STREAM_CODEC.encode(buffer, recipe.getResultTemplate());
        WeightedMobEffectInstance.STREAM_CODEC.encode(buffer, recipe.getUseEffect());
        BONUS_EFFECTS_STREAM_CODEC.encode(buffer, recipe.getBonusEffects());
        ByteBufCodecs.VAR_INT.encode(buffer, recipe.getRolls());
    }

    private static SalveRecipe read(final RegistryFriendlyByteBuf buffer) {
        final String group = buffer.readUtf();
        final CraftingBookCategory category = CraftingBookCategory.STREAM_CODEC.decode(buffer);
        final List<Ingredient> ingredients = INGREDIENTS_STREAM_CODEC.decode(buffer);
        final ItemStackTemplate result = ItemStackTemplate.STREAM_CODEC.decode(buffer);
        final WeightedMobEffectInstance useEffect = WeightedMobEffectInstance.STREAM_CODEC.decode(buffer);
        final List<WeightedMobEffectInstance> bonusEffects = BONUS_EFFECTS_STREAM_CODEC.decode(buffer);
        final int rolls = ByteBufCodecs.VAR_INT.decode(buffer);
        return new SalveRecipe(group, category, ingredients, result, useEffect, bonusEffects, rolls);
    }
}

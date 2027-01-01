package com.skd.hellasbestiary.item;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.util.SalveData;
import com.skd.hellasbestiary.util.WeightedMobEffectInstance;
import com.skd.hellasbestiary.util.WeightedUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class OliveSalveItem extends Item {

    public OliveSalveItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack itemStack) {
        return UseAnim.CROSSBOW;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack itemStack, Level level, LivingEntity entity) {
        if (!level.isClientSide()) {
            final SalveData data = itemStack.get(HBRegistry.DataComponentReg.SALVE_DATA.get());
            if (data != null) {
                // create list of potion effects
                List<MobEffectInstance> effects = new ArrayList<>();
                // add primary effect to list
                effects.add(data.useEffect().createMobEffectInstance());
                // add bonus effects to list
                effects.addAll(getBonusEffectInstances(data, entity.getRandom()));
                // apply potion effects
                for (MobEffectInstance effect : effects) {
                    if (effect != null) {
                        entity.addEffect(effect);
                    }
                }
            }
        }
        return super.finishUsingItem(itemStack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack itemStack, Item.TooltipContext context, List<Component> list, TooltipFlag flag) {
        final SalveData data = itemStack.get(HBRegistry.DataComponentReg.SALVE_DATA.get());
        if (data != null) {
            list.add(Component.translatable(this.getDescriptionId() + ".tooltip",
                    Component.translatable(data.useEffect().getMobEffect().value().getDescriptionId()))
                    .withStyle(ChatFormatting.BLUE));
        } else {
            list.add(Component.translatable("effect.none").withStyle(ChatFormatting.BLUE));
        }
    }

    private List<MobEffectInstance> getBonusEffectInstances(final SalveData data, final RandomSource random) {
        List<MobEffectInstance> mobEffects = new ArrayList<>();
        // add mob effects to the result list
        for (int i = 0; i < data.rolls(); i++) {
            WeightedMobEffectInstance weightedEntry = WeightedUtil.sample(data.bonusEffects(), random);
            if (weightedEntry != null) {
                mobEffects.add(weightedEntry.createMobEffectInstance());
            }
        }
        return mobEffects;
    }
}

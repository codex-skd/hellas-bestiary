package com.skd.hellasbestiary.integration;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.item.QuestItem;
import org.jetbrains.annotations.Nullable;

@JeiPlugin
public class JEICompat implements IModPlugin {

    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "jei_provider");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerItemSubtypes(final ISubtypeRegistration registration) {
        final ISubtypeInterpreter<ItemStack> interpreter = new ISubtypeInterpreter<>() {
            @Override
            public @Nullable Object getSubtypeData(final ItemStack stack, final UidContext context) {
                final CustomData data = stack.get(DataComponents.CUSTOM_DATA);
                if (data != null) {
                    final CompoundTag tag = data.copyTag();
                    if (tag.contains(QuestItem.KEY_QUEST)) {
                        return tag.getString(QuestItem.KEY_QUEST);
                    }
                }
                return null;
            }

            @Override
            public String getLegacyStringSubtypeInfo(final ItemStack stack, final UidContext context) {
                final CustomData data = stack.get(DataComponents.CUSTOM_DATA);
                if (data != null) {
                    final CompoundTag tag = data.copyTag();
                    if (tag.contains(QuestItem.KEY_QUEST)) {
                        return tag.getString(QuestItem.KEY_QUEST);
                    }
                }
                return "empty";
            }
        };
        registration.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, HBRegistry.ItemReg.QUEST.get(), interpreter);
    }
}

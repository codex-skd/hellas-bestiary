package com.skd.hellasbestiary.client.screen;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.item.QuestItem;
import com.skd.hellasbestiary.util.Quest;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.List;

public class QuestScreen extends Screen {

    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/gui/quest.png");

    private static final int IMAGE_WIDTH = 195;
    private static final int IMAGE_HEIGHT = 146;
    private static final int MARGIN_Y = 14;
    private static final int MARGIN_X = 12;

    private final int itemSlot;
    private final ItemStack itemStack;
    private final ResourceLocation questId;
    private final Quest quest;

    /** The x position of the upper-left corner **/
    private int x;
    /** The y position of the upper-left corner **/
    private int y;

    private MutableComponent title;
    private List<MutableComponent> components;

    protected QuestScreen(final int itemSlot, final ItemStack itemStack) {
        super(Component.empty());
        this.itemSlot = itemSlot;
        this.itemStack = itemStack;
        if (itemStack.is(HBRegistry.ItemReg.QUEST.get()) && itemStack.has(DataComponents.CUSTOM_DATA)) {
            final CustomData customData = itemStack.get(DataComponents.CUSTOM_DATA);
            final CompoundTag tag = customData.copyTag();
            if (tag.contains(QuestItem.KEY_QUEST)) {
                this.questId = ResourceLocation.tryParse(tag.getString(QuestItem.KEY_QUEST));
                this.quest = this.questId == null ? Quest.EMPTY
                        : HellasBestiary.QUEST_MAP.getOrDefault(this.questId, Quest.EMPTY);
            } else {
                this.questId = ResourceLocation.withDefaultNamespace("empty");
                this.quest = Quest.EMPTY;
            }
        } else {
            this.questId = ResourceLocation.withDefaultNamespace("empty");
            this.quest = Quest.EMPTY;
        }
    }

    @Override
    protected void init() {
        super.init();
        this.x = (this.width - IMAGE_WIDTH) / 2;
        this.y = (this.height - IMAGE_HEIGHT) / 2;
        this.title = this.quest.getDescription().withStyle(ChatFormatting.UNDERLINE);
        this.components = this.quest.getComponents();
    }

    @Override
    public void render(GuiGraphics guiGraphics, final int mouseX, final int mouseY, final float partialTick) {
        // draw background
        guiGraphics.blit(BACKGROUND, this.x, this.y, 0, 0, IMAGE_WIDTH, IMAGE_HEIGHT);
        // draw title
        final int maxWidth = IMAGE_WIDTH - MARGIN_X * 2;
        int startX = (this.width - this.font.width(this.title)) / 2;
        int startY = this.y + MARGIN_Y;
        guiGraphics.drawString(this.font, this.title, startX, startY, 0, false);
        // draw components
        startX = this.x + MARGIN_X;
        startY += this.font.lineHeight + 4;
        for (final MutableComponent text : this.components) {
            guiGraphics.drawWordWrap(this.font, FormattedText.of(text.getString()), startX, startY, maxWidth, 0);
            startY += this.font.wordWrapHeight(text.getString(), maxWidth) + 2;
        }
        // draw other widgets
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // do nothing, the default one blurs and darkens what is already drawn
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

package com.skd.hellasbestiary.client.screen;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.item.QuestItem;
import com.skd.hellasbestiary.util.Quest;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.List;

public class QuestScreen extends Screen {

    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/gui/quest.png");

    private static final int IMAGE_WIDTH = 195;
    private static final int IMAGE_HEIGHT = 146;
    private static final int MARGIN_Y = 14;
    private static final int MARGIN_X = 12;

    private final int itemSlot;
    private final ItemStack itemStack;
    private final Identifier questId;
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
                this.questId = Identifier.tryParse(tag.getStringOr(QuestItem.KEY_QUEST, ""));
                this.quest = this.questId == null ? Quest.EMPTY
                        : HellasBestiary.QUEST_MAP.getOrDefault(this.questId, Quest.EMPTY);
            } else {
                this.questId = Identifier.withDefaultNamespace("empty");
                this.quest = Quest.EMPTY;
            }
        } else {
            this.questId = Identifier.withDefaultNamespace("empty");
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
    public void extractBackground(GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
        // draw background
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, this.x, this.y, 0.0F, 0.0F, IMAGE_WIDTH, IMAGE_HEIGHT, 256, 256);
        // the world behind is neither blurred nor darkened
        this.minecraft.gui.hud.extractDeferredSubtitles();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float partialTick) {
        // draw other widgets
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        // draw title
        final int maxWidth = IMAGE_WIDTH - MARGIN_X * 2;
        int startX = (this.width - this.font.width(this.title)) / 2;
        int startY = this.y + MARGIN_Y;
        graphics.text(this.font, this.title, startX, startY, 0xFF000000, false);
        // draw components
        startX = this.x + MARGIN_X;
        startY += this.font.lineHeight + 4;
        for (final MutableComponent text : this.components) {
            for (final FormattedCharSequence line : this.font.split(FormattedText.of(text.getString()), maxWidth)) {
                graphics.text(this.font, line, startX, startY, 0xFF000000, false);
                startY += this.font.lineHeight;
            }
            startY += 2;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

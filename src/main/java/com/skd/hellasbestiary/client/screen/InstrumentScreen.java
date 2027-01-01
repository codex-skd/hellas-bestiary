package com.skd.hellasbestiary.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.client.screen.radial.NoteRadialMenuItem;
import com.skd.hellasbestiary.client.screen.radial.RadialMenuHelper;
import com.skd.hellasbestiary.client.screen.radial.RadialMenuItem;
import com.skd.hellasbestiary.item.InstrumentItem;
import com.skd.hellasbestiary.util.Song;
import com.skd.hellasbestiary.util.SongManager;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class InstrumentScreen extends Screen {

    private static final ResourceLocation WIDGETS = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "textures/gui/song_widgets.png");

    private static final String[] NOTE_NAMES = {
            "g", "g_sharp", "a", "a_sharp", "b", "c",
            "c_sharp", "d", "d_sharp", "e", "f", "f_sharp"
    };
    private static final int VISIBLE_NOTE_COUNT = 12;
    private static final int GROUP_COUNT = 2;
    private static final int RADIAL_WIDTH = 80;
    private static final int RADIAL_HEIGHT = RADIAL_WIDTH;
    private static final int RADIAL_ITEM_WIDTH = 40;
    private static final int RADIAL_ITEM_HEIGHT = RADIAL_ITEM_WIDTH;

    private static final int VISIBLE_SONG_COUNT = 6;
    private static final int SONG_WIDTH = 170;
    private static final int SONG_HEIGHT = 24;
    private static final int SONG_RADIAL_MARGIN = 12;
    private static final int SCROLL_WIDTH = 12;
    private static final int SCROLL_HEIGHT = 15;

    private static final int BACKGROUND_COLOR = 0x3F000000;
    private static final int BACKGROUND_HOVER_COLOR = 0x3FFFFFFF;

    private static final int TEXTURE_WIDTH = 256;
    private static final int TEXTURE_HEIGHT = 256;

    private final RadialMenuHelper helper;
    private final int itemSlot;
    private final ItemStack itemStack;
    private final InstrumentItem instrument;

    private NoteRadialMenuItem[] items = new NoteRadialMenuItem[VISIBLE_NOTE_COUNT * GROUP_COUNT];
    private final List<RadialMenuItem> visibleItems;
    private int group;
    /**
     * The x position of the center of the screen
     **/
    private float x;
    /**
     * The y position of the center of the screen
     **/
    private float y;

    private List<ResourceLocation> songs;
    private SongButton[] songButtons;
    private ScrollButton scrollButton;
    private ResourceLocation song;
    private int tickCount;
    private float scrollAmount;
    private boolean songsVisible;
    private boolean isDraggingScrollbar;

    private Component octaveControlComponent;
    private Component songVisibilityComponent;

    public InstrumentScreen(int itemSlot, ItemStack itemStack) {
        super(Component.empty());
        if (!(itemStack.getItem() instanceof InstrumentItem)) {
            throw new IllegalArgumentException("Instrument Screen received an item that is not InstrumentItem");
        }
        this.instrument = (InstrumentItem) itemStack.getItem();
        this.visibleItems = new ArrayList<>();
        this.helper = new RadialMenuHelper(this, visibleItems, RADIAL_WIDTH - RADIAL_ITEM_WIDTH, RADIAL_WIDTH,
                BACKGROUND_COLOR, BACKGROUND_HOVER_COLOR);
        this.itemSlot = itemSlot;
        this.itemStack = itemStack;
        // create radial menu items
        for (int i = 0, n = items.length; i < n; i++) {
            items[i] = new NoteRadialMenuItem(this, Component.translatable("screen." + HellasBestiary.MOD_ID + ".note." + NOTE_NAMES[i % NOTE_NAMES.length]), i + 1);
        }
        // create song items
        this.songs = new ArrayList<>(HellasBestiary.SONG_MAP.keySet());
    }

    @Override
    protected void init() {
        super.init();
        this.x = width / 2.0F;
        this.y = height / 2.0F - 9.0F;
        octaveControlComponent = Component.translatable("screen." + HellasBestiary.MOD_ID + ".controls.octave");
        songVisibilityComponent = Component.translatable("screen." + HellasBestiary.MOD_ID + ".controls.songs");
        // add song buttons
        int songY = (int) (this.y) - (VISIBLE_SONG_COUNT * SONG_HEIGHT) / 2;
        this.songButtons = new SongButton[VISIBLE_SONG_COUNT];
        for (int i = 0; i < VISIBLE_SONG_COUNT; i++) {
            this.songButtons[i] = this.addRenderableWidget(new SongButton(this, 0, songY + SONG_HEIGHT * i));
        }
        // add scroll button
        this.scrollButton = this.addRenderableWidget(new ScrollButton(this, 0, songY));
        // initialize group and scroll amount
        setGroup(0);
        setSongScrollAmount(0.0F);
        setSongsVisible(false);
    }

    @Override
    public void tick() {
        super.tick();
        this.tickCount++;
        if (this.song != null) {
            SongManager.playMusic(getMinecraft().player, instrument, song, tickCount, instrument.getVolume(), instrument.getVolume() * 0.5F);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // draw radial menu background
        helper.drawBackground(guiGraphics, x, y, 0);
        // draw other widgets
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        // draw radial menu items
        helper.drawItems(guiGraphics, (int) x, (int) y, 0, RADIAL_ITEM_WIDTH, RADIAL_ITEM_HEIGHT, this.font,
                Minecraft.getInstance().getItemRenderer());
        // draw other text
        float octaveX = x - font.width(octaveControlComponent) / 2.0f;
        guiGraphics.drawString(font, octaveControlComponent, (int) octaveX, (int) (y + RADIAL_HEIGHT + 4), 0xFFFFFF);
        float visibilityX = x - font.width(songVisibilityComponent) / 2.0f;
        guiGraphics.drawString(font, songVisibilityComponent, (int) visibilityX,
                (int) (y + RADIAL_HEIGHT + 4 + font.lineHeight + 1), 0xFFFFFF);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        helper.processMouse(this.x, this.y, (int) mouseX, (int) mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (songsVisible && mouseX < this.x - RADIAL_WIDTH - SONG_RADIAL_MARGIN) {
            // attempt to scroll song menu
            float scrollAmount = Mth.clamp(this.scrollAmount - (float) scrollY * (1.0F / Math.max(1, this.songs.size() - VISIBLE_SONG_COUNT)), 0.0F, 1.0F);
            setSongScrollAmount(scrollAmount);
            scrollButton.setScrollAmount(scrollAmount);
        } else {
            // attempt to scroll radial menu
            setGroup((int) (this.group + scrollY));
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.isDraggingScrollbar = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_SPACE) {
            setSongsVisible(!songsVisible);
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // do nothing, the default one blurs and darkens what is already drawn
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /**
     * Draws a tinted section of the song widgets texture.
     * Equivalent to the 1.19.2 RenderSystem.setShaderColor + blit combination.
     **/
    private static void drawTintedBlit(final int x, final int y, final int u, final int v,
                                       final int width, final int height,
                                       final float r, final float g, final float b, final float a) {
        final float minU = (float) u / TEXTURE_WIDTH;
        final float minV = (float) v / TEXTURE_HEIGHT;
        final float maxU = minU + (float) width / TEXTURE_WIDTH;
        final float maxV = minV + (float) height / TEXTURE_HEIGHT;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, WIDGETS);
        RenderSystem.setShaderColor(r, g, b, a);
        final Tesselator tesselator = Tesselator.getInstance();
        final BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.addVertex(x, y, 0.0F).setUv(minU, minV);
        buffer.addVertex(x, y + height, 0.0F).setUv(minU, maxV);
        buffer.addVertex(x + width, y + height, 0.0F).setUv(maxU, maxV);
        buffer.addVertex(x + width, y, 0.0F).setUv(maxU, minV);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    private void setGroup(final int group) {
        this.group = Mth.clamp(group, 0, GROUP_COUNT - 1);
        this.visibleItems.clear();
        for (int i = this.group * VISIBLE_NOTE_COUNT, n = (this.group + 1) * VISIBLE_NOTE_COUNT; i < n; i++) {
            this.visibleItems.add(items[i]);
        }
    }

    private void setSongScrollAmount(final float amount) {
        this.scrollAmount = Mth.clamp(amount, 0.0F, 1.0F);
        final int startIndex = Math.max(0, Math.round(scrollAmount * songs.size()) - VISIBLE_SONG_COUNT);
        for (int buttonId = 0; buttonId < VISIBLE_SONG_COUNT; buttonId++) {
            int index = buttonId + startIndex;
            this.songButtons[buttonId].setSong(this.songsVisible && index < songs.size() ? songs.get(index) : null);
        }
        scrollButton.setScrollAmount(scrollAmount);
    }

    private void setSongsVisible(final boolean songsVisible) {
        this.songsVisible = songsVisible;
        if (songsVisible) {
            this.x = this.width / 2.0F + SONG_WIDTH / 2.0F;
        } else {
            this.x = this.width / 2.0F;
        }
        setSongScrollAmount(this.scrollAmount);
        scrollButton.visible = songsVisible;
    }

    public void playNote(int note) {
        SongManager.playNoteAt(minecraft.player, instrument, note, instrument.getVolume());
    }

    private static class SongButton extends Button {

        private final InstrumentScreen screen;
        private ResourceLocation songId;
        private Component name;
        private Component credits;

        public SongButton(final InstrumentScreen screen, final int x, final int y) {
            super(Button.builder(Component.empty(), b -> {
            }).bounds(x, y, SONG_WIDTH, SONG_HEIGHT));
            this.screen = screen;
            this.visible = false;
        }

        @Override
        protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            if (this.visible) {
                // draw button background
                int color = isSelected() ? InstrumentScreen.BACKGROUND_HOVER_COLOR : InstrumentScreen.BACKGROUND_COLOR;
                int r = (color >> 16) & 0xFF;
                int g = (color >> 8) & 0xFF;
                int b = (color >> 0) & 0xFF;
                int a = (color >> 24) & 0xFF;
                InstrumentScreen.drawTintedBlit(this.getX(), this.getY(), 0, 0, this.width, this.height,
                        r / 255.0F, g / 255.0F, b / 255.0F, a / 255.0F);
                // draw the song name and credits
                guiGraphics.drawString(screen.font, name, this.getX() + 3, this.getY() + 4, 0);
                guiGraphics.drawString(screen.font, credits, this.getX() + 3, this.getY() + 5 + screen.font.lineHeight, 0);
            }
        }


        /**
         * @return whether this button should render as selected
         **/
        protected boolean isSelected() {
            return this.isHovered || (screen.song == this.songId);
        }

        @Override
        public void onPress() {
            this.screen.tickCount = 0;
            if (this.screen.song != null && this.screen.song == this.songId) {
                this.screen.song = null;
            } else {
                this.screen.song = this.songId;
            }
        }

        public void setSong(final ResourceLocation songId) {
            this.songId = songId;
            if (songId != null) {
                this.setX((int) (screen.x) - RADIAL_WIDTH - SONG_RADIAL_MARGIN - SONG_WIDTH);
                this.visible = true;
                Song song = HellasBestiary.SONG_MAP.getOrDefault(songId, Song.EMPTY);
                this.name = song.getName().copy().withStyle(ChatFormatting.WHITE);
                this.credits = song.getCredits().copy().withStyle(ChatFormatting.GRAY);
            } else {
                this.visible = false;
            }
        }
    }

    private static class ScrollButton extends Button {

        private InstrumentScreen screen;
        private int scrollY;

        public ScrollButton(final InstrumentScreen screen, int x, int y) {
            super(Button.builder(Component.empty(), b -> {}).bounds(x, y, SCROLL_WIDTH, VISIBLE_SONG_COUNT * SONG_HEIGHT));
            this.screen = screen;
        }

        @Override
        protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            if (this.visible) {
                // draw button background
                int color = isHoveredOrFocused() || screen.isDraggingScrollbar ? InstrumentScreen.BACKGROUND_HOVER_COLOR : InstrumentScreen.BACKGROUND_COLOR;
                int r = (color >> 16) & 0xFF;
                int g = (color >> 8) & 0xFF;
                int b = (color >> 0) & 0xFF;
                int a = (color >> 24) & 0xFF;
                InstrumentScreen.drawTintedBlit(this.getX(), this.scrollY, 0, 26, SCROLL_WIDTH, SCROLL_HEIGHT,
                        r / 255.0F, g / 255.0F, b / 255.0F, a / 255.0F);
            }
        }

        @Override
        protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
            screen.isDraggingScrollbar = true;
            float scrollAmount = Mth.clamp((float) (mouseY - this.getY()) / (float) this.height, 0.0F, 1.0F);
            screen.setSongScrollAmount(scrollAmount);
            this.setScrollAmount(scrollAmount);
        }

        public void setScrollAmount(final float scrollAmount) {
            this.setX((int) screen.x - RADIAL_WIDTH - SONG_RADIAL_MARGIN - SONG_WIDTH - this.width - 2);
            this.scrollY = this.getY() + (int) (scrollAmount * (float)(this.height - SCROLL_HEIGHT));
        }
    }
}

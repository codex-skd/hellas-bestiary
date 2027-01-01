package com.skd.hellasbestiary.worldgen.maze;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProtectedBlockProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.RandomBlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.apache.commons.lang3.tuple.ImmutablePair;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class MazePiece extends StructurePiece {

    private static final String KEY_OPENINGS = "Openings";
    private static final String KEY_VARIANT = "Variant";
    private static final String KEY_TEMPLATE = "Template";

    public static final int WIDTH = 6;
    public static final int HEIGHT = 7;

    public static final StructureProcessor AGE_PROCESSOR = new RuleProcessor(List.of(
            new ProcessorRule(new RandomBlockMatchTest(HBRegistry.BlockReg.CRETAN_STONE.brick().get(), 0.44F),
                    AlwaysTrueTest.INSTANCE,
                    HBRegistry.BlockReg.CRETAN_STONE.crackedBrick().get().defaultBlockState()
            ),
            new ProcessorRule(new RandomBlockMatchTest(HBRegistry.BlockReg.CRETAN_STONE.polished().get(), 0.38F),
                    AlwaysTrueTest.INSTANCE,
                    HBRegistry.BlockReg.CRETAN_STONE.crackedPolished().get().defaultBlockState()
            )
    ));

    public static final StructureProcessor PROTECTED_PROCESSOR = new ProtectedBlockProcessor(BlockTags.FEATURES_CANNOT_REPLACE);

    public static final Map<Vector4i<Boolean>, ImmutablePair<Variant, Direction>> OPENINGS_MAP = new HashMap<>();

    static {
        add(false, false, false, false, Variant.NONE, Direction.NORTH);
        add(false, false, false, true, Variant.DEAD_END, Direction.EAST);
        add(false, false, true, false, Variant.DEAD_END, Direction.NORTH);
        add(false, false, true, true, Variant.CORNER, Direction.NORTH);
        add(false, true, false, false, Variant.DEAD_END, Direction.WEST);
        add(false, true, false, true, Variant.TWO_WAY, Direction.EAST);
        add(false, true, true, false, Variant.CORNER, Direction.WEST);
        add(false, true, true, true, Variant.THREE_WAY, Direction.NORTH);
        add(true, false, false, false, Variant.DEAD_END, Direction.SOUTH);
        add(true, false, false, true, Variant.CORNER, Direction.EAST);
        add(true, false, true, false, Variant.TWO_WAY, Direction.NORTH);
        add(true, false, true, true, Variant.THREE_WAY, Direction.EAST);
        add(true, true, false, false, Variant.CORNER, Direction.SOUTH);
        add(true, true, false, true, Variant.THREE_WAY, Direction.SOUTH);
        add(true, true, true, false, Variant.THREE_WAY, Direction.WEST);
        add(true, true, true, true, Variant.FOUR_WAY, Direction.NORTH);
    }

    private static void add(boolean north, boolean east, boolean south, boolean west, Variant variant, Direction direction) {
        Vector4i<Boolean> vec = new Vector4i<>(north, east, south, west);
        OPENINGS_MAP.put(vec, ImmutablePair.of(variant, direction));
    }

    private Vector4i<Boolean> openings;
    private Variant variant;
    @Nullable
    private ResourceLocation template;
    private Direction pieceDirection = Direction.NORTH;
    private Rotation pieceRotation = Rotation.NONE;
    private Mirror pieceMirror = Mirror.NONE;

    public MazePiece(Vector4i<Boolean> openings, Variant variant, Direction direction, int depth, BoundingBox boundingBox) {
        super(HBRegistry.StructureReg.MAZE_PIECE.get(), depth, boundingBox);
        this.openings = openings;
        this.variant = variant;
        this.setOrientation(direction);
    }

    public MazePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        this(tag);
    }

    public MazePiece(CompoundTag tag) {
        super(HBRegistry.StructureReg.MAZE_PIECE.get(), tag);
        this.variant = Variant.getByName(tag.getString(KEY_VARIANT));
        this.template = ResourceLocation.tryParse(tag.getString(KEY_TEMPLATE));
        ListTag wallTag = tag.getList(KEY_OPENINGS, Tag.TAG_INT);
        Vector4i<Boolean> vec = new Vector4i<>(false, false, false, false);
        if (wallTag.size() == 4) {
            int a = wallTag.getInt(0);
            int b = wallTag.getInt(1);
            int c = wallTag.getInt(2);
            int d = wallTag.getInt(3);
            vec = new Vector4i<>(a != 0, b != 0, c != 0, d != 0);
        }
        this.openings = vec;
        int orientation = tag.getInt("O");
        this.setOrientation(orientation == -1 ? Direction.NORTH : Direction.from2DDataValue(orientation));
    }

    public static MazePiece create(Vec3i origin, int x, int z) {
        return create(origin, x, 0, z);
    }

    public static MazePiece create(Vec3i origin, int x, int y, int z) {
        Vector4i<Boolean> vec = new Vector4i<>(false, false, false, false);
        Vec3i from = new Vec3i(origin.getX() + x * WIDTH, origin.getY() + y * HEIGHT, origin.getZ() + z * WIDTH);
        Vec3i to = new Vec3i(origin.getX() + (x + 1) * WIDTH - 1, origin.getY() + (y + 1) * HEIGHT, origin.getZ() + (z + 1) * WIDTH - 1);
        return new MazePiece(vec, Variant.NONE, Direction.NORTH, 0, BoundingBox.fromCorners(from, to));
    }

    public MazePiece withVariant(Variant variant) {
        this.variant = variant;
        return this;
    }

    public MazePiece withDirection(Direction direction) {
        setOrientation(direction);
        return this;
    }

    public MazePiece withTemplate(ResourceLocation template) {
        this.template = template;
        return this;
    }

    public MazePiece withOpenings(boolean north, boolean east, boolean south, boolean west) {
        return withOpenings(new Vector4i<>(north, east, south, west));
    }

    public MazePiece withOpenings(final Vector4i<Boolean> vec) {
        this.openings = vec;
        ImmutablePair<Variant, Direction> pair = OPENINGS_MAP.get(vec);
        if (pair != null) {
            this.variant = pair.getLeft();
            this.setOrientation(pair.getRight());
        }
        return this;
    }

    public MazePiece deadEndOrRoom(RandomSource random, float roomChance) {
        if (this.variant == Variant.DEAD_END && random.nextFloat() < roomChance) {
            return withVariant(Variant.ROOM);
        }
        return this;
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putString(KEY_VARIANT, this.variant.getSerializedName());
        if (this.template != null) {
            tag.putString(KEY_TEMPLATE, this.template.toString());
        }
        ListTag wallTag = new ListTag();
        wallTag.add(IntTag.valueOf(this.openings.a ? 1 : 0));
        wallTag.add(IntTag.valueOf(this.openings.b ? 1 : 0));
        wallTag.add(IntTag.valueOf(this.openings.c ? 1 : 0));
        wallTag.add(IntTag.valueOf(this.openings.d ? 1 : 0));
        tag.put(KEY_OPENINGS, wallTag);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator chunkGenerator, RandomSource random, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
        if (level.getServer() == null) {
            HellasBestiary.LOGGER.debug("[Maze] Failed to generate maze piece, server not found");
            return;
        }
        if (this.template == null) {
            HellasBestiary.LOGGER.debug("[Maze] No template defined for variant={} at {}. Did you forget to bake the piece?", variant, blockPos);
            return;
        }
        Optional<StructureTemplate> oTemplateStructure = level.getServer().getStructureManager().get(this.template);
        if (oTemplateStructure.isEmpty()) {
            HellasBestiary.LOGGER.debug("[Maze] Failed to create structure template from {}", this.template);
            return;
        }
        StructureTemplate structureTemplate = oTemplateStructure.get();
        Direction adjustedOrientation = Optional.ofNullable(getOrientation()).orElse(Direction.NORTH);
        int offsetX = 0;
        int offsetZ = 0;
        switch (adjustedOrientation) {
            case NORTH -> offsetX = -1;
            case SOUTH -> offsetZ = -1;
            case EAST -> {
                offsetX = -1;
                offsetZ = -1;
            }
            case WEST -> {
            }
            default -> {
            }
        }
        BlockPos origin = new BlockPos(getBoundingBox().minX() + offsetX + 1, getBoundingBox().minY(), getBoundingBox().minZ() + offsetZ + 1);
        BlockPos pivot = new BlockPos(structureTemplate.getSize().getX() / 2 - 1, 0, structureTemplate.getSize().getZ() / 2 - 1);
        StructurePlaceSettings placement = new StructurePlaceSettings()
                .setRotationPivot(pivot).setRotation(getRotation()).setMirror(getMirror()).setRandom(random)
                .setBoundingBox(getBoundingBox()).setFinalizeEntities(true).setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING)
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK)
                .addProcessor(PROTECTED_PROCESSOR)
                .addProcessor(AGE_PROCESSOR);
        structureTemplate.placeInWorld(level, origin, origin, placement, random, Block.UPDATE_CLIENTS);
    }

    public Vector4i<Boolean> getOpenings() {
        return openings;
    }

    public Variant getVariant() {
        return variant;
    }

    @Nullable
    public ResourceLocation getTemplate() {
        return template;
    }

    public MazePiece bake(RandomSource random) {
        final WeightedTemplateList templatePool = HellasBestiary.getMazePiece(variant.getTemplatePool());
        WeightedTemplate weightedTemplate = templatePool.sample(random);
        if (weightedTemplate != null) {
            this.template = weightedTemplate.getLocation();
        }
        return this;
    }

    @Override
    public void setOrientation(@Nullable Direction direction) {
        this.pieceDirection = direction;
        this.pieceMirror = Mirror.NONE;
        if (direction == null) {
            this.pieceRotation = Rotation.COUNTERCLOCKWISE_90;
        } else {
            switch (direction) {
                case SOUTH -> this.pieceRotation = Rotation.CLOCKWISE_90;
                case WEST -> this.pieceRotation = Rotation.CLOCKWISE_180;
                case EAST -> this.pieceRotation = Rotation.NONE;
                default -> this.pieceRotation = Rotation.COUNTERCLOCKWISE_90;
            }
        }
    }

    @Override
    public Direction getOrientation() {
        return pieceDirection;
    }

    @Override
    public Rotation getRotation() {
        return pieceRotation;
    }

    @Override
    public Mirror getMirror() {
        return pieceMirror;
    }

    public enum Variant implements StringRepresentable {
        NONE("none"),
        DEAD_END("dead_end"),
        ROOM("room"),
        CORNER("corner"),
        TWO_WAY("two_way"),
        THREE_WAY("three_way"),
        FOUR_WAY("four_way"),
        BOSS_ROOM("boss_corner"),
        BOSS_ROOM_ENTRANCE("boss_corner_entrance"),
        LOWER_ENTRANCE("lower_entrance"),
        UPPER_ENTRANCE("upper_entrance"),
        UPPER_STAIRWAY("upper_stairway"),
        STAIRWAY("stairway");

        public static final Map<String, Variant> NAME_MAP = Arrays.stream(values())
                .collect(Collectors.toUnmodifiableMap(Variant::getSerializedName, Function.identity()));

        private final String name;
        private final ResourceLocation templatePool;

        Variant(String name) {
            this.name = name;
            this.templatePool = ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, name);
        }

        public ResourceLocation getTemplatePool() {
            return templatePool;
        }

        public static Variant getByName(final String name) {
            return NAME_MAP.getOrDefault(name, NONE);
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}

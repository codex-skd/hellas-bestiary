package com.skd.hellasbestiary.worldgen.maze;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skd.hellasbestiary.HBRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import javax.annotation.Nullable;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class MazeStructure extends Structure {

    public static final int MAX_COUNT = (128 / MazePiece.WIDTH) - 2;

    public static final MapCodec<MazeStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            Codec.DOUBLE.optionalFieldOf("room_chance", 0.5D).forGetter(MazeStructure::getRoomChance),
            Codec.INT.optionalFieldOf("piece_count_x", MAX_COUNT).forGetter(MazeStructure::getPieceCountX),
            Codec.INT.optionalFieldOf("piece_count_z", MAX_COUNT).forGetter(MazeStructure::getPieceCountZ),
            Codec.DOUBLE.optionalFieldOf("random_connection_ratio", 0.0D).forGetter(MazeStructure::getRandomConnectionRatio)
    ).apply(instance, MazeStructure::new));

    private final double roomChance;
    private final int pieceCountX;
    private final int pieceCountZ;
    private final double randomConnectionRatio;

    public MazeStructure(Structure.StructureSettings settings, double roomChance, int pieceCountX, int pieceCountZ, double randomConnectionRatio) {
        super(settings);
        this.roomChance = roomChance;
        this.pieceCountX = pieceCountX;
        this.pieceCountZ = pieceCountZ;
        this.randomConnectionRatio = randomConnectionRatio;
        if (pieceCountX < 2 || pieceCountX > MAX_COUNT) {
            throw new IllegalArgumentException("Error parsing maze configuration: piece_count_x must be between 2 and " + MAX_COUNT + ", inclusive.");
        }
        if (pieceCountZ < 2 || pieceCountZ > MAX_COUNT) {
            throw new IllegalArgumentException("Error parsing maze configuration: piece_count_z must be between 2 and " + MAX_COUNT + ", inclusive.");
        }
    }

    public double getRoomChance() {
        return roomChance;
    }

    public int getPieceCountX() {
        return pieceCountX;
    }

    public int getPieceCountZ() {
        return pieceCountZ;
    }

    public double getRandomConnectionRatio() {
        return randomConnectionRatio;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
        context.random().nextDouble();
        ChunkPos chunkpos = context.chunkPos();
        BlockPos blockpos = new BlockPos(chunkpos.getMiddleBlockX(), 50, chunkpos.getMinBlockZ());
        StructurePiecesBuilder structurepiecesbuilder = new StructurePiecesBuilder();
        int offsetY = this.generatePiecesAndAdjust(structurepiecesbuilder, context);
        return Optional.of(new Structure.GenerationStub(blockpos.offset(0, offsetY, 0), Either.right(structurepiecesbuilder)));
    }

    @Override
    public StructureType<?> type() {
        return HBRegistry.StructureReg.MAZE_TYPE.get();
    }

    private int generatePiecesAndAdjust(StructurePiecesBuilder builder, Structure.GenerationContext context) {
        int offsetY = context.random().nextIntBetweenInclusive(0, 78) - 16;

        List<MazePiece> pieces = generateMaze(context.chunkPos().getBlockAt(0, 0, 0), offsetY, context);

        for (MazePiece piece : pieces) {
            builder.addPiece(piece);
        }

        builder.offsetPiecesVertically(offsetY);
        return offsetY;
    }

    public List<MazePiece> generateMaze(BlockPos origin, int offsetY, Structure.GenerationContext context) {
        RandomSource rand = context.random();

        List<MazePiece> mazeRooms = new ArrayList<>();
        MazePiece[][] tiles = new MazePiece[pieceCountX][pieceCountZ];
        boolean[][] visited = new boolean[pieceCountX][pieceCountZ];

        for (int i = 0; i < pieceCountX; i++) {
            for (int j = 0; j < pieceCountZ; j++) {
                tiles[i][j] = MazePiece.create(origin, i, j);
            }
        }

        int bX = pieceCountX / 2;
        int bY = pieceCountZ / 2;
        bX += rand.nextInt(bX / 2) - bX / 4;
        bY += rand.nextInt(bY / 2) - bY / 4;
        tiles[bX][bY - 1].withOpenings(false, false, true, false);
        tiles[bX][bY].withOpenings(false, true, true, false).withVariant(MazePiece.Variant.BOSS_ROOM_ENTRANCE).withDirection(Direction.WEST);
        tiles[bX + 1][bY].withOpenings(false, true, false, true).withVariant(MazePiece.Variant.BOSS_ROOM).withDirection(Direction.NORTH);
        tiles[bX][bY + 1].withOpenings(true, true, false, false).withVariant(MazePiece.Variant.BOSS_ROOM).withDirection(Direction.SOUTH);
        tiles[bX + 1][bY + 1].withOpenings(true, false, false, true).withVariant(MazePiece.Variant.BOSS_ROOM).withDirection(Direction.EAST);
        visited[bX][bY] = visited[bX + 1][bY] = visited[bX][bY + 1] = visited[bX + 1][bY + 1] = true;

        for (int i = 0, n = (int) Math.floor(pieceCountX * pieceCountZ * randomConnectionRatio); i < n; i++) {
            Point p1 = new Point(1 + rand.nextInt(pieceCountX - 2), 1 + rand.nextInt(pieceCountZ - 2));
            Point p2 = unvisited(p1, visited, pieceCountX, pieceCountZ, rand);
            if (p2 != null) {
                connect(p1, p2, tiles);
            }
        }

        depthFirst(new Point(bX, bY - 1), visited, tiles, pieceCountX, pieceCountZ, rand);

        final Point startW = new Point(0, pieceCountZ / 2 + rand.nextInt(pieceCountZ / 2) - pieceCountZ / 4);
        mazeRooms.addAll(entrance(context, origin, startW, offsetY, tiles[startW.x][startW.y], Direction.WEST));
        final Point startN = new Point(pieceCountX / 2 + rand.nextInt(pieceCountX / 2) - pieceCountX / 4, 0);
        mazeRooms.addAll(entrance(context, origin, startN, offsetY, tiles[startN.x][startN.y], Direction.NORTH));
        final Point startE = new Point(pieceCountX - 1, pieceCountZ / 2 + rand.nextInt(pieceCountZ / 2) - pieceCountZ / 4);
        mazeRooms.addAll(entrance(context, origin, startE, offsetY, tiles[startE.x][startE.y], Direction.EAST));
        final Point startS = new Point(pieceCountX / 2 + rand.nextInt(pieceCountX / 2) - pieceCountX / 4, pieceCountZ - 1);
        mazeRooms.addAll(entrance(context, origin, startS, offsetY, tiles[startS.x][startS.y], Direction.SOUTH));

        float roomProbability = (float) this.roomChance;
        for (int i = 0; i < pieceCountX; i++) {
            for (int j = 0; j < pieceCountZ; j++) {
                mazeRooms.add(tiles[i][j].deadEndOrRoom(rand, roomProbability).bake(rand));
            }
        }

        return mazeRooms;
    }

    private static Collection<MazePiece> entrance(final Structure.GenerationContext context, final BlockPos origin, final Point vertex, int offsetY, final MazePiece piece, final Direction direction) {
        List<MazePiece> pieces = new ArrayList<>();
        piece.withOpenings(piece.getOpenings().a || direction == Direction.NORTH,
                piece.getOpenings().b || direction == Direction.EAST,
                piece.getOpenings().c || direction == Direction.SOUTH,
                piece.getOpenings().d || direction == Direction.WEST);
        Direction dOpposite = direction.getOpposite();
        Point point = new Point(vertex.x + direction.getStepX(), vertex.y + direction.getStepZ());
        MazePiece lowerEntrance = MazePiece.create(origin, point.x, point.y)
                .withVariant(MazePiece.Variant.LOWER_ENTRANCE)
                .withDirection(dOpposite)
                .bake(context.random());
        pieces.add(lowerEntrance);
        BlockPos pos = lowerEntrance.getBoundingBox().getCenter();
        int height = context.chunkGenerator().getBaseHeight(pos.getX(), pos.getZ(), Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int count = (height - offsetY) / MazePiece.HEIGHT;
        for (int i = 1; i < count; i++) {
            MazePiece stairway = MazePiece.create(origin, point.x, i, point.y)
                    .withVariant(MazePiece.Variant.STAIRWAY)
                    .withDirection(dOpposite)
                    .bake(context.random());
            pieces.add(stairway);
        }
        MazePiece upperEntrance = MazePiece.create(origin, point.x, count, point.y)
                .withVariant(MazePiece.Variant.UPPER_ENTRANCE)
                .withDirection(dOpposite)
                .bake(context.random());
        pieces.add(upperEntrance);

        return pieces;
    }

    private static void depthFirst(final Point vertex, final boolean[][] visited, final MazePiece[][] tiles, final int pieceCountX, final int pieceCountZ, final RandomSource rand) {
        visited[vertex.x][vertex.y] = true;
        Point next = unvisited(vertex, visited, pieceCountX, pieceCountZ, rand);
        while (next != null) {
            connect(vertex, next, tiles);
            depthFirst(next, visited, tiles, pieceCountX, pieceCountZ, rand);
            next = unvisited(vertex, visited, pieceCountX, pieceCountZ, rand);
        }
    }

    @Nullable
    private static Point unvisited(final Point vertex, final boolean[][] visited, final int pieceCountX, final int pieceCountZ, final RandomSource rand) {
        List<Point> neighborList = new ArrayList<>();
        if (vertex.x < pieceCountX - 1) neighborList.add(new Point(vertex.x + 1, vertex.y));
        if (vertex.y < pieceCountZ - 1) neighborList.add(new Point(vertex.x, vertex.y + 1));
        if (vertex.x > 0) neighborList.add(new Point(vertex.x - 1, vertex.y));
        if (vertex.y > 0) neighborList.add(new Point(vertex.x, vertex.y - 1));
        if (!neighborList.isEmpty()) {
            shuffle(neighborList, rand);
            for (final Point p : neighborList) {
                if (!visited[p.x][p.y]) return p;
            }
        }
        return null;
    }

    private static void connect(final Point p1, final Point p2, final MazePiece[][] tiles) {
        MazePiece temp;
        if (p1.x == p2.x && p1.y > p2.y) {
            temp = tiles[p1.x][p1.y];
            temp.withOpenings(true, temp.getOpenings().b, temp.getOpenings().c, temp.getOpenings().d);
            temp = tiles[p2.x][p2.y];
            temp.withOpenings(temp.getOpenings().a, temp.getOpenings().b, true, temp.getOpenings().d);
        } else if (p1.x < p2.x && p1.y == p2.y) {
            temp = tiles[p1.x][p1.y];
            temp.withOpenings(temp.getOpenings().a, true, temp.getOpenings().c, temp.getOpenings().d);
            temp = tiles[p2.x][p2.y];
            temp.withOpenings(temp.getOpenings().a, temp.getOpenings().b, temp.getOpenings().c, true);
        } else if (p1.x == p2.x && p1.y < p2.y) {
            temp = tiles[p1.x][p1.y];
            temp.withOpenings(temp.getOpenings().a, temp.getOpenings().b, true, temp.getOpenings().d);
            temp = tiles[p2.x][p2.y];
            temp.withOpenings(true, temp.getOpenings().b, temp.getOpenings().c, temp.getOpenings().d);
        } else if (p1.x > p2.x && p1.y == p2.y) {
            temp = tiles[p1.x][p1.y];
            temp.withOpenings(temp.getOpenings().a, temp.getOpenings().b, temp.getOpenings().c, true);
            temp = tiles[p2.x][p2.y];
            temp.withOpenings(temp.getOpenings().a, true, temp.getOpenings().c, temp.getOpenings().d);
        }
    }

    private static void shuffle(List<?> list, RandomSource rnd) {
        int size = list.size();
        for (int i = size; i > 1; i--) {
            Collections.swap(list, i - 1, rnd.nextInt(i));
        }
    }
}

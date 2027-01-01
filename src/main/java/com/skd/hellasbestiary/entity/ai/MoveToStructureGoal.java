package com.skd.hellasbestiary.entity.ai;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Optional;

public class MoveToStructureGoal extends RandomStrollGoal {

    private static final int MIN_SEARCH_RADIUS_CHUNKS = 8;

    @Nullable
    protected final Holder<Structure> structure;
    protected final int rangeInSections;
    protected final int distanceXZ;
    protected final int distanceY;
    protected final RandomPosFactory randomPosFactory;
    @Nullable
    protected StructureStart structureStart;
    protected final int maxCooldown;
    protected int cooldown;

    public MoveToStructureGoal(final PathfinderMob mob, final double speedModifier, final int rangeInSections,
                               final int distanceXZ, final int distanceY, final ResourceLocation structureId,
                               final RandomPosFactory posFactory) {
        this(mob, speedModifier, rangeInSections, distanceXZ, distanceY, createHolder(mob.level().registryAccess(), structureId), posFactory);
    }

    public MoveToStructureGoal(final PathfinderMob mob, final double speedModifier, final int rangeInSections,
                               final int distanceXZ, final int distanceY, final Holder<Structure> structure,
                               final RandomPosFactory posFactory) {
        super(mob, speedModifier);
        this.structure = structure;
        this.rangeInSections = rangeInSections;
        this.distanceXZ = distanceXZ;
        this.distanceY = distanceY;
        this.randomPosFactory = posFactory;
        this.maxCooldown = 1200;
        this.structureStart = null;
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        this.cooldown = this.maxCooldown;
        if (!(this.mob.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        if (this.structure == null) {
            return false;
        }
        final BlockPos pos = this.mob.blockPosition();
        this.structureStart = this.findNearestLoadedStructure(serverLevel, pos);
        return this.structureStart != null
                && !isNearStructure(this.structureStart, pos, distanceXZ, distanceY);
    }

    @Nullable
    private StructureStart findNearestLoadedStructure(final ServerLevel serverLevel, final BlockPos pos) {
        // Only inspect already loaded chunks, since loading or generating chunks on the server thread can freeze ticks.
        final ChunkPos mobChunk = this.mob.chunkPosition();
        final int radius = Math.max(this.rangeInSections, MIN_SEARCH_RADIUS_CHUNKS);
        StructureStart nearestStart = null;
        double nearestDistanceSq = Double.MAX_VALUE;
        for (int chunkX = mobChunk.x - radius; chunkX <= mobChunk.x + radius; chunkX++) {
            for (int chunkZ = mobChunk.z - radius; chunkZ <= mobChunk.z + radius; chunkZ++) {
                final LevelChunk chunk = serverLevel.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) {
                    continue;
                }
                final StructureStart start = chunk.getStartForStructure(this.structure.value());
                if (start == null || !start.isValid()) {
                    continue;
                }
                final BlockPos center = start.getBoundingBox().getCenter();
                final double dx = (double) center.getX() - (double) pos.getX();
                final double dz = (double) center.getZ() - (double) pos.getZ();
                final double distanceSq = dx * dx + dz * dz;
                if (distanceSq < nearestDistanceSq) {
                    nearestDistanceSq = distanceSq;
                    nearestStart = start;
                }
            }
        }
        return nearestStart;
    }

    @Nullable
    @Override
    protected Vec3 getPosition() {
        if (this.structureStart == null) {
            return null;
        }
        final BlockPos center = this.structureStart.getBoundingBox().getCenter();
        final RandomSource random = this.mob.getRandom();
        final BlockPos target = center.offset(
                random.nextInt(distanceXZ * 2) - distanceXZ,
                random.nextInt(distanceY * 2) - distanceY,
                random.nextInt(distanceXZ * 2) - distanceXZ);
        final Vec3 pos = randomPosFactory.create(this.mob, target.getX(), target.getY(), target.getZ());
        final PathNavigation navigation = this.mob.getNavigation();
        if (pos != null && navigation.createPath(target.getX(), target.getY(), target.getZ(), 0) != null) {
            if (navigation instanceof WaterBoundPathNavigation) {
                return Vec3.atBottomCenterOf(target);
            }
            return pos;
        }
        return null;
    }

    protected static boolean isInStructure(final StructureStart start, final BlockPos pos) {
        return start.getBoundingBox().isInside(pos);
    }

    protected static boolean isNearStructure(final StructureStart start, final BlockPos pos, final int distanceXZ, final int distanceY) {
        final BlockPos center = start.getBoundingBox().getCenter();
        return Math.abs(pos.getX() - center.getX()) < distanceXZ && Math.abs(pos.getZ() - center.getZ()) < distanceXZ
                && Math.abs(pos.getY() - center.getY()) < distanceY;
    }

    @Nullable
    protected static Holder<Structure> createHolder(final net.minecraft.core.RegistryAccess access, final ResourceLocation structureId) {
        final ResourceKey<Structure> key = ResourceKey.create(Registries.STRUCTURE, structureId);
        final Optional<Holder.Reference<Structure>> holder = access.lookupOrThrow(Registries.STRUCTURE).get(key);
        if (holder.isEmpty()) {
            HellasBestiary.LOGGER.warn("Missing structure '{}' - goal will be disabled", structureId);
            return null;
        }
        return holder.get();
    }

    @FunctionalInterface
    public interface RandomPosFactory {
        @Nullable
        Vec3 create(final PathfinderMob mob, final int x, final int y, final int z);
    }
}

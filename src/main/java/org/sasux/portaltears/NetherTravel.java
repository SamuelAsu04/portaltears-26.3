package org.sasux.portaltears;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

// Shared Overworld <-> Nether travel: equivalent coordinates (like a nether portal), no portal created,
// landing on the nearest safe spot.
@EventBusSubscriber(modid = PortalTears.MODID)
public final class NetherTravel {
    public static final String NO_SAFE_SPOT = "portaltears.travel.no_safe_spot";

    // How many blocks around the target column we search for a safe place to land
    private static final int SEARCH_RADIUS = 16;

    // Entities waiting to travel at the end of the current server tick, with what to run if they arrive
    private static final Map<Entity, Runnable> PENDING = new LinkedHashMap<>();

    private NetherTravel() {
    }

    // Overworld <-> Nether. Any other dimension (the End) has no destination.
    public static @Nullable ResourceKey<Level> destinationOf(Level level) {
        if (level.dimension() == Level.OVERWORLD) {
            return Level.NETHER;
        }
        if (level.dimension() == Level.NETHER) {
            return Level.OVERWORLD;
        }
        return null;
    }

    public static Optional<TeleportTransition> findDestination(Entity entity) {
        if (!(entity.level() instanceof ServerLevel level) || !entity.canUsePortal(true)) {
            return Optional.empty();
        }
        ResourceKey<Level> destination = destinationOf(level);
        ServerLevel target = destination == null ? null : level.getServer().getLevel(destination);
        if (target == null) {
            return Optional.empty();
        }

        // Same coordinate scaling as a nether portal: /8 going to the Nether, x8 coming back
        double scale = DimensionType.getTeleportationScale(level.dimensionType(), target.dimensionType());
        BlockPos approximate = target.getWorldBorder().clampToBounds(entity.getX() * scale, entity.getY(), entity.getZ() * scale);

        return findSafePosition(target, approximate).map(pos -> new TeleportTransition(
                target, Vec3.atBottomCenterOf(pos), Vec3.ZERO, entity.getYRot(), entity.getXRot(), TeleportTransition.PLAY_PORTAL_SOUND));
    }

    // Sends the entity to the other dimension right now. Returns false if it didn't travel.
    public static boolean travel(Entity entity) {
        Optional<TeleportTransition> trip = findDestination(entity);
        if (trip.isEmpty()) {
            if (entity instanceof ServerPlayer player && destinationOf(player.level()) != null) {
                player.sendOverlayMessage(Component.translatable(NO_SAFE_SPOT));
            }
            // Same cooldown as after using a portal, so things that send entities on contact
            // (like the crying obsidian sulfur cube) don't retry the search every tick
            entity.setPortalCooldown();
            return false;
        }
        spawnPortalParticles(entity);
        Entity arrived = entity.teleport(trip.get());
        if (arrived != null) {
            arrived.resetFallDistance();
            spawnPortalParticles(arrived);
        }
        return true;
    }

    // A burst of nether portal particles around the entity, visible to every nearby player
    public static void spawnPortalParticles(Entity entity) {
        if (entity.level() instanceof ServerLevel level) {
            double halfWidth = entity.getBbWidth() / 2;
            level.sendParticles(ParticleTypes.PORTAL, entity.getX(), entity.getY(0.5), entity.getZ(),
                    64, halfWidth, entity.getBbHeight() / 2, halfWidth, 0.5);
        }
    }

    // Potion effects are applied while Minecraft is looping over entities or their effects, and changing dimension
    // there removes the entity mid-loop. So effects only schedule the trip, and it happens at the end of the tick.
    public static void schedule(Entity entity) {
        schedule(entity, () -> {});
    }

    // Same, running onArrival only if the entity really reaches the other dimension.
    // Scheduling the same entity again in the same tick is ignored.
    public static void schedule(Entity entity, Runnable onArrival) {
        PENDING.putIfAbsent(entity, onArrival);
    }

    @SubscribeEvent
    static void onServerTick(ServerTickEvent.Post event) {
        if (PENDING.isEmpty()) {
            return;
        }
        List<Map.Entry<Entity, Runnable>> batch = List.copyOf(PENDING.entrySet());
        PENDING.clear();
        for (Map.Entry<Entity, Runnable> pending : batch) {
            if (pending.getKey().isAlive() && travel(pending.getKey())) {
                pending.getValue().run();
            }
        }
    }

    // Searches outward in rings around the approximate position for a spot an entity can stand on
    private static Optional<BlockPos> findSafePosition(ServerLevel level, BlockPos approximate) {
        for (int radius = 0; radius <= SEARCH_RADIUS; radius++) {
            BlockPos best = null;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    // Only visit the outer edge of the ring; inner columns were checked already
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                        continue;
                    }
                    BlockPos column = approximate.offset(dx, 0, dz);
                    if (!level.getWorldBorder().isWithinBounds(column)) {
                        continue;
                    }
                    BlockPos candidate = findInColumn(level, column);
                    if (candidate != null && (best == null
                            || Math.abs(candidate.getY() - approximate.getY()) < Math.abs(best.getY() - approximate.getY()))) {
                        best = candidate;
                    }
                }
            }
            if (best != null) {
                return Optional.of(best);
            }
        }
        return Optional.empty();
    }

    private static @Nullable BlockPos findInColumn(ServerLevel level, BlockPos column) {
        if (!level.dimensionType().hasCeiling()) {
            // Open sky (Overworld): land on the surface.
            // Read the heightmap from the chunk itself: Level.getHeight returns the world bottom for unloaded chunks,
            // and getChunk loads (or generates) the chunk first.
            int surfaceY = level.getChunk(column).getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column.getX() & 15, column.getZ() & 15) + 1;
            BlockPos surface = new BlockPos(column.getX(), surfaceY, column.getZ());
            return isSafe(level, surface) ? surface : null;
        }

        // Dimension with a roof (Nether): pick the safe spot closest to the height we came from,
        // staying below the bedrock ceiling
        int minY = level.getMinY() + 1;
        int maxY = level.getMinY() + level.dimensionType().logicalHeight() - 8;
        BlockPos best = null;
        BlockPos.MutableBlockPos pos = column.mutable();
        for (int y = minY; y <= maxY; y++) {
            pos.setY(y);
            if (isSafe(level, pos) && (best == null || Math.abs(y - column.getY()) < Math.abs(best.getY() - column.getY()))) {
                best = pos.immutable();
            }
        }
        return best;
    }

    // Two passable, non-dangerous blocks for the body, and solid ground (or water) underneath
    private static boolean isSafe(ServerLevel level, BlockPos feet) {
        BlockPos below = feet.below();
        BlockState ground = level.getBlockState(below);
        boolean standable = ground.isFaceSturdy(level, below, Direction.UP) && !ground.is(Blocks.MAGMA_BLOCK)
                || ground.getFluidState().is(FluidTags.WATER);
        return standable && isPassable(level, feet) && isPassable(level, feet.above());
    }

    private static boolean isPassable(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getCollisionShape(level, pos).isEmpty()
                && !state.getFluidState().is(FluidTags.LAVA)
                && !state.is(BlockTags.FIRE);
    }
}

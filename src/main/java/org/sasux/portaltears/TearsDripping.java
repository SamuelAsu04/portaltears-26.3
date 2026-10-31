package org.sasux.portaltears;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SpeleothemThickness;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

// Crying obsidian on top of the block a pointed dripstone hangs from drips its tears into a cauldron below.
// Each drip fills a whole cauldron (like lava) and dries the crying obsidian up into normal obsidian.
// Called from PointedDripstoneBlockMixin on every random tick of a pointed dripstone.
public final class TearsDripping {
    // A block gets a random tick on average every 4096 / randomTickSpeed (3 by default) game ticks.
    // One drip should take 2 Minecraft days (2 x 24000 ticks) on average, so each random tick has this chance:
    private static final float DRIP_CHANCE = 4096.0F / (3 * 2 * 24000);
    // Same limits as vanilla dripping: stalactite length and distance from the tip to the cauldron
    private static final int MAX_SEARCH = 11;
    // Chance per animation tick of showing a drop at the tip, same as vanilla water and lava drips
    private static final float PARTICLE_CHANCE = 0.12F;

    private TearsDripping() {
    }

    public static void onDripstoneRandomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Cheap check first: most random ticks do nothing
        if (random.nextFloat() >= DRIP_CHANCE) {
            return;
        }
        // Only the top block of a stalactite (pointing down) does the work. Like water, lava or mud in vanilla,
        // the crying obsidian sits on top of the block the stalactite hangs from.
        BlockPos supportPos = pos.above();
        BlockPos sourcePos = supportPos.above();
        if (state.getValue(SpeleothemBlock.TIP_DIRECTION) != Direction.DOWN
                || level.getBlockState(supportPos).is(Blocks.POINTED_DRIPSTONE)
                || !level.getBlockState(sourcePos).is(Blocks.CRYING_OBSIDIAN)) {
            return;
        }

        BlockPos tip = findTip(level, pos);
        BlockPos cauldronPos = findCauldronBelow(level, tip);
        if (cauldronPos == null) {
            return;
        }

        // The crying obsidian dries up...
        level.setBlockAndUpdate(sourcePos, Blocks.OBSIDIAN.defaultBlockState());
        level.gameEvent(GameEvent.BLOCK_CHANGE, sourcePos, GameEvent.Context.of(Blocks.OBSIDIAN.defaultBlockState()));
        // Same sound as a respawn anchor (also made of crying obsidian) running out of charges
        level.playSound(null, sourcePos, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.BLOCKS, 1.0F, 1.0F);

        // ...and the cauldron fills up with tears
        BlockState filled = PortalTears.TEARS_CAULDRON.get().defaultBlockState();
        level.setBlockAndUpdate(cauldronPos, filled);
        level.gameEvent(GameEvent.BLOCK_CHANGE, cauldronPos, GameEvent.Context.of(filled));
        // Vanilla "drip into cauldron" sound
        level.levelEvent(1504, tip, 0);

        // Players nearby get the "Crying All Night" advancement
        ModAdvancements.awardNearby(level, cauldronPos, ModAdvancements.CRYING_ALL_NIGHT);
    }

    // Called from PointedDripstoneBlockMixin on every animation tick (client only). A stalactite fed by crying obsidian
    // shows purple crying obsidian tears at its tip instead of the default water drops.
    // Returns true when it handled the particles, so the vanilla ones are skipped.
    public static boolean animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        // Only the free-hanging tip shows drops
        if (state.getValue(SpeleothemBlock.TIP_DIRECTION) != Direction.DOWN || state.getValue(SpeleothemBlock.THICKNESS) != SpeleothemThickness.TIP) {
            return false;
        }
        // Climb the stalactite to the block it hangs from, and look for crying obsidian on top of that
        BlockPos support = pos.above();
        for (int i = 0; i < MAX_SEARCH && level.getBlockState(support).is(Blocks.POINTED_DRIPSTONE); i++) {
            support = support.above();
        }
        if (!level.getBlockState(support.above()).is(Blocks.CRYING_OBSIDIAN)) {
            return false;
        }

        if (random.nextFloat() < PARTICLE_CHANCE) {
            // Same spot as vanilla drops: centre of the tip, just below its lowest pixel
            Vec3 offset = state.getOffset(pos);
            level.addParticle(ParticleTypes.DRIPPING_OBSIDIAN_TEAR, pos.getX() + 0.5 + offset.x, pos.getY() + 0.25, pos.getZ() + 0.5 + offset.z, 0.0, 0.0, 0.0);
        }
        return true;
    }

    // Follows the stalactite down to its last block
    private static BlockPos findTip(ServerLevel level, BlockPos start) {
        BlockPos tip = start;
        for (int i = 1; i < MAX_SEARCH; i++) {
            BlockState below = level.getBlockState(tip.below());
            if (!below.is(Blocks.POINTED_DRIPSTONE) || below.getValue(SpeleothemBlock.TIP_DIRECTION) != Direction.DOWN) {
                break;
            }
            tip = tip.below();
        }
        return tip;
    }

    // First non-air block under the tip, if it's an empty cauldron
    private static @Nullable BlockPos findCauldronBelow(ServerLevel level, BlockPos tip) {
        BlockPos pos = tip.below();
        for (int i = 0; i < MAX_SEARCH && level.getBlockState(pos).isAir(); i++) {
            pos = pos.below();
        }
        return level.getBlockState(pos).is(Blocks.CAULDRON) ? pos : null;
    }
}

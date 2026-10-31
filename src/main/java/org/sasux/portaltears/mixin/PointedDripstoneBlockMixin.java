package org.sasux.portaltears.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.sasux.portaltears.TearsDripping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Vanilla dripstone only drips fluids (water, lava). This adds calls to our own logic at the start of
// PointedDripstoneBlock.randomTick (the actual dripping) and animateTick (the drop particles),
// so it can also drip crying obsidian tears.
@Mixin(PointedDripstoneBlock.class)
public abstract class PointedDripstoneBlockMixin {
    @Inject(method = "randomTick", at = @At("HEAD"))
    private void portaltears$dripTears(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        TearsDripping.onDripstoneRandomTick(state, level, pos, random);
    }

    // cancellable: when we show purple tears, ci.cancel() skips the vanilla water drops
    @Inject(method = "animateTick", at = @At("HEAD"), cancellable = true)
    private void portaltears$tearParticles(BlockState state, Level level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (TearsDripping.animateTick(state, level, pos, random)) {
            ci.cancel();
        }
    }
}

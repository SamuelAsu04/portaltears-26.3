package org.sasux.portaltears;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;

// A dispenser with glass bottles facing a tears cauldron fills one with a Tears Potion and empties the cauldron.
// Facing anything else, glass bottles keep their vanilla behaviour (water, honey...).
public final class TearsDispenserBehavior {
    private TearsDispenserBehavior() {
    }

    // Must run after vanilla registered its own behaviours, so it's called from common setup
    static void register() {
        DispenseItemBehavior vanilla = DispenserBlock.DISPENSER_REGISTRY.get(Items.GLASS_BOTTLE);
        DispenseItemBehavior tears = new OptionalDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack dispensed) {
                ServerLevel level = source.level();
                BlockPos target = targetOf(source);
                this.setSuccess(true);
                level.setBlockAndUpdate(target, Blocks.CAULDRON.defaultBlockState());
                level.playSound(null, target, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PICKUP, target);
                // Uses up one bottle and puts the potion in the dispenser (or drops it if there's no room)
                return this.consumeWithRemainder(source, dispensed, PotionContents.createItemStack(Items.POTION, ModPotions.TEARS));
            }
        };

        DispenserBlock.registerBehavior(Items.GLASS_BOTTLE, (source, dispensed) ->
                source.level().getBlockState(targetOf(source)).is(PortalTears.TEARS_CAULDRON.get())
                        ? tears.dispense(source, dispensed)
                        : vanilla.dispense(source, dispensed));
    }

    private static BlockPos targetOf(BlockSource source) {
        return source.pos().relative(source.state().getValue(DispenserBlock.FACING));
    }
}

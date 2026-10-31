package org.sasux.portaltears;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// Cauldron full of crying obsidian tears. Like the lava cauldron it has no levels: a single drip from a
// pointed dripstone under crying obsidian fills it. A glass bottle takes it all as one Tears Potion
// (see TearsCauldronInteractions).
public class TearsCauldronBlock extends AbstractCauldronBlock {
    // What happens when a player uses an item on this cauldron
    public static final CauldronInteraction.Dispatcher INTERACTIONS = new CauldronInteraction.Dispatcher();

    private static final VoxelShape FILLED_SHAPE = Shapes.or(AbstractCauldronBlock.SHAPE, Block.column(12.0, 4.0, 15.0));

    // Soft glow: dimmer than crying obsidian (10) or a torch (14)
    public static final int LIGHT_LEVEL = 7;

    public TearsCauldronBlock(Properties properties) {
        super(properties, INTERACTIONS);
    }

    @Override
    public boolean isFull(BlockState state) {
        return true;
    }

    @Override
    protected double getContentHeight(BlockState state) {
        return 0.9375;
    }

    @Override
    protected VoxelShape getEntityInsideCollisionShape(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return FILLED_SHAPE;
    }

    // Comparators read a full cauldron, like the lava cauldron
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return 3;
    }

    // Now and then, a quieter and deeper version of the nether portal hum. Runs only on the client.
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(100) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS,
                    0.25F, random.nextFloat() * 0.2F + 0.6F, false);
        }
    }

    // Picking the block in creative gives a normal cauldron, like the water and lava cauldrons
    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(Items.CAULDRON);
    }
}

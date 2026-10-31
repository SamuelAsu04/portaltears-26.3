package org.sasux.portaltears;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(PortalTears.MODID)
public class PortalTears {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "portaltears";
    // Create a Deferred Register to hold Blocks which will all be registered under the "portaltears" namespace
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);

    // Cauldron filled with crying obsidian tears, with the id "portaltears:tears_cauldron". It has no item of its own,
    // like the water cauldron: it only exists when tears drip into a normal cauldron.
    public static final DeferredBlock<TearsCauldronBlock> TEARS_CAULDRON = BLOCKS.registerBlock(
            "tears_cauldron", TearsCauldronBlock::new, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).lightLevel(state -> TearsCauldronBlock.LIGHT_LEVEL));

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus and pass them in automatically.
    public PortalTears(IEventBus modEventBus) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modEventBus);
        // Register the Tears effect and potion
        ModPotions.register(modEventBus);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // The dispenser registry isn't thread-safe and setup runs in parallel, so do it on the main thread
        event.enqueueWork(TearsDispenserBehavior::register);
    }
}

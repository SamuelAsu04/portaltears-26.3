package org.sasux.portaltears;

import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCauldronInteractionEvent;

// Item interactions of the tears cauldron
@EventBusSubscriber(modid = PortalTears.MODID)
public class TearsCauldronInteractions {
    private static final Identifier ID = Identifier.fromNamespaceAndPath(PortalTears.MODID, "tears");

    // Makes our interaction table known to Minecraft, and adds the vanilla bucket interactions
    // (pouring water, lava or powder snow replaces the tears)
    @SubscribeEvent
    static void registerDispatcher(RegisterCauldronInteractionEvent.Dispatcher event) {
        event.register(ID, TearsCauldronBlock.INTERACTIONS);
        CauldronInteractions.addDefaultInteractions(TearsCauldronBlock.INTERACTIONS);
    }

    // A glass bottle on the tears cauldron empties it into a single Tears Potion
    @SubscribeEvent
    static void registerInteractions(RegisterCauldronInteractionEvent.Interaction event) {
        event.register(ID, Items.GLASS_BOTTLE, (state, level, pos, player, hand, itemInHand) -> {
            if (!level.isClientSide()) {
                Item usedItem = itemInHand.getItem();
                player.setItemInHand(hand, ItemUtils.createFilledResult(itemInHand, player, PotionContents.createItemStack(Items.POTION, ModPotions.TEARS)));
                player.awardStat(Stats.USE_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(usedItem));
                level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
            }
            return InteractionResult.SUCCESS;
        });
    }
}

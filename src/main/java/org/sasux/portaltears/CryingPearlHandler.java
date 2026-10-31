package org.sasux.portaltears;

import java.util.Optional;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

// An ender pearl that lands on crying obsidian sends its owner to the Nether (or back to the Overworld),
// arriving at the equivalent coordinates without creating a portal.
@EventBusSubscriber(modid = PortalTears.MODID)
public class CryingPearlHandler {
    @SubscribeEvent
    static void onProjectileImpact(ProjectileImpactEvent event) {
        // The event fires on both sides; teleporting only makes sense on the server
        if (!(event.getProjectile() instanceof ThrownEnderpearl pearl)
                || !(pearl.level() instanceof ServerLevel level)
                || !(event.getRayTraceResult() instanceof BlockHitResult hit)
                || !level.getBlockState(hit.getBlockPos()).is(Blocks.CRYING_OBSIDIAN)
                || !(pearl.getOwner() instanceof ServerPlayer player)) {
            return;
        }

        // In the End (or any other dimension) the pearl behaves normally
        if (NetherTravel.destinationOf(level) == null) {
            return;
        }

        Optional<TeleportTransition> trip = NetherTravel.findDestination(player);
        if (trip.isEmpty()) {
            // Nowhere safe to land: let the pearl act like a normal one
            player.sendOverlayMessage(Component.translatable(NetherTravel.NO_SAFE_SPOT));
            return;
        }

        // Stop the vanilla teleport: cancelling the event skips the impact, discarding the pearl stops it hitting later
        event.setCanceled(true);
        pearl.discard();

        NetherTravel.spawnPortalParticles(player);
        ServerPlayer arrived = player.teleport(trip.get());
        if (arrived != null) {
            arrived.resetFallDistance();
            NetherTravel.spawnPortalParticles(arrived);
            if (arrived.level().dimension() == Level.NETHER) {
                ModAdvancements.award(arrived, ModAdvancements.CRYING_PEARL);
            }
        }
    }
}

package org.sasux.portaltears;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

// A sulfur cube carrying crying obsidian that slams hard into mobs sends them to the Nether
// (or back to the Overworld). Players are never sent.
@EventBusSubscriber(modid = PortalTears.MODID)
public class TearsSulfurCubeHandler {
    // Minimum speed in any direction, in blocks per tick (0.8 = 16 blocks per second). A piston pushing a slime
    // block launches entities at exactly 1.0, so a slime launcher keeps the cube fast enough for a few blocks,
    // while a normal hit (about 0.4) doesn't trigger it.
    public static final double MIN_SPEED = 0.8;

    @SubscribeEvent
    static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof SulfurCube cube)
                || !(cube.level() instanceof ServerLevel level)
                || !cube.getItemBySlot(EquipmentSlot.BODY).is(Items.CRYING_OBSIDIAN)) {
            return;
        }

        // A few nether portal particles around the cube
        if (cube.tickCount % 5 == 0) {
            double halfWidth = cube.getBbWidth() / 2;
            level.sendParticles(ParticleTypes.PORTAL, cube.getX(), cube.getY(0.5), cube.getZ(), 3, halfWidth, cube.getBbHeight() / 2, halfWidth, 0.3);
        }

        // In the End there's nowhere to send them, and a cube that isn't moving fast enough doesn't send anyone
        if (NetherTravel.destinationOf(level) == null || cube.getDeltaMovement().lengthSqr() < MIN_SPEED * MIN_SPEED) {
            return;
        }

        for (Mob mob : level.getEntitiesOfClass(Mob.class, cube.getBoundingBox().inflate(0.1), mob -> canSend(cube, mob))) {
            // Players near the cube get the "Portal Cube" advancement once the mob has really travelled
            NetherTravel.schedule(mob, () -> ModAdvancements.awardNearby(level, cube.blockPosition(), ModAdvancements.PORTAL_CUBE));
        }
    }

    private static boolean canSend(SulfurCube cube, Mob mob) {
        // Mobs that just travelled (or failed to find a safe spot) wait out the portal cooldown
        if (mob == cube || !mob.isAlive() || mob.isOnPortalCooldown() || mob.is(TearsMobEffect.IMMUNE)) {
            return false;
        }
        // Other sulfur cubes only travel when they carry no block
        return !(mob instanceof SulfurCube other) || other.getItemBySlot(EquipmentSlot.BODY).isEmpty();
    }
}

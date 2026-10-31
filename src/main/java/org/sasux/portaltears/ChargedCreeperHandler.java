package org.sasux.portaltears;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ExplosionEvent;

// When a charged creeper explodes next to an active nether portal, each obsidian block in the blast area
// has a chance to turn into crying obsidian.
@EventBusSubscriber(modid = PortalTears.MODID)
public class ChargedCreeperHandler {
    private static final float CONVERSION_CHANCE = 0.5F;

    @SubscribeEvent
    static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        ServerExplosion explosion = event.getExplosion();
        if (!(explosion.getDirectSourceEntity() instanceof Creeper creeper) || !creeper.isPowered()) {
            return;
        }
        // KEEP means the explosion doesn't touch blocks (e.g. the mobGriefing gamerule is off)
        if (explosion.getBlockInteraction() == Explosion.BlockInteraction.KEEP) {
            return;
        }

        // Obsidian resists explosions, so it never appears in getAffectedBlocks(): scan the blast sphere ourselves
        ServerLevel level = explosion.level();
        Vec3 center = explosion.center();
        float radius = explosion.radius();
        BlockPos min = BlockPos.containing(center.subtract(radius, radius, radius));
        BlockPos max = BlockPos.containing(center.add(radius, radius, radius));

        List<BlockPos> obsidian = new ArrayList<>();
        boolean portalNearby = false;
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (pos.distToCenterSqr(center) > radius * radius) {
                continue;
            }
            if (level.getBlockState(pos).is(Blocks.OBSIDIAN)) {
                obsidian.add(pos.immutable());
            } else if (level.getBlockState(pos).is(Blocks.NETHER_PORTAL)) {
                portalNearby = true;
            }
        }
        if (!portalNearby) {
            return;
        }

        boolean converted = false;
        for (BlockPos pos : obsidian) {
            if (level.getRandom().nextFloat() < CONVERSION_CHANCE) {
                level.setBlockAndUpdate(pos, Blocks.CRYING_OBSIDIAN.defaultBlockState());
                converted = true;
            }
        }
        if (converted) {
            ModAdvancements.awardNearby(level, BlockPos.containing(center), ModAdvancements.ELECTRIC_TEARS);
        }
    }
}

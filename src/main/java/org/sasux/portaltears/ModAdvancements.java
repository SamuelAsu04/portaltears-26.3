package org.sasux.portaltears;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

// Advancements that use the "minecraft:impossible" trigger: they never complete on their own,
// the mod's code grants them when the mechanic happens. Defined in data/portaltears/advancement/.
public final class ModAdvancements {
    public static final Identifier CRYING_PEARL = Identifier.fromNamespaceAndPath(PortalTears.MODID, "crying_pearl");
    public static final Identifier CRYING_ALL_NIGHT = Identifier.fromNamespaceAndPath(PortalTears.MODID, "crying_all_night");
    public static final Identifier ELECTRIC_TEARS = Identifier.fromNamespaceAndPath(PortalTears.MODID, "electric_tears");
    public static final Identifier PORTAL_CUBE = Identifier.fromNamespaceAndPath(PortalTears.MODID, "portal_cube");

    // Players within this distance of where something happens get the advancement (for things no player does directly)
    private static final double NEARBY_DISTANCE = 16;

    private ModAdvancements() {
    }

    public static void award(ServerPlayer player, Identifier id) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(id);
        if (advancement != null) {
            // "requirement" is the criterion name in the advancement's JSON
            player.getAdvancements().award(advancement, "requirement");
        }
    }

    public static void awardNearby(ServerLevel level, BlockPos pos, Identifier id) {
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(Vec3.atCenterOf(pos)) <= NEARBY_DISTANCE * NEARBY_DISTANCE) {
                award(player, id);
            }
        }
    }
}

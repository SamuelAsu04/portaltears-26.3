package org.sasux.portaltears;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

// Lingering Tears Potion clouds show nether portal particles instead of the usual colored swirls.
@EventBusSubscriber(modid = PortalTears.MODID)
public class TearsCloudHandler {
    @SubscribeEvent
    static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof AreaEffectCloud cloud)) {
            return;
        }
        PotionContents contents = cloud.get(DataComponents.POTION_CONTENTS);
        if (contents != null && contents.is(ModPotions.TEARS)) {
            // The particle is synced to clients, so setting it on the server is enough
            cloud.setCustomParticle(ParticleTypes.PORTAL);
        }
    }
}

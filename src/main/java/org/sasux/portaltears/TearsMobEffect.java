package org.sasux.portaltears;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.InstantaneousMobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

// Instant effect of the Tears Potion: sends whoever receives it to the Nether (or back to the Overworld).
public class TearsMobEffect extends InstantaneousMobEffect {
    // Purple of the tears dripping from crying obsidian (same color as the vanilla particle)
    public static final int COLOR = 0x8308E3;

    // Entity types the effect ignores, listed in data/portaltears/tags/entity_type/immune_to_tears.json
    public static final TagKey<EntityType<?>> IMMUNE = TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(PortalTears.MODID, "immune_to_tears"));

    public TearsMobEffect() {
        super(MobEffectCategory.NEUTRAL, COLOR);
    }

    // Drinking, splash potions and lingering clouds apply instant effects through this method
    @Override
    public void applyInstantaneousEffect(ServerLevel level, @Nullable Entity source, @Nullable Entity owner, LivingEntity mob, int amplification, double scale) {
        if (!mob.is(IMMUNE)) {
            NetherTravel.schedule(mob);
        }
    }

    // Tipped arrows add the effect to the target instead, which then ticks once
    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity mob, int amplification) {
        if (!mob.is(IMMUNE)) {
            NetherTravel.schedule(mob);
        }
        // Returning false removes the effect, so the entity doesn't carry it to the other dimension
        return false;
    }
}

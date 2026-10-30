package org.sasux.portaltears;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// Registers the Tears effect and the Tears Potion. Registering the potion is enough for Minecraft to create
// the drinkable, splash and lingering versions, the tipped arrow, and to list them in the creative tabs.
public class ModPotions {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, PortalTears.MODID);
    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, PortalTears.MODID);

    // Effect with the id "portaltears:tears"
    public static final DeferredHolder<MobEffect, TearsMobEffect> TEARS_EFFECT = MOB_EFFECTS.register("tears", TearsMobEffect::new);

    // Potion with the id "portaltears:tears". The name "tears" builds its translation keys, e.g. "item.minecraft.potion.effect.tears"
    public static final DeferredHolder<Potion, Potion> TEARS = POTIONS.register("tears", () -> new Potion("tears", new MobEffectInstance(TEARS_EFFECT, 1)));

    static void register(IEventBus modEventBus) {
        MOB_EFFECTS.register(modEventBus);
        POTIONS.register(modEventBus);
    }
}

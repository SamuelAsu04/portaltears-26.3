package org.sasux.portaltears.compat.jei;

import java.util.List;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import org.sasux.portaltears.ModPotions;
import org.sasux.portaltears.PortalTears;

// JEI finds this class through the @JeiPlugin annotation. It's only loaded when JEI is installed,
// so the mod still works without it (JEI is a compileOnly dependency).
// The Tears Potion can't be brewed, so JEI shows no recipe for it: these info pages explain how to get it.
@JeiPlugin
public class PortalTearsJeiPlugin implements IModPlugin {
    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(PortalTears.MODID, "jei_plugin");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<ItemStack> tearsPotions = List.of(
                PotionContents.createItemStack(Items.POTION, ModPotions.TEARS),
                PotionContents.createItemStack(Items.SPLASH_POTION, ModPotions.TEARS),
                PotionContents.createItemStack(Items.LINGERING_POTION, ModPotions.TEARS),
                PotionContents.createItemStack(Items.TIPPED_ARROW, ModPotions.TEARS));
        registration.addItemStackInfo(tearsPotions,
                Component.translatable("jei.portaltears.tears_potion.obtain"),
                Component.translatable("jei.portaltears.tears_potion.effect"));

        registration.addItemStackInfo(new ItemStack(Items.CRYING_OBSIDIAN),
                Component.translatable("jei.portaltears.crying_obsidian.pearl"),
                Component.translatable("jei.portaltears.crying_obsidian.creeper"),
                Component.translatable("jei.portaltears.crying_obsidian.drip"),
                Component.translatable("jei.portaltears.crying_obsidian.cube"));
    }
}

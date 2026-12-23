package com.example.venomspear;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ToolMaterial;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class VenomSpearMod implements ModInitializer {
    public static final String MOD_ID = "venomspear";

    @Override
    public void onInitialize() {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "venom_spear"));

        // Same stats as the vanilla diamond spear
        Item spear = Registry.register(Registries.ITEM, key, new VenomSpearItem(
                new Item.Settings().registryKey(key).spear(ToolMaterial.DIAMOND,
                        1.05F, 1.075F, 0.5F, 3.0F, 7.5F, 6.5F, 5.1F, 10.0F, 4.6F)));

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> entries.add(spear));
        ServerTickEvents.END_SERVER_TICK.register(DashTracker::tick);
    }
}

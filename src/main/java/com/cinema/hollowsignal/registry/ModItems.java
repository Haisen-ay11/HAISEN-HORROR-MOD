package com.cinema.hollowsignal.registry;

import com.cinema.hollowsignal.HollowSignalMod;
import com.cinema.hollowsignal.item.SignalDetectorItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class ModItems {
    public static final RegistryKey<Item> DETECTOR_KEY = RegistryKey.of(
        RegistryKeys.ITEM, Identifier.of(HollowSignalMod.MOD_ID, "signal_detector")
    );
    public static final RegistryKey<Item> TAPE_KEY = RegistryKey.of(
        RegistryKeys.ITEM, Identifier.of(HollowSignalMod.MOD_ID, "corrupted_tape")
    );
    public static final RegistryKey<Item> WATCHER_EGG_KEY = RegistryKey.of(
        RegistryKeys.ITEM, Identifier.of(HollowSignalMod.MOD_ID, "watcher_spawn_egg")
    );

    public static final Item SIGNAL_DETECTOR = Registry.register(
        Registries.ITEM, DETECTOR_KEY,
        new SignalDetectorItem(new Item.Settings().registryKey(DETECTOR_KEY).maxCount(1))
    );

    public static final Item CORRUPTED_TAPE = Registry.register(
        Registries.ITEM, TAPE_KEY,
        new Item(new Item.Settings().registryKey(TAPE_KEY).maxCount(1))
    );

    public static final Item WATCHER_SPAWN_EGG = Registry.register(
        Registries.ITEM, WATCHER_EGG_KEY,
        new SpawnEggItem(new Item.Settings().registryKey(WATCHER_EGG_KEY).spawnEgg(ModEntities.THE_WATCHER))
    );

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(SIGNAL_DETECTOR);
            entries.add(CORRUPTED_TAPE);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> {
            entries.add(WATCHER_SPAWN_EGG);
        });
    }
}

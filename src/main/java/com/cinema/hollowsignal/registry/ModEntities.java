package com.cinema.hollowsignal.registry;

import com.cinema.hollowsignal.HollowSignalMod;
import com.cinema.hollowsignal.entity.WatcherEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final RegistryKey<EntityType<?>> WATCHER_KEY = RegistryKey.of(
        RegistryKeys.ENTITY_TYPE,
        Identifier.of(HollowSignalMod.MOD_ID, "watcher")
    );

    public static final EntityType<WatcherEntity> THE_WATCHER = Registry.register(
        Registries.ENTITY_TYPE,
        WATCHER_KEY,
        EntityType.Builder.create(WatcherEntity::new, SpawnGroup.MONSTER)
            .dimensions(0.75f, 2.85f)
            .maxTrackingRange(96)
            .build(WATCHER_KEY)
    );

    public static void register() {}
}

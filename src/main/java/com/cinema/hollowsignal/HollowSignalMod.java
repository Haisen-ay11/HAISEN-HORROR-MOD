package com.cinema.hollowsignal;

import com.cinema.hollowsignal.command.DirectorCommands;
import com.cinema.hollowsignal.registry.ModEntities;
import com.cinema.hollowsignal.registry.ModItems;
import com.cinema.hollowsignal.registry.ModSounds;
import com.cinema.hollowsignal.story.StoryDirector;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HollowSignalMod implements ModInitializer {
    public static final String MOD_ID = "hollowsignal";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("[The Hollow Signal] Initializing Cinematic Horror Engine for 1.21.11...");

        ModSounds.register();
        ModEntities.register();
        ModItems.register();

        FabricDefaultAttributeRegistry.register(
            ModEntities.THE_WATCHER,
            com.cinema.hollowsignal.entity.WatcherEntity.createWatcherAttributes()
        );

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            DirectorCommands.register(dispatcher);
        });

        ServerTickEvents.END_SERVER_TICK.register(StoryDirector::tickServer);
    }
}

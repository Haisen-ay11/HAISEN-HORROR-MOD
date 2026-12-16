package com.cinema.hollowsignal;

import com.cinema.hollowsignal.client.WatcherEntityModel;
import com.cinema.hollowsignal.client.WatcherEntityRenderer;
import com.cinema.hollowsignal.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class HollowSignalClient implements ClientModInitializer {
    public static final EntityModelLayer WATCHER_LAYER =
        new EntityModelLayer(Identifier.of(HollowSignalMod.MOD_ID, "watcher"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(WATCHER_LAYER, WatcherEntityModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.THE_WATCHER, WatcherEntityRenderer::new);
    }
}

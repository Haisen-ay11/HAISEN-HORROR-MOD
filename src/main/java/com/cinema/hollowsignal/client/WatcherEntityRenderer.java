package com.cinema.hollowsignal.client;

import com.cinema.hollowsignal.HollowSignalClient;
import com.cinema.hollowsignal.HollowSignalMod;
import com.cinema.hollowsignal.entity.WatcherEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.Identifier;

public class WatcherEntityRenderer extends MobEntityRenderer<WatcherEntity, WatcherEntityRenderer.WatcherRenderState, WatcherEntityModel> {
    private static final Identifier TEXTURE = Identifier.of(HollowSignalMod.MOD_ID, "textures/entity/watcher.png");

    public WatcherEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new WatcherEntityModel(context.getPart(HollowSignalClient.WATCHER_LAYER)), 0.45f);
    }

    @Override
    public WatcherRenderState createRenderState() {
        return new WatcherRenderState();
    }

    @Override
    public void updateRenderState(WatcherEntity entity, WatcherRenderState state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
        state.animState = entity.getAnimState();
    }

    @Override
    public Identifier getTexture(WatcherRenderState state) {
        return TEXTURE;
    }

    public static class WatcherRenderState extends LivingEntityRenderState {
        public int animState = 0;
    }
}

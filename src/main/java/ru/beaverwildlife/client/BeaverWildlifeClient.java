package ru.beaverwildlife.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import ru.beaverwildlife.BeaverWildlife;
import ru.beaverwildlife.client.model.BeaverModel;

public final class BeaverWildlifeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(
                BeaverFallbackRenderer.LAYER,
                BeaverModel::createBodyLayer
        );
        EntityRenderers.register(
                BuiltInClientRegistries.ENTITY_RENDERER,
                BeaverWildlife.BEAVER,
                BeaverFallbackRenderer::new
        );
    }
}

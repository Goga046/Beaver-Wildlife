package ru.beaverwildlife.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import ru.beaverwildlife.BeaverWildlife;

public final class BeaverWildlifeClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        EntityRenderers.register(
                BuiltInClientRegistries.ENTITY_RENDERER,
                BeaverWildlife.BEAVER,
                BeaverFallbackRenderer::new
        );
    }
}

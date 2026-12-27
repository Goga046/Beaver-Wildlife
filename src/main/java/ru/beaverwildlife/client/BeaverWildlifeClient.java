package ru.beaverwildlife.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import ru.beaverwildlife.BeaverWildlife;

public final class BeaverWildlifeClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        // Vanilla-style pig renderer is used as a safe fallback until the dedicated beaver model is baked.
        EntityRendererRegistry.register(BeaverWildlife.BEAVER, BeaverFallbackRenderer::new);
    }
}

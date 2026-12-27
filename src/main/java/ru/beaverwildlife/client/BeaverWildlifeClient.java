package ru.beaverwildlife.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInClientRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import ru.beaverwildlife.BeaverWildlife;
import ru.beaverwildlife.entity.BeaverEntity;

public final class BeaverWildlifeClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        Registry.register(
                BuiltInClientRegistries.ENTITY_RENDERER,
                BuiltInRegistries.ENTITY_TYPE.getKey(BeaverWildlife.BEAVER),
                (EntityRendererProvider<BeaverEntity>) BeaverFallbackRenderer::new
        );
    }
}

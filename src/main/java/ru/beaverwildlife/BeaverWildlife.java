package ru.beaverwildlife;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.beaverwildlife.entity.BeaverEntity;

public final class BeaverWildlife implements ModInitializer {
    public static final String MOD_ID = "beaverwildlife";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final ResourceKey<EntityType<?>> BEAVER_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, id("beaver"));
    public static final EntityType<BeaverEntity> BEAVER = Registry.register(BuiltInRegistries.ENTITY_TYPE,
            BEAVER_KEY, FabricEntityType.Builder.createMob(BeaverEntity::new, MobCategory.CREATURE,
                    builder -> builder.spawnPlacement(SpawnPlacementTypes.ON_GROUND,
                            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            (type, level, reason, pos, random) -> BeaverEntity.canSpawnNearWater(level, pos)))
                    .sized(0.75F, 0.8F).clientTrackingRange(8).build(BEAVER_KEY));

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(BEAVER, BeaverEntity.createAttributes());
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.CREATURE, BEAVER, 16, 2, 5);
        LOGGER.info("Beaver Wildlife 1.0.0 initialized");
    }
}

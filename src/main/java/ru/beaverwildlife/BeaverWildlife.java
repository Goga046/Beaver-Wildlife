package ru.beaverwildlife;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.beaverwildlife.entity.BeaverEntity;

public final class BeaverWildlife implements ModInitializer {
    public static final String MOD_ID = "beaverwildlife";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final ResourceKey<Block> BEAVER_DAM_KEY =
            ResourceKey.create(Registries.BLOCK, id("beaver_dam"));
    private static final ResourceKey<Item> BEAVER_DAM_ITEM_KEY =
            ResourceKey.create(Registries.ITEM, id("beaver_dam"));

    public static final Block BEAVER_DAM = Registry.register(BuiltInRegistries.BLOCK,
            BEAVER_DAM_KEY, new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_PLANKS)
                    .setId(BEAVER_DAM_KEY)));
    public static final Item BEAVER_DAM_ITEM = Registry.register(BuiltInRegistries.ITEM,
            BEAVER_DAM_ITEM_KEY, new BlockItem(BEAVER_DAM, new Item.Properties().setId(BEAVER_DAM_ITEM_KEY)));

    private static final ResourceKey<EntityType<?>> BEAVER_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, id("beaver"));
    public static final EntityType<BeaverEntity> BEAVER = Registry.register(BuiltInRegistries.ENTITY_TYPE,
            BEAVER_KEY, EntityType.Builder.of(BeaverEntity::new, MobCategory.CREATURE)
                    .sized(0.75F, 0.8F).clientTrackingRange(8).build(BEAVER_KEY));

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(BEAVER, BeaverEntity.createAttributes());
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.CREATURE, BEAVER, 8, 1, 3);
        LOGGER.info("Beaver Wildlife 1.0.0 initialized");
    }
}

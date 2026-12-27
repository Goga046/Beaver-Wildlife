package ru.beaverwildlife;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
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
    public static final Block BEAVER_DAM = Registry.register(BuiltInRegistries.BLOCK,
            id("beaver_dam"), new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_PLANKS)));
    public static final Item BEAVER_DAM_ITEM = Registry.register(BuiltInRegistries.ITEM,
            id("beaver_dam"), new BlockItem(BEAVER_DAM, new Item.Properties()));
    public static final EntityType<BeaverEntity> BEAVER = Registry.register(BuiltInRegistries.ENTITY_TYPE,
            id("beaver"), EntityType.Builder.of(BeaverEntity::new, MobCategory.CREATURE)
                    .sized(0.9F, 0.8F).clientTrackingRange(8).build("beaverwildlife:beaver"));

    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(MOD_ID, path); }

    @Override public void onInitialize() {
        FabricDefaultAttributeRegistry.register(BEAVER, BeaverEntity.createAttributes());
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.CREATURE, BEAVER, 8, 1, 3);
        LOGGER.info("Beaver Wildlife 1.0.0 initialized");
    }
}

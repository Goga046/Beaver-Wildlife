package ru.beaverwildlife.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.client.renderer.entity.state.PigRenderState;
import net.minecraft.client.model.PigModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.resources.ResourceLocation;
import ru.beaverwildlife.entity.BeaverEntity;

/** Temporary renderer placeholder. Replace with BeaverModel after validating 26.4.1 renderer mappings. */
public final class BeaverFallbackRenderer extends MobRenderer<BeaverEntity, PigRenderState, PigModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/pig/pig.png");
    public BeaverFallbackRenderer(EntityRendererProvider.Context context) {
        super(context, new PigModel(context.bakeLayer(ModelLayers.PIG)), 0.45F);
    }
    @Override public PigRenderState createRenderState() { return new PigRenderState(); }
    @Override public ResourceLocation getTextureLocation(PigRenderState state) { return TEXTURE; }
}

package ru.beaverwildlife.client;

import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import ru.beaverwildlife.entity.BeaverEntity;

/**
 * Temporary quadruped placeholder. A dedicated beaver model and texture will replace this.
 */
public final class BeaverFallbackRenderer extends MobRenderer<BeaverEntity, LivingEntityRenderState, PigModel> {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/pig/pig.png");

    public BeaverFallbackRenderer(EntityRendererProvider.Context context) {
        super(context, new PigModel(context.bakeLayer(ModelLayers.PIG)), 0.45F);
    }

    @Override public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override public Identifier getTextureLocation(LivingEntityRenderState state) {
        return TEXTURE;
    }
}

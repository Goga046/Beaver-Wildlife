package ru.beaverwildlife.client;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import ru.beaverwildlife.BeaverWildlife;
import ru.beaverwildlife.client.model.BeaverModel;
import ru.beaverwildlife.entity.BeaverEntity;

public final class BeaverFallbackRenderer extends MobRenderer<BeaverEntity, LivingEntityRenderState, BeaverModel> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(BeaverWildlife.id("beaver"), "main");
    private static final Identifier TEXTURE = BeaverWildlife.id("textures/entity/beaver.png");

    public BeaverFallbackRenderer(EntityRendererProvider.Context context) {
        super(context, new BeaverModel(context.bakeLayer(LAYER)), 0.45F);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return TEXTURE;
    }
}

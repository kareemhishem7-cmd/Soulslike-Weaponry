package net.soulsweaponry.client.renderer.entity.projectile;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.client.model.entity.projectile.GhostGlaiveModel;
import net.soulsweaponry.entity.projectile.noclip.GhostGlaiveEntity;

public class GhostGlaiveRenderer extends GeoProjectileRenderer<GhostGlaiveEntity> {

    public GhostGlaiveRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GhostGlaiveModel());
    }

    @Override
    public RenderType getRenderType(GhostGlaiveEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(texture);
    }
}

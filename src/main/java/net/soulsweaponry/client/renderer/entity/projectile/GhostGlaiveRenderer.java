package net.soulsweaponry.client.renderer.entity.projectile;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.client.model.entity.projectile.GhostGlaiveModel;
import net.soulsweaponry.entity.projectile.noclip.GhostGlaiveEntity;

public class GhostGlaiveRenderer extends GeoProjectileRenderer<GhostGlaiveEntity> {

    public GhostGlaiveRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GhostGlaiveModel());
    }

    @Override
    public RenderType getRenderType(EntityRenderState renderState, Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }
}

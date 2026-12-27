package net.soulsweaponry.client.renderer.entity.projectile;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.soulsweaponry.client.model.entity.projectile.CometSpearModel;
import net.soulsweaponry.entity.projectile.CometSpearEntity;

public class CometSpearRenderer extends GeoProjectileRenderer<CometSpearEntity> {

    public CometSpearRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new CometSpearModel());
    }
}

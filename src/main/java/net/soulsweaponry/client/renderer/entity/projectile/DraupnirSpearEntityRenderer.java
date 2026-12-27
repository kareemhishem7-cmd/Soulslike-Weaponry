package net.soulsweaponry.client.renderer.entity.projectile;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.soulsweaponry.client.model.entity.projectile.DraupnirSpearEntityModel;
import net.soulsweaponry.entity.projectile.DraupnirSpearEntity;

public class DraupnirSpearEntityRenderer extends GeoProjectileRenderer<DraupnirSpearEntity> {

    public DraupnirSpearEntityRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DraupnirSpearEntityModel());
    }
}

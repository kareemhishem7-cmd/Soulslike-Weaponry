package net.soulsweaponry.client.renderer.entity.projectile;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.soulsweaponry.client.model.entity.projectile.NightSkullModel;
import net.soulsweaponry.entity.projectile.NightSkull;

public class NightSkullRenderer extends GeoProjectileRenderer<NightSkull> {

    public NightSkullRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new NightSkullModel());
    }
}

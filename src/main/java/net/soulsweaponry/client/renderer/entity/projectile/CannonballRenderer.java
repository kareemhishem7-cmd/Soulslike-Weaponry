package net.soulsweaponry.client.renderer.entity.projectile;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.soulsweaponry.client.model.entity.projectile.CannonballModel;
import net.soulsweaponry.entity.projectile.Cannonball;

public class CannonballRenderer extends BulletRenderer<Cannonball> {

    public CannonballRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new CannonballModel());
    }
}

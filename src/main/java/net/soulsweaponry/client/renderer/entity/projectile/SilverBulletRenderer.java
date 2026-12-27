package net.soulsweaponry.client.renderer.entity.projectile;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.soulsweaponry.client.model.entity.projectile.SilverBulletModel;
import net.soulsweaponry.entity.projectile.SilverBulletEntity;

public class SilverBulletRenderer extends BulletRenderer<SilverBulletEntity> {

    public SilverBulletRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new SilverBulletModel());
    }
}

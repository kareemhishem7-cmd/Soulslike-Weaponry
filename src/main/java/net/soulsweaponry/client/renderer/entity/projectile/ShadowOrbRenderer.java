package net.soulsweaponry.client.renderer.entity.projectile;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.soulsweaponry.client.model.entity.projectile.ShadowOrbModel;
import net.soulsweaponry.entity.projectile.ShadowOrb;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ShadowOrbRenderer extends GeoEntityRenderer<ShadowOrb> {

    public ShadowOrbRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ShadowOrbModel());
    }
}

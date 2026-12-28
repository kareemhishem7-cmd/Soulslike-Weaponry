package net.soulsweaponry.client.renderer.entity.projectile;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.soulsweaponry.client.model.entity.projectile.ShadowOrbModel;
import net.soulsweaponry.entity.projectile.ShadowOrb;
import com.geckolib.renderer.GeoEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class ShadowOrbRenderer extends GeoEntityRenderer<ShadowOrb, EntityRenderState> {

    public ShadowOrbRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ShadowOrbModel());
    }
}

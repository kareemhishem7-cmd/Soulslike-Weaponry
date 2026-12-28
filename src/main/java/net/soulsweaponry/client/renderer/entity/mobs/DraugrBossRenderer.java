package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.soulsweaponry.client.model.entity.mobs.DraugrBossModel;
import net.soulsweaponry.entity.mobs.DraugrBoss;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class DraugrBossRenderer extends GeoEntityRenderer<DraugrBoss, EntityRenderState> {

    public DraugrBossRenderer(Context ctx) {
        super(ctx, new DraugrBossModel());
        this.shadowRadius = 0.7F;
    }
    
    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0f;
    }
}

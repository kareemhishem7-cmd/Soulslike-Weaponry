package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.soulsweaponry.client.model.entity.mobs.WitheredDemonModel;
import net.soulsweaponry.entity.mobs.WitheredDemon;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class WitheredDemonRenderer extends GeoEntityRenderer<WitheredDemon, EntityRenderState> {

    public WitheredDemonRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new WitheredDemonModel());
        this.shadowRadius = 0.7F;
    }
    
    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0f;
    }
}

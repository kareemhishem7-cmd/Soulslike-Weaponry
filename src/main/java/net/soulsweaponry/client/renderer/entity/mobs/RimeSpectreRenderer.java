package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.client.model.entity.mobs.RimeSpectreModel;
import net.soulsweaponry.entity.mobs.RimeSpectre;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class RimeSpectreRenderer extends GeoEntityRenderer<RimeSpectre, EntityRenderState> {

    public RimeSpectreRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new RimeSpectreModel());
        this.shadowRadius = 0.7F;
    }
    
    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0f;
    }

    @Override
    public RenderType getRenderType(RimeSpectre animatable, Identifier texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(this.getTextureLocation(animatable));
    }
}

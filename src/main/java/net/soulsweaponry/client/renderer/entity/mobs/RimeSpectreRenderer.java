package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.client.model.entity.mobs.RimeSpectreModel;
import net.soulsweaponry.entity.mobs.RimeSpectre;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class RimeSpectreRenderer extends GeoEntityRenderer<RimeSpectre> {

    public RimeSpectreRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new RimeSpectreModel());
        this.shadowRadius = 0.7F;
    }
    
    @Override
    protected float getDeathMaxRotation(RimeSpectre entityLivingBaseIn) {
        return 0f;
    }

    @Override
    public RenderType getRenderType(RimeSpectre animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(this.getTextureLocation(animatable));
    }
}

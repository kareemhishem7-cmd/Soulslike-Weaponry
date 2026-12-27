package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.client.model.entity.mobs.WarmthEntityModel;
import net.soulsweaponry.entity.mobs.WarmthEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class WarmthEntityRenderer extends GeoEntityRenderer<WarmthEntity> {

    public WarmthEntityRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new WarmthEntityModel());
        this.shadowRadius = 0.7F;
    }

    @Override
    public RenderType getRenderType(WarmthEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(this.getTextureLocation(animatable));
    }
}

package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.client.model.entity.mobs.WarmthEntityModel;
import net.soulsweaponry.entity.mobs.WarmthEntity;
import com.geckolib.renderer.GeoEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class WarmthEntityRenderer extends GeoEntityRenderer<WarmthEntity, EntityRenderState> {

    public WarmthEntityRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new WarmthEntityModel());
        this.shadowRadius = 0.7F;
    }

    @Override
    public RenderType getRenderType(WarmthEntity animatable, Identifier texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(this.getTextureLocation(animatable));
    }
}

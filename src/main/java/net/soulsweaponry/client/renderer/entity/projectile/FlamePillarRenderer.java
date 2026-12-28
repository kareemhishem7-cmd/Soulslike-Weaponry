package net.soulsweaponry.client.renderer.entity.projectile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.client.model.entity.projectile.FlamePillarModel;
import net.soulsweaponry.entity.projectile.noclip.FlamePillar;

public class FlamePillarRenderer extends GeoEntityRenderer<FlamePillar, EntityRenderState> {

    private static final DataTicket<Float> SCALE = DataTicket.create("soulsweapons_flame_pillar_scale", Float.class);

    public FlamePillarRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new FlamePillarModel());
    }

    @Override
    public void addRenderData(FlamePillar animatable, Void relatedObject, EntityRenderState renderState, float partialTick) {
        super.addRenderData(animatable, relatedObject, renderState, partialTick);
        renderState.addGeckolibData(SCALE, animatable.getRadius() / 1.85f);
    }

    @Override
    public RenderType getRenderType(EntityRenderState renderState, Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }

    @Override
    public void scaleModelForRender(RenderPassInfo<EntityRenderState> renderPassInfo, float widthScale, float heightScale) {
        float size = renderPassInfo.getOrDefaultGeckolibData(SCALE, 1f);
        renderPassInfo.poseStack().scale(size, size, size);
        super.scaleModelForRender(renderPassInfo, widthScale, heightScale);
    }
    @Override
    protected int getBlockLightLevel(FlamePillar entity, net.minecraft.core.BlockPos pos) {
        return 15;
    }
}

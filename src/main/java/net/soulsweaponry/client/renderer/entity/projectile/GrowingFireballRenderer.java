package net.soulsweaponry.client.renderer.entity.projectile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.client.model.entity.projectile.GrowingFireballModel;
import net.soulsweaponry.entity.projectile.GrowingFireball;

public class GrowingFireballRenderer extends GeoEntityRenderer<GrowingFireball, EntityRenderState> {

    private static final DataTicket<Float> SCALE = DataTicket.create("soulsweapons_growing_fireball_scale", Float.class);

    public GrowingFireballRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GrowingFireballModel());
    }

    @Override
    public void addRenderData(GrowingFireball animatable, Void relatedObject, EntityRenderState renderState, float partialTick) {
        super.addRenderData(animatable, relatedObject, renderState, partialTick);
        renderState.addGeckolibData(SCALE, animatable.getRadius());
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
    }}

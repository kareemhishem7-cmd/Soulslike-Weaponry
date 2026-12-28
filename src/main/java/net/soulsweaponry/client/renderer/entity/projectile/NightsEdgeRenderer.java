package net.soulsweaponry.client.renderer.entity.projectile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.soulsweaponry.client.model.entity.projectile.NightsEdgeModel;
import net.soulsweaponry.entity.projectile.noclip.NightsEdge;

public class NightsEdgeRenderer extends GeoEntityRenderer<NightsEdge, EntityRenderState> {

    private static final DataTicket<Float> ENTITY_YROT = DataTicket.create("soulsweapons_nights_edge_yrot", Float.class);

    public NightsEdgeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new NightsEdgeModel());
    }

    @Override
    public void addRenderData(NightsEdge animatable, Void relatedObject, EntityRenderState renderState, float partialTick) {
        super.addRenderData(animatable, relatedObject, renderState, partialTick);
        renderState.addGeckolibData(ENTITY_YROT, animatable.getYRot());
    }

    @Override
    public void scaleModelForRender(RenderPassInfo<EntityRenderState> renderPassInfo, float widthScale, float heightScale) {
        renderPassInfo.poseStack().scale(3f, 3f, 3f);
        super.scaleModelForRender(renderPassInfo, widthScale, heightScale);
    }

    @Override
    protected void applyRotations(RenderPassInfo<EntityRenderState> renderPassInfo, PoseStack poseStack, float nativeScale) {
        super.applyRotations(renderPassInfo, poseStack, nativeScale);
        float yRot = renderPassInfo.getOrDefaultGeckolibData(ENTITY_YROT, 0f);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0f - yRot));
    }
}

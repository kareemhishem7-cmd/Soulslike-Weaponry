package net.soulsweaponry.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.client.model.entity.projectile.HolyMoonlightPillarModel;
import net.soulsweaponry.entity.projectile.noclip.HolyMoonlightPillar;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class HolyMoonlightPillarRenderer extends GeoEntityRenderer<HolyMoonlightPillar, EntityRenderState> {

    public HolyMoonlightPillarRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new HolyMoonlightPillarModel());
    }

    @Override
    public RenderType getRenderType(HolyMoonlightPillar animatable, Identifier texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(texture);
    }

    @Override
    protected int getBlockLight(HolyMoonlightPillar entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void scaleModelForRender(float widthScale, float heightScale, PoseStack poseStack, HolyMoonlightPillar animatable, BakedGeoModel model, boolean isReRender, float partialTick, int packedLight, int packedOverlay) {
        if (animatable != null) {
            float size = animatable.getRadius() / 1.85f;
            poseStack.scale(size, size, size);
        }
        super.scaleModelForRender(widthScale, heightScale, poseStack, animatable, model, isReRender, partialTick, packedLight, packedOverlay);
    }
}
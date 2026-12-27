package net.soulsweaponry.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.client.model.entity.projectile.FlamePillarModel;
import net.soulsweaponry.entity.projectile.noclip.FlamePillar;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class FlamePillarRenderer extends GeoEntityRenderer<FlamePillar> {

    public FlamePillarRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new FlamePillarModel());
    }

    @Override
    public RenderType getRenderType(FlamePillar animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(texture);
    }

    @Override
    protected int getBlockLight(FlamePillar entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void scaleModelForRender(float widthScale, float heightScale, PoseStack poseStack, FlamePillar animatable, BakedGeoModel model, boolean isReRender, float partialTick, int packedLight, int packedOverlay) {
        if (animatable != null) {
            float size = animatable.getRadius() / 1.85f;
            poseStack.scale(size, size, size);
        }
        super.scaleModelForRender(widthScale, heightScale, poseStack, animatable, model, isReRender, partialTick, packedLight, packedOverlay);
    }
}
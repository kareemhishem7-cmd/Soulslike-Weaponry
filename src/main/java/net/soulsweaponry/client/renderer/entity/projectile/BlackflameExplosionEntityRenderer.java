package net.soulsweaponry.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.client.model.entity.projectile.BlackflameExplosionEntityModel;
import net.soulsweaponry.entity.projectile.noclip.BlackflameExplosionEntity;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class BlackflameExplosionEntityRenderer extends GeoEntityRenderer<BlackflameExplosionEntity, EntityRenderState> {

    public BlackflameExplosionEntityRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new BlackflameExplosionEntityModel());
    }

    @Override
    public RenderType getRenderType(BlackflameExplosionEntity animatable, Identifier texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(texture);
    }

    @Override
    protected int getBlockLight(BlackflameExplosionEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void scaleModelForRender(float widthScale, float heightScale, PoseStack poseStack, BlackflameExplosionEntity animatable, BakedGeoModel model, boolean isReRender, float partialTick, int packedLight, int packedOverlay) {
        if (animatable != null) {
            float size = animatable.getRadius() / 1.85f;
            poseStack.scale(size, size, size);
        }
        super.scaleModelForRender(widthScale, heightScale, poseStack, animatable, model, isReRender, partialTick, packedLight, packedOverlay);
    }
}
package net.soulsweaponry.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.client.model.entity.projectile.MoonveilWaveModel;
import net.soulsweaponry.entity.projectile.noclip.MoonveilWave;
import software.bernie.geckolib.cache.object.BakedGeoModel;

public class MoonveilWaveRenderer extends GeoProjectileRenderer<MoonveilWave> {

    public MoonveilWaveRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new MoonveilWaveModel());
    }

    @Override
    public RenderType getRenderType(MoonveilWave animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(this.getTextureLocation(animatable));
    }

    @Override
    protected void applyRotations(MoonveilWave animatable, PoseStack matrixStack, float ageInTicks, float rotationYaw, float partialTick, float nativeScale) {
        super.applyRotations(animatable, matrixStack, ageInTicks, rotationYaw, partialTick, nativeScale);
        matrixStack.mulPose(Axis.XP.rotationDegrees(animatable.getModelRotationX()));
    }

    @Override
    public void scaleModelForRender(float widthScale, float heightScale, PoseStack poseStack, MoonveilWave animatable, BakedGeoModel model, boolean isReRender, float partialTick, int packedLight, int packedOverlay) {
        float width = Math.max(animatable.getBoundingBoxWidth() - 0.35f * animatable.getBoundingBoxWidth(), 1f);
        float height = 1.5f;
        poseStack.scale(width, height, width);
        poseStack.translate(0, animatable.getModelTranslationY(), 0);
        super.scaleModelForRender(widthScale, heightScale, poseStack, animatable, model, isReRender, partialTick, packedLight, packedOverlay);
    }

    @Override
    protected int getBlockLight(MoonveilWave entity, BlockPos pos) {
        return 15;
    }
}

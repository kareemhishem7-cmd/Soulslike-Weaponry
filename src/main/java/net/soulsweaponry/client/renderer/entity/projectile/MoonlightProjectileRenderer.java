package net.soulsweaponry.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.entity.projectile.MoonlightProjectile;
import software.bernie.geckolib.model.GeoModel;

public class MoonlightProjectileRenderer extends GeoProjectileRenderer<MoonlightProjectile> {

    public MoonlightProjectileRenderer(EntityRendererProvider.Context renderManager, GeoModel<MoonlightProjectile> model) {
        super(renderManager, model);
    }

    @Override
    protected void applyRotations(MoonlightProjectile animatable, PoseStack matrixStack, float ageInTicks, float rotationYaw, float partialTick, float nativeScale) {
        super.applyRotations(animatable, matrixStack, ageInTicks, rotationYaw, partialTick, nativeScale);
        matrixStack.mulPose(Axis.XP.rotationDegrees(animatable.getModelRotation()));
    }

    @Override
    public RenderType getRenderType(MoonlightProjectile animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(this.getTextureLocation(animatable));
    }
}

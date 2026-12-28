package net.soulsweaponry.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class GeoProjectileRenderer<T extends AbstractArrow & GeoEntity> extends GeoEntityRenderer<T, EntityRenderState> {

    public GeoProjectileRenderer(EntityRendererProvider.Context renderManager, GeoModel<T> model) {
        super(renderManager, model);
    }

    @Override
    protected void applyRotations(T animatable, PoseStack matrixStack, float ageInTicks, float rotationYaw, float partialTick, float nativeScale) {
        super.applyRotations(animatable, matrixStack, ageInTicks, rotationYaw, partialTick, nativeScale);
        if (animatable != null) {
            matrixStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(rotationYaw, animatable.yRotO, animatable.getYRot()) + 90.0F));
            matrixStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(rotationYaw, animatable.xRotO, animatable.getXRot())));
            float s = (float)animatable.shakeTime - rotationYaw;
            if (s > 0.0F) {
                float t = -Mth.sin(s * 3.0F) * s;
                matrixStack.mulPose(Axis.ZP.rotationDegrees(t));
            }
        }
    }
}

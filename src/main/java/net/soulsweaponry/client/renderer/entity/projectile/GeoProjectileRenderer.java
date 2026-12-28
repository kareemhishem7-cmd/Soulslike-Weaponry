package net.soulsweaponry.client.renderer.entity.projectile;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;

public class GeoProjectileRenderer<T extends AbstractArrow & GeoEntity> extends GeoEntityRenderer<T, EntityRenderState> {

    public static final DataTicket<Float> PROJ_YAW = DataTicket.create("soulsweapons_proj_yaw", Float.class);
    public static final DataTicket<Float> PROJ_PITCH = DataTicket.create("soulsweapons_proj_pitch", Float.class);
    public static final DataTicket<Float> PROJ_SHAKE = DataTicket.create("soulsweapons_proj_shake", Float.class);

    public GeoProjectileRenderer(EntityRendererProvider.Context renderManager, GeoModel<T> model) {
        super(renderManager, model);
    }

    @Override
    public void addRenderData(T animatable, Void relatedObject, EntityRenderState renderState, float partialTick) {
        super.addRenderData(animatable, relatedObject, renderState, partialTick);
        renderState.addGeckolibData(PROJ_YAW, Mth.lerp(partialTick, animatable.yRotO, animatable.getYRot()));
        renderState.addGeckolibData(PROJ_PITCH, Mth.lerp(partialTick, animatable.xRotO, animatable.getXRot()));
        renderState.addGeckolibData(PROJ_SHAKE, (float) animatable.shakeTime - partialTick);
    }

    @Override
    protected void applyRotations(RenderPassInfo<EntityRenderState> renderPassInfo, PoseStack matrixStack, float nativeScale) {
        super.applyRotations(renderPassInfo, matrixStack, nativeScale);
        float yaw = renderPassInfo.getOrDefaultGeckolibData(PROJ_YAW, 0f);
        float pitch = renderPassInfo.getOrDefaultGeckolibData(PROJ_PITCH, 0f);
        float shake = renderPassInfo.getOrDefaultGeckolibData(PROJ_SHAKE, 0f);
        matrixStack.mulPose(Axis.YP.rotationDegrees(yaw + 90.0F));
        matrixStack.mulPose(Axis.ZP.rotationDegrees(pitch));
        if (shake > 0.0F) {
            float t = -Mth.sin(shake * 3.0F) * shake;
            matrixStack.mulPose(Axis.ZP.rotationDegrees(t));
        }
    }
}

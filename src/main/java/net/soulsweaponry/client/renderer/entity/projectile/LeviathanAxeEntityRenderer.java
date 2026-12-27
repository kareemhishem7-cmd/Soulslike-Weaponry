package net.soulsweaponry.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.soulsweaponry.client.model.entity.projectile.LeviathanAxeEntityModel;
import net.soulsweaponry.entity.projectile.LeviathanAxeEntity;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class LeviathanAxeEntityRenderer extends GeoProjectileRenderer<LeviathanAxeEntity> {

    public LeviathanAxeEntityRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new LeviathanAxeEntityModel());
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    protected void applyRotations(LeviathanAxeEntity entity, PoseStack matrixStack, float ageInTicks, float rotationYaw, float partialTick, float nativeScale) {
        super.applyRotations(animatable, matrixStack, ageInTicks, rotationYaw, partialTick, nativeScale);
        boolean noClip = entity.isNoPhysics();
        if (!entity.inGround() || noClip) {
            float totalTicks = entity.tickCount + partialTick;
            matrixStack.mulPose(Axis.ZP.rotationDegrees(totalTicks * 60 * (noClip ? 1 : -1)));
        }
    }
}

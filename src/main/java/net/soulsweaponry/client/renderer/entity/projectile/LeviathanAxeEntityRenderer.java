package net.soulsweaponry.client.renderer.entity.projectile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.soulsweaponry.client.model.entity.projectile.LeviathanAxeEntityModel;
import net.soulsweaponry.entity.projectile.LeviathanAxeEntity;

public class LeviathanAxeEntityRenderer extends GeoProjectileRenderer<LeviathanAxeEntity> {

    private static final DataTicket<Float> SPIN_DEGREES = DataTicket.create("soulsweapons_leviathan_spin", Float.class);

    public LeviathanAxeEntityRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new LeviathanAxeEntityModel());
        withRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void addRenderData(LeviathanAxeEntity entity, Void relatedObject, EntityRenderState renderState, float partialTick) {
        super.addRenderData(entity, relatedObject, renderState, partialTick);
        boolean noClip = entity.isNoPhysics();
        float spin = 0f;
        if (!entity.inGround() || noClip) {
            float totalTicks = entity.tickCount + partialTick;
            spin = totalTicks * 60f * (noClip ? 1f : -1f);
        }
        renderState.addGeckolibData(SPIN_DEGREES, spin);
    }

    @Override
    protected void applyRotations(RenderPassInfo<EntityRenderState> renderPassInfo, PoseStack matrixStack, float nativeScale) {
        super.applyRotations(renderPassInfo, matrixStack, nativeScale);
        float spin = renderPassInfo.getOrDefaultGeckolibData(SPIN_DEGREES, 0f);
        if (spin != 0f) {
            matrixStack.mulPose(Axis.ZP.rotationDegrees(spin));
        }
    }
}

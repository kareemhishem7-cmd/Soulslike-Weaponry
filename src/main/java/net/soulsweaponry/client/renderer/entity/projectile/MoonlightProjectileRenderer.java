package net.soulsweaponry.client.renderer.entity.projectile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.entity.projectile.MoonlightProjectile;

public class MoonlightProjectileRenderer extends GeoProjectileRenderer<MoonlightProjectile> {

    private static final DataTicket<Float> MODEL_ROT = DataTicket.create("soulsweapons_moonlight_rot", Float.class);

    public MoonlightProjectileRenderer(EntityRendererProvider.Context renderManager, GeoModel<MoonlightProjectile> model) {
        super(renderManager, model);
    }

    @Override
    public void addRenderData(MoonlightProjectile animatable, Void relatedObject, EntityRenderState renderState, float partialTick) {
        super.addRenderData(animatable, relatedObject, renderState, partialTick);
        renderState.addGeckolibData(MODEL_ROT, animatable.getModelRotation());
    }

    @Override
    protected void applyRotations(RenderPassInfo<EntityRenderState> renderPassInfo, PoseStack matrixStack, float nativeScale) {
        super.applyRotations(renderPassInfo, matrixStack, nativeScale);
        float rot = renderPassInfo.getOrDefaultGeckolibData(MODEL_ROT, 0f);
        matrixStack.mulPose(Axis.XP.rotationDegrees(rot));
    }

    @Override
    public RenderType getRenderType(EntityRenderState renderState, Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }
}

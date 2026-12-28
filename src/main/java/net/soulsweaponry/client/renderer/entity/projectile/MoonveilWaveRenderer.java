package net.soulsweaponry.client.renderer.entity.projectile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.client.model.entity.projectile.MoonveilWaveModel;
import net.soulsweaponry.entity.projectile.noclip.MoonveilWave;

public class MoonveilWaveRenderer extends GeoProjectileRenderer<MoonveilWave> {

    private static final DataTicket<Float> ROT_X = DataTicket.create("soulsweapons_moonveil_rotx", Float.class);
    private static final DataTicket<Float> SCALE_W = DataTicket.create("soulsweapons_moonveil_w", Float.class);
    private static final DataTicket<Float> TRANS_Y = DataTicket.create("soulsweapons_moonveil_ty", Float.class);

    public MoonveilWaveRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new MoonveilWaveModel());
    }

    @Override
    public void addRenderData(MoonveilWave animatable, Void relatedObject, EntityRenderState renderState, float partialTick) {
        super.addRenderData(animatable, relatedObject, renderState, partialTick);
        renderState.addGeckolibData(ROT_X, animatable.getModelRotationX());
        renderState.addGeckolibData(SCALE_W, Math.max(animatable.getBoundingBoxWidth() - 0.35f * animatable.getBoundingBoxWidth(), 1f));
        renderState.addGeckolibData(TRANS_Y, animatable.getModelTranslationY());
    }

    @Override
    public RenderType getRenderType(EntityRenderState renderState, Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }

    @Override
    protected void applyRotations(RenderPassInfo<EntityRenderState> renderPassInfo, PoseStack matrixStack, float nativeScale) {
        super.applyRotations(renderPassInfo, matrixStack, nativeScale);
        matrixStack.mulPose(Axis.XP.rotationDegrees(renderPassInfo.getOrDefaultGeckolibData(ROT_X, 0f)));
    }

    @Override
    public void scaleModelForRender(RenderPassInfo<EntityRenderState> renderPassInfo, float widthScale, float heightScale) {
        float width = renderPassInfo.getOrDefaultGeckolibData(SCALE_W, 1f);
        float transY = renderPassInfo.getOrDefaultGeckolibData(TRANS_Y, 0f);
        renderPassInfo.poseStack().scale(width, 1.5f, width);
        renderPassInfo.poseStack().translate(0, transY, 0);
        super.scaleModelForRender(renderPassInfo, widthScale, heightScale);
    }

    @Override
    protected int getBlockLightLevel(MoonveilWave entity, BlockPos pos) {
        return 15;
    }
}

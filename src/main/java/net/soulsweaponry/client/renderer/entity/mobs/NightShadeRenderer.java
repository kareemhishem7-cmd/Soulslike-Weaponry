package net.soulsweaponry.client.renderer.entity.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.client.model.entity.mobs.NightShadeModel;
import net.soulsweaponry.entity.mobs.NightShade;
import net.soulsweaponry.util.CustomDeathHandler;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class NightShadeRenderer extends GeoEntityRenderer<NightShade, EntityRenderState> {

    int[] rgbColorOne = {13, 2, 125};
    int[] rgbColorTwo = {20, 0, 237};
    int[] rgbColorThree = {102, 88, 252};
    int[] rgbColorFour = {13, 3, 128};
    double[] translation = {0, 2.5, 0};
    
    public NightShadeRenderer(Context ctx) {
        super(ctx, new NightShadeModel());
        this.shadowRadius = 0.7F;
    }

    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0f;
    }

    @Override
    public void render(NightShade entity, float entityYaw, float partialTicks, PoseStack stack,
            MultiBufferSource bufferIn, int packedLightIn) {
        super.render(entity, entityYaw, partialTicks, stack, bufferIn, packedLightIn);
        //TODO find other method
        if (!entity.isCopy()) {
            CustomDeathHandler.renderDeathLight(entity, entityYaw, partialTicks, stack, this.translation, bufferIn, packedLightIn,
                    entity.deathTicks, this.rgbColorOne, this.rgbColorTwo, this.rgbColorThree, this.rgbColorFour);
        }
    }

    @Override
    public RenderType getRenderType(NightShade animatable, Identifier texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(this.getTextureLocation(animatable));
    }
}

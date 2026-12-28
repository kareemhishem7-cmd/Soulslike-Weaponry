package net.soulsweaponry.client.renderer.entity.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.soulsweaponry.client.model.entity.mobs.SoulmassModel;
import net.soulsweaponry.entity.mobs.Soulmass;
import net.soulsweaponry.util.CustomDeathHandler;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class SoulmassRenderer extends GeoEntityRenderer<Soulmass, EntityRenderState> {

    int[] rgbColorOne = {13, 2, 125};
    int[] rgbColorTwo = {20, 0, 237};
    int[] rgbColorThree = {102, 88, 252};
    int[] rgbColorFour = {13, 3, 128};
    double[] translation = {0, 2.5, 0};

    public SoulmassRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new SoulmassModel());
        this.shadowRadius = 0.7F;
    }
    
    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0f;
    }

    @Override
    public void render(Soulmass entity, float entityYaw, float partialTicks, PoseStack stack,
            MultiBufferSource bufferIn, int packedLightIn) {
        super.render(entity, entityYaw, partialTicks, stack, bufferIn, packedLightIn);
        //TODO find other method
        CustomDeathHandler.renderDeathLight(entity, entityYaw, partialTicks, stack, this.translation, bufferIn, packedLightIn, 
            entity.deathTicks, this.rgbColorOne, this.rgbColorTwo, this.rgbColorThree, this.rgbColorFour);
    }
}

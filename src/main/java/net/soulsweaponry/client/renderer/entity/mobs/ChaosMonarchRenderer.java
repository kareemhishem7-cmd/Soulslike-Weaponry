package net.soulsweaponry.client.renderer.entity.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.soulsweaponry.client.model.entity.mobs.ChaosMonarchModel;
import net.soulsweaponry.entity.mobs.ChaosMonarch;
import net.soulsweaponry.util.CustomDeathHandler;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class ChaosMonarchRenderer extends GeoEntityRenderer<ChaosMonarch, EntityRenderState> {

    int[] rgbColorOne = {255, 22, 206};
    int[] rgbColorTwo = {160, 14, 131};
    int[] rgbColorThree = {160, 102, 149};
    int[] rgbColorFour = {255, 163, 236};
    double[] translation = {0, 4, 0};

    public ChaosMonarchRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ChaosMonarchModel());
        this.shadowRadius = 0.7F;
    }
    
    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0f;
    }

    @Override
    public void render(ChaosMonarch entity, float entityYaw, float partialTicks, PoseStack stack,
            MultiBufferSource bufferIn, int packedLightIn) {
        super.render(entity, entityYaw, partialTicks, stack, bufferIn, packedLightIn);
        //TODO find other method
        CustomDeathHandler.renderDeathLight(entity, entityYaw, partialTicks, stack, this.translation, bufferIn, packedLightIn, 
            entity.deathTicks, this.rgbColorOne, this.rgbColorTwo, this.rgbColorThree, this.rgbColorFour);
    }
}

package net.soulsweaponry.client.renderer.entity.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.soulsweaponry.client.model.entity.mobs.AccursedLordBossModel;
import net.soulsweaponry.entity.mobs.AccursedLordBoss;
import net.soulsweaponry.util.CustomDeathHandler;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class AccursedLordBossRenderer extends GeoEntityRenderer<AccursedLordBoss, EntityRenderState> {

    int[] rgbColorOne = {247, 94, 94};
    int[] rgbColorTwo = {140, 1, 1};
    int[] rgbColorThree = {209, 0, 0};
    int[] rgbColorFour = {110, 1, 1};
    double[] translation = {0, 3, 0};

    public AccursedLordBossRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new AccursedLordBossModel());
        this.shadowRadius = 0.7F;
    }
    
    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0f;
    }

    @Override
    public void render(AccursedLordBoss entity, float entityYaw, float partialTicks, PoseStack stack,
            MultiBufferSource bufferIn, int packedLightIn) {
        super.render(entity, entityYaw, partialTicks, stack, bufferIn, packedLightIn);
        //TODO find other method, also just make an abstract class of GeoEntityRenderer<?> that
        // has the custom death light handling by default instead of calling from every boss renderer
        CustomDeathHandler.renderDeathLight(entity, entityYaw, partialTicks, stack, this.translation, bufferIn, packedLightIn, 
            entity.deathTicks, this.rgbColorOne, this.rgbColorTwo, this.rgbColorThree, this.rgbColorFour);
    }
}

package net.soulsweaponry.client.renderer.entity.mobs;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.soulsweaponry.client.model.entity.mobs.ReturningKnightModel;
import net.soulsweaponry.entity.mobs.ReturningKnight;
import net.soulsweaponry.util.CustomDeathHandler;

public class ReturningKnightRenderer extends GeoEntityRenderer<ReturningKnight, EntityRenderState> {

    int[] rgbColorOne = {254, 200, 203};
    int[] rgbColorTwo = {254, 254, 218};
    int[] rgbColorThree = {106, 73, 156};
    int[] rgbColorFour = {176, 253, 252};
    double[] translation = {0, 4, 0};

    public ReturningKnightRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ReturningKnightModel());
        this.shadowRadius = 2.5F;
    }

    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0f;
    }

    @Override
    public void addRenderData(ReturningKnight entity, Void relatedObject, EntityRenderState renderState, float partialTick) {
        super.addRenderData(entity, relatedObject, renderState, partialTick);
        renderState.addGeckolibData(CustomDeathHandler.DEATH_TICKS, entity.deathTicks);
    }

    @Override
    public void submit(EntityRenderState renderState, PoseStack stack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        super.submit(renderState, stack, collector, cameraState);
        int deathTicks = renderState.getOrDefaultGeckolibData(CustomDeathHandler.DEATH_TICKS, 0);
        CustomDeathHandler.submitDeathLight(stack, collector, this.translation, deathTicks, renderState.getPartialTick(),
                this.rgbColorOne, this.rgbColorTwo, this.rgbColorThree, this.rgbColorFour);
    }}

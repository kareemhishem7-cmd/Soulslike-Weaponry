package net.soulsweaponry.client.renderer.entity.mobs;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.soulsweaponry.client.model.entity.mobs.AccursedLordBossModel;
import net.soulsweaponry.entity.mobs.AccursedLordBoss;
import net.soulsweaponry.util.CustomDeathHandler;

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
    public void addRenderData(AccursedLordBoss entity, Void relatedObject, EntityRenderState renderState, float partialTick) {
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

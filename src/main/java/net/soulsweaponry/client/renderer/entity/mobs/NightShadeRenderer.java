package net.soulsweaponry.client.renderer.entity.mobs;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.soulsweaponry.client.model.entity.mobs.NightShadeModel;
import net.soulsweaponry.entity.mobs.NightShade;
import net.soulsweaponry.util.CustomDeathHandler;

public class NightShadeRenderer extends GeoEntityRenderer<NightShade, EntityRenderState> {

    int[] rgbColorOne = {13, 2, 125};
    int[] rgbColorTwo = {20, 0, 237};
    int[] rgbColorThree = {102, 88, 252};
    int[] rgbColorFour = {13, 3, 128};
    double[] translation = {0, 2.5, 0};

    public NightShadeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new NightShadeModel());
        this.shadowRadius = 0.7F;
    }

    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0f;
    }

    @Override
    public void addRenderData(NightShade entity, Void relatedObject, EntityRenderState renderState, float partialTick) {
        super.addRenderData(entity, relatedObject, renderState, partialTick);
        renderState.addGeckolibData(CustomDeathHandler.DEATH_TICKS, entity.isCopy() ? 0 : entity.deathTicks);
    }

    @Override
    public void submit(EntityRenderState renderState, PoseStack stack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        super.submit(renderState, stack, collector, cameraState);
        int deathTicks = renderState.getOrDefaultGeckolibData(CustomDeathHandler.DEATH_TICKS, 0);
        CustomDeathHandler.submitDeathLight(stack, collector, this.translation, deathTicks, renderState.getPartialTick(),
                this.rgbColorOne, this.rgbColorTwo, this.rgbColorThree, this.rgbColorFour);
    }
    @Override
    public RenderType getRenderType(EntityRenderState renderState, Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }
}

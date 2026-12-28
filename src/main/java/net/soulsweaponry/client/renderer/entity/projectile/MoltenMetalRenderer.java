package net.soulsweaponry.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.client.model.entity.projectile.MoltenMetalModel;
import net.soulsweaponry.entity.projectile.noclip.MoltenMetal;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class MoltenMetalRenderer extends GeoEntityRenderer<MoltenMetal, EntityRenderState> {

    public MoltenMetalRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new MoltenMetalModel());
        this.shadowRadius = 0f;
    }

    @Override
    public void scaleModelForRender(float widthScale, float heightScale, PoseStack poseStack, MoltenMetal animatable, BakedGeoModel model, boolean isReRender, float partialTick, int packedLight, int packedOverlay) {
        if (animatable != null) {
            float width = animatable.getBoundingBoxWidth();
            float height = animatable.getBoundingBoxHeight() + 0.8f;
            poseStack.scale(width, height, width);
        }
        super.scaleModelForRender(widthScale, heightScale, poseStack, animatable, model, isReRender, partialTick, packedLight, packedOverlay);
    }

    @Override
    public RenderType getRenderType(MoltenMetal animatable, Identifier texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucentEmissive(texture);
    }
}

package net.soulsweaponry.client.renderer.entity.projectile;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.projectile.ChaosOrbModel;
import net.soulsweaponry.entity.projectile.ChaosOrbEntity;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Random;

public class ChaosOrbRenderer extends GeoEntityRenderer<ChaosOrbEntity, EntityRenderState> {

    public ChaosOrbRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ChaosOrbModel());
        addRenderLayer(new ChaosOrbColorLayer(this));
    }

    static class ChaosOrbColorLayer extends GeoRenderLayer<ChaosOrbEntity> {

        private static final Identifier[] LAYERS = {
                Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/chaos_orb_1.png"),
                Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/chaos_orb_2.png"),
                Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/chaos_orb_3.png"),
                Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/chaos_orb_4.png"),
        };
        private RenderType previousLayer;

        public ChaosOrbColorLayer(GeoRenderer<ChaosOrbEntity> entityRendererIn) {
            super(entityRendererIn);
        }

        @Override
        public void render(PoseStack poseStack, ChaosOrbEntity animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
            RenderType orbLayer;
            if (previousLayer != null) {
                orbLayer = previousLayer;
            } else {
                orbLayer = RenderType.entityTranslucent(LAYERS[0]);
            }
            if (animatable.tickCount % 4 == 0) {
                int random = new Random().nextInt(LAYERS.length);
                orbLayer = RenderType.entityTranslucent(LAYERS[random]);
            }
            this.previousLayer = orbLayer;
            getRenderer().reRender(getDefaultBakedModel(animatable), poseStack, bufferSource, animatable, orbLayer,
                    bufferSource.getBuffer(orbLayer), partialTick, packedLight, OverlayTexture.NO_OVERLAY,
                    0xFFFFFFFF);
        }
    }
}

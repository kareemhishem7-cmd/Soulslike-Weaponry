package net.soulsweaponry.client.renderer.entity.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.BigChungusModel;
import net.soulsweaponry.client.registry.EntityModelLayerModRegistry;
import net.soulsweaponry.entity.mobs.BigChungus;

@Environment(EnvType.CLIENT)
public class BigChungusRenderer extends MobRenderer<BigChungus, BigChungusModel<BigChungus>> {

    public BigChungusRenderer(Context context) {
        super(context, new BigChungusModel<>(context.bakeLayer(EntityModelLayerModRegistry.BIG_CHUNGUS_LAYER)), 0.5f);
        this.addLayer(new RedEyesOverlay(this));
    }

    @Override
    public ResourceLocation getTexture(BigChungus entity) {
        String id = entity.getState().equals(BigChungus.ChungusStates.NORMAL) ? "" : String.valueOf(entity.getState()).toLowerCase() + "_";
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/chungus/" + id + "big_chungus.png");
    }

    @Environment(EnvType.CLIENT)
    public static class RedEyesOverlay extends EyesLayer<BigChungus, BigChungusModel<BigChungus>> {

        private static final ResourceLocation RED_EYES_TEXTURE = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/chungus/red_eyes_overlay.png");

        public RedEyesOverlay(BigChungusRenderer renderer) {
            super(renderer);
        }

        @Override
        public RenderType renderType() {
            return RenderType.eyes(RED_EYES_TEXTURE);
        }

        @Override
        public void render(PoseStack matrices, MultiBufferSource vertexConsumers, int light, BigChungus entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isAggressive()) {
                super.render(matrices, vertexConsumers, light, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
            }
        }
    }
}

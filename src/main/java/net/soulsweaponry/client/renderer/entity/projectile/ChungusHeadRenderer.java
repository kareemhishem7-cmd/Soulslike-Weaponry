package net.soulsweaponry.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.PrimedTnt;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.projectile.ChungusHeadModel;
import net.soulsweaponry.client.registry.EntityModelLayerModRegistry;

@Environment(EnvType.CLIENT)
public class ChungusHeadRenderer extends EntityRenderer<PrimedTnt> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            SoulsWeaponry.ModId,
            "textures/entity/chungus/big_chungus.png"
    );
    private static final ResourceLocation RED_EYES = ResourceLocation.fromNamespaceAndPath(
            SoulsWeaponry.ModId,
            "textures/entity/chungus/red_eyes_overlay.png"
    );

    private final ChungusHeadModel model;

    public ChungusHeadRenderer(Context ctx) {
        super(ctx);
        this.model = new ChungusHeadModel(ctx.bakeLayer(EntityModelLayerModRegistry.CHUNGUS_HEAD_LAYER));
    }

    @Override
    public void render(PrimedTnt entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vcp, int light) {
        matrices.pushPose();
        matrices.translate(0, 1.25f, 0);
        matrices.mulPose(Axis.YP.rotationDegrees(- yaw));
        matrices.mulPose(Axis.XP.rotationDegrees(180.0F + entity.getViewXRot(tickDelta)));
        VertexConsumer base = vcp.getBuffer(RenderType.entityCutout(TEXTURE));
        this.model.renderToBuffer(
                matrices, base, light,
                OverlayTexture.NO_OVERLAY,
                0xFFFFFFFF
        );
        VertexConsumer eyes = vcp.getBuffer(RenderType.eyes(RED_EYES));
        this.model.renderToBuffer(
                matrices, eyes, 0xF000F0,
                OverlayTexture.NO_OVERLAY,
                0xFFFFFFFF
        );
        matrices.popPose();
        super.render(entity, yaw, tickDelta, matrices, vcp, light);
    }

    @Override
    public ResourceLocation getTexture(PrimedTnt entity) {
        return TEXTURE;
    }
}
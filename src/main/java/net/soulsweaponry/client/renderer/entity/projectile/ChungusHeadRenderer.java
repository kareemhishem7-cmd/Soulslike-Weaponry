package net.soulsweaponry.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.item.PrimedTnt;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.projectile.ChungusHeadModel;
import net.soulsweaponry.client.registry.EntityModelLayerModRegistry;

@Environment(EnvType.CLIENT)
public class ChungusHeadRenderer extends EntityRenderer<PrimedTnt, ChungusHeadRenderer.State> {

    public static class State extends EntityRenderState {
        public float yRot;
        public float xRot;
    }

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            SoulsWeaponry.ModId,
            "textures/entity/chungus/big_chungus.png"
    );
    private static final Identifier RED_EYES = Identifier.fromNamespaceAndPath(
            SoulsWeaponry.ModId,
            "textures/entity/chungus/red_eyes_overlay.png"
    );

    private final ChungusHeadModel model;

    public ChungusHeadRenderer(Context ctx) {
        super(ctx);
        this.model = new ChungusHeadModel(ctx.bakeLayer(EntityModelLayerModRegistry.CHUNGUS_HEAD_LAYER));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(PrimedTnt entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yRot = entity.getYRot();
        state.xRot = entity.getViewXRot(partialTick);
    }

    @Override
    public void submit(State state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState cameraState) {
        matrices.pushPose();
        matrices.translate(0, 1.25f, 0);
        matrices.mulPose(Axis.YP.rotationDegrees(-state.yRot));
        matrices.mulPose(Axis.XP.rotationDegrees(180.0F + state.xRot));
        collector.submitModel(this.model, state, matrices, RenderTypes.entityCutout(TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        collector.submitModel(this.model, state, matrices, RenderTypes.eyes(RED_EYES), 0xF000F0, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        matrices.popPose();
        super.submit(state, matrices, collector, cameraState);
    }
}

package net.soulsweaponry.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.soulsweaponry.client.model.entity.projectile.DragonslayerSwordspearModel;
import net.soulsweaponry.client.registry.EntityModelLayerModRegistry;
import net.soulsweaponry.entity.projectile.DragonslayerSwordspearEntity;

public class DragonslayerSwordspearRenderer extends EntityRenderer<DragonslayerSwordspearEntity, DragonslayerSwordspearRenderer.State> {

    public static class State extends EntityRenderState {
        public float yRot;
        public float xRot;
        public boolean enchanted;
    }

    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("soulsweapons", "textures/entity/dragonslayer_swordspear.png");
    private final DragonslayerSwordspearModel model;

    public DragonslayerSwordspearRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new DragonslayerSwordspearModel(context.bakeLayer(EntityModelLayerModRegistry.DRAGONSLAYER_SWORDSPEAR_LAYER));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(DragonslayerSwordspearEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yRot = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
        state.xRot = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        state.enchanted = entity.isEnchanted();
    }

    @Override
    public void submit(State state, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        matrixStack.pushPose();
        matrixStack.mulPose(Axis.YP.rotationDegrees(state.yRot - 90.0F));
        matrixStack.mulPose(Axis.ZP.rotationDegrees(state.xRot + 90.0F));
        collector.submitModel(this.model, state, matrixStack, this.model.renderType(TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        matrixStack.popPose();
        super.submit(state, matrixStack, collector, cameraState);
    }
}

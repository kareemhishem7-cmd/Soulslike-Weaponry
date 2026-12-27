package net.soulsweaponry.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.soulsweaponry.client.model.entity.projectile.DragonslayerSwordspearModel;
import net.soulsweaponry.client.registry.EntityModelLayerModRegistry;
import net.soulsweaponry.entity.projectile.DragonslayerSwordspearEntity;

public class DragonslayerSwordspearRenderer extends EntityRenderer<DragonslayerSwordspearEntity> {
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("soulsweapons","textures/entity/dragonslayer_swordspear.png");
    private final DragonslayerSwordspearModel model;

    public DragonslayerSwordspearRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new DragonslayerSwordspearModel(context.bakeLayer(EntityModelLayerModRegistry.DRAGONSLAYER_SWORDSPEAR_LAYER));
    }

    public void render(DragonslayerSwordspearEntity entity, float f, float g, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int i) {
        matrixStack.pushPose();
        matrixStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(g, entity.yRotO, entity.getYRot()) - 90.0F));
        matrixStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(g, entity.xRotO, entity.getXRot()) + 90.0F));
        VertexConsumer vertexConsumer = ItemRenderer.getFoilBufferDirect(vertexConsumerProvider, this.model.renderType(this.getTexture(entity)), false, entity.isEnchanted());
        this.model.renderToBuffer(matrixStack, vertexConsumer, i, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        matrixStack.popPose();
        super.render(entity, f, g, matrixStack, vertexConsumerProvider, i);
    }

	@Override
	public ResourceLocation getTexture(DragonslayerSwordspearEntity entity) {
		return TEXTURE;
	}
}

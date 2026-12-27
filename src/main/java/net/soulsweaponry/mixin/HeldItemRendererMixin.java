package net.soulsweaponry.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.entitydata.ParryData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class HeldItemRendererMixin {

    @Unique
    private float parryProgress;

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    protected void interceptRenderFirstPersonItem(AbstractClientPlayer player, float tickDelta, float pitch,
            InteractionHand hand, float swingProgress, ItemStack item, float equipProgress, PoseStack matrices,
                MultiBufferSource vertexConsumers, int light, CallbackInfo info) {
        int ticks = ParryData.getParryTicks(player); // TODO rewrite
        int maxTicks = ParryData.getMaxParryTicks(player);
        if (ticks >= 1) {
            this.parryProgress = ticks == 1 ? 0.1f : parryProgress;
            float added = (1f / (float) maxTicks) / 6f;
            this.parryProgress = Math.min(this.parryProgress + added, 1f);

            float h;
            float f = (float) maxTicks - parryProgress;
            float g = f / (float) maxTicks;
            if (g < 0.8f) {
                h = Mth.abs(Mth.cos(f / 4.0f * (float)Math.PI) * 0.1f);
                matrices.translate(0.0f, h, 0.0f);
            }
            h = 1.0f - (float)Math.pow(g, 27.0);
            matrices.translate(0.9f - h, h / 4f, -h / 4f);
            matrices.mulPose(Axis.YP.rotationDegrees(h * 20f));
        }
    }
}

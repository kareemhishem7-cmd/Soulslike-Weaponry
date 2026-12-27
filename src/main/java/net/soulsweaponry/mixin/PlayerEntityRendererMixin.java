package net.soulsweaponry.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.soulsweaponry.items.bow.KrakenSlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.renderer.entity.player.PlayerRenderer.class)
public class PlayerEntityRendererMixin {

    @Inject(method = "getArmPose", at = @At("HEAD"), cancellable = true)
    private static void souls$forceKrakenSpearPose(
            AbstractClientPlayer player,
            InteractionHand hand,
            CallbackInfoReturnable<HumanoidModel.ArmPose> cir
    ) {
        if (player.getUsedItemHand() == hand && player.getUseItemRemainingTicks() > 0) {
            if (player.getItemInHand(hand).getItem() instanceof KrakenSlayer) {
                cir.setReturnValue(HumanoidModel.ArmPose.THROW_SPEAR);
            }
        }
    }
}
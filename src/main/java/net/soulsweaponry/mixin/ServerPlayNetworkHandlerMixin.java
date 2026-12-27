package net.soulsweaponry.mixin;

import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IConfigDisable;
import net.soulsweaponry.items.abilities.IHasAbilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerPlayNetworkHandlerMixin {

    @Shadow
    public ServerPlayer player;

    @Inject(method = "onUpdateSelectedSlot", at = @At("TAIL"))
    public void interceptOnUpdateSelectedSlot(ServerboundSetCarriedItemPacket packet, CallbackInfo info) {
        ItemStack now = player.getMainHandItem();
        if (now.getItem() instanceof IConfigDisable configDisable && configDisable.isDisabled(now)) {
            return;
        }
        if (now.getItem() instanceof IHasAbilities has) {
            has.getAbilities().forEach(a -> a.onMainHandEquip(player, now));
        }
    }
}

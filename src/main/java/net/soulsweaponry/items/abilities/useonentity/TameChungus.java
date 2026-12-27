package net.soulsweaponry.items.abilities.useonentity;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.entity.mobs.BigChungus;
import net.soulsweaponry.items.abilities.IAbility;

import java.util.List;

public record TameChungus() implements IAbility {

    @Override
    public InteractionResult useOnEntity(ItemStack stack, Player user, LivingEntity entity, InteractionHand hand) {
        if (entity instanceof BigChungus chungus && !chungus.isTame()) {
            chungus.setTame(true, false);
            chungus.tame(user);
            chungus.setTarget(null);
            chungus.level().broadcastEntityEvent(chungus, EntityEvent.TAMING_SUCCEEDED);
            chungus.getNavigation().stop();
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.chungus_whisperer").withStyle(ChatFormatting.GREEN).withStyle(ChatFormatting.ITALIC),
                Component.translatable("tooltip.soulsweapons.chungus_whisperer.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.chungus_whisperer.2").withStyle(ChatFormatting.GRAY)
        );
    }
}

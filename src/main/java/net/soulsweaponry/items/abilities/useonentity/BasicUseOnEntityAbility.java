package net.soulsweaponry.items.abilities.useonentity;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;

import java.util.List;

public record BasicUseOnEntityAbility(
        ActionResultQuadConsumer<ItemStack, Player, LivingEntity, InteractionHand> useOnEntityConsumer,
        List<Component> tooltips
) implements IAbility {

    @Override
    public InteractionResult useOnEntity(ItemStack stack, Player user, LivingEntity entity, InteractionHand hand) {
        return this.useOnEntityConsumer.accept(stack, user, entity, hand);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return this.tooltips;
    }
}

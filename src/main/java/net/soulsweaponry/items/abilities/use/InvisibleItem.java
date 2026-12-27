package net.soulsweaponry.items.abilities.use;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.ComponentRegistry;

import java.util.List;
import java.util.Optional;

public class InvisibleItem implements IAbility {

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand, ItemStack stack) {
        Boolean invisible = stack.get(ComponentRegistry.INVISIBLE);
        if (invisible != null) {
            stack.set(ComponentRegistry.INVISIBLE, !invisible);
        } else {
            stack.set(ComponentRegistry.INVISIBLE, true);
        }
        this.applyItemCooldown(stack, user, 20);
        user.playSound(SoundEvents.ENDERMAN_TELEPORT, 0.8f, 0.75f);
        return InteractionResultHolder.success(stack);
    }

    public static boolean isInvisible(ItemStack stack) {
        return Optional.ofNullable(stack.get(ComponentRegistry.INVISIBLE)).orElse(false);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.transparent").withStyle(ChatFormatting.AQUA),
                Component.translatable("tooltip.soulsweapons.transparent.1").withStyle(ChatFormatting.GRAY)
        );
    }
}

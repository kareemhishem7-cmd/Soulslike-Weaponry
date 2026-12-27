package net.soulsweaponry.items.abilities.use;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.items.abilities.ISharpened;
import net.soulsweaponry.registry.ComponentRegistry;
import net.soulsweaponry.registry.SoundRegistry;

import java.util.List;
import java.util.Optional;

/**
 * Use to sharpen items if they have an ability that implements {@link ISharpened}.
 */
public class SharpenItem implements IAbility {

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand, ItemStack stack) {
        for (InteractionHand offHand : InteractionHand.values()) {
            ItemStack swordStack = user.getItemInHand(offHand);
            if (swordStack.getItem() instanceof IHasAbilities hasAbilities) {
                Optional<ISharpened> op = hasAbilities.findAbility(ISharpened.class);
                if (op.isPresent() && !ISharpened.isEmpowered(swordStack)) {
                    swordStack.set(ComponentRegistry.SHARPENED_STRIKES, op.get().getMaxEmpoweredStrikes(swordStack));
                    stack.hurtAndBreak(1, user, LivingEntity.getSlotForHand(hand));
                    world.playSound(user, user.blockPosition(), SoundRegistry.SHARPEN_EVENT, SoundSource.PLAYERS, .5f, 1f);
                    world.playSound(user, user.blockPosition(), SoundEvents.GUARDIAN_ATTACK, SoundSource.PLAYERS, .5f, 1f);
                    return InteractionResultHolder.success(user.getItemInHand(hand));
                }
            }
        }
        return InteractionResultHolder.fail(user.getItemInHand(hand));
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.sharpen_item").withStyle(ChatFormatting.AQUA),
                Component.translatable("tooltip.soulsweapons.sharpen_item.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.sharpen_item.2").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC)
        );
    }
}

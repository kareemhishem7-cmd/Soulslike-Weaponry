package net.soulsweaponry.items.abilities.use;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.SoundRegistry;

import java.util.ArrayList;
import java.util.List;

/**
 * Use to remove all harmful effects.
 */
public class Cleanse implements IAbility {

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand, ItemStack stack) {
        List<Holder<MobEffect>> effects = new ArrayList<>();
        boolean shouldDamage = false;
        for (MobEffectInstance effectInstance : user.getActiveEffects()) {
            if (effectInstance.getEffect().value().getCategory().equals(MobEffectCategory.HARMFUL)) {
                effects.add(effectInstance.getEffect());
                shouldDamage = true;
            }
        }
        effects.forEach(user::removeEffect);
        if (shouldDamage) {
            world.playSound(user, user.blockPosition(), SoundRegistry.RESTORE_EVENT, SoundSource.PLAYERS, 1f, 1f);
            stack.hurtAndBreak(1, user, LivingEntity.getSlotForHand(hand));
            return InteractionResultHolder.success(user.getItemInHand(hand));
        } else {
            return InteractionResultHolder.fail(user.getItemInHand(hand));
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.cleanse").withStyle(ChatFormatting.LIGHT_PURPLE),
                Component.translatable("tooltip.soulsweapons.cleanse.1").withStyle(ChatFormatting.GRAY)
        );
    }
}

package net.soulsweaponry.items.abilities.use;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.items.abilities.posthit.StormveilSurge;
import net.soulsweaponry.registry.ComponentRegistry;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

/**
 * Applies {@link EffectRegistry#STORMVEIL} effect to the user, and using again empowers it with the {@link ComponentRegistry#STORMVEIL_SURGE_EMPOWERED} component.
 * A weapon using this ability should also use or implement {@link StormveilSurge} to gain the post hit effects while having
 * the Stormveil effect granted by this ability.
 */
public record Stormveil(int stormveilEffectBaseAmp, float bonusAmpPerLevelCeiled, int stormveilEffectDuration) implements IAbility {

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand, ItemStack stack) {
        if (!user.hasEffect(EffectRegistry.COOLDOWN)) {
            if (user.hasEffect(EffectRegistry.STORMVEIL)) {
                Boolean empowered = stack.get(ComponentRegistry.STORMVEIL_SURGE_EMPOWERED);
                if (empowered != null && !empowered) {
                    stack.set(ComponentRegistry.STORMVEIL_SURGE_EMPOWERED, true);
                    return InteractionResultHolder.consume(stack);
                }
                stack.set(ComponentRegistry.STORMVEIL_SURGE_EMPOWERED, true);
                return InteractionResultHolder.fail(stack);
            } else {
                stack.set(ComponentRegistry.STORMVEIL_SURGE_EMPOWERED, false);
                stack.hurtAndBreak(1, user, WeaponUtil.getActiveHandSlot(user));
                int amp = Mth.ceil( this.stormveilEffectBaseAmp + WeaponUtil.getUpgradeLevel(stack) * this.bonusAmpPerLevelCeiled);
                user.addEffect(new MobEffectInstance(EffectRegistry.STORMVEIL, this.stormveilEffectDuration, amp));
                world.playSound(null, user.blockPosition(), SoundRegistry.STORMVEIL_TRIGGER, SoundSource.PLAYERS, 1f, 1f);
                return InteractionResultHolder.success(stack);
            }
        }
        return InteractionResultHolder.fail(stack);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.stormveil").withStyle(ChatFormatting.BLUE),
                Component.translatable("tooltip.soulsweapons.stormveil.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.stormveil.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.stormveil.3").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.stormveil.4").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.stormveil.5").withStyle(ChatFormatting.GRAY)
        );
    }
}

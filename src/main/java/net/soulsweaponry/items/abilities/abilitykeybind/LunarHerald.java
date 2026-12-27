package net.soulsweaponry.items.abilities.abilitykeybind;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.client.registry.KeyBindRegistry;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public record LunarHerald(
        int duration, float bonusDurationPerLvl, int amp, float bonusAmpPerLvl
) implements IKeybindAbility {

    @Override
    public void useKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        if (!player.hasEffect(EffectRegistry.MOON_HERALD)) {
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            int duration = (int) (this.duration + this.bonusDurationPerLvl * lvl);
            int amp = (int) (this.amp + this.bonusAmpPerLvl * lvl);
            player.addEffect(new MobEffectInstance(EffectRegistry.MOON_HERALD, duration, amp));
            world.playSound(null, player.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.PLAYERS, 1f, 1f);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand == null ? player.getUsedItemHand() : hand));
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.lunar_herald").withStyle(ChatFormatting.DARK_AQUA),
                Component.translatable("tooltip.soulsweapons.lunar_herald.1",
                        KeyBindRegistry.effectShootMoonlight.getTranslatedKeyMessage()).withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.lunar_herald.2").withStyle(ChatFormatting.GRAY)
        );
    }
}

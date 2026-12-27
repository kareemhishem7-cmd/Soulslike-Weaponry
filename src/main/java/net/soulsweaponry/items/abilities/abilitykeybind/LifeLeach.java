package net.soulsweaponry.items.abilities.abilitykeybind;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public record LifeLeach(
        int duration, float bonusDurationPerLvl, int amp, float bonusAmpPerLvl,
        int minCooldown, int cooldown, int reducedCooldownPerLvl
) implements IKeybindAbility {

    @Override
    public void useKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        if (!this.isCoolingDown(player, stack)) {
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            int duration = (int) (this.duration + this.bonusDurationPerLvl * lvl);
            int amp = (int) (this.amp + this.bonusAmpPerLvl * lvl);
            player.addEffect(new MobEffectInstance(EffectRegistry.LIFE_LEACH, duration, amp, false, false));
            this.applyItemCooldown(stack, player, Math.max(this.minCooldown, this.cooldown - lvl * this.reducedCooldownPerLvl));
            world.playSound(null, player.blockPosition(), SoundRegistry.DEMON_BOSS_IDLE_EVENT, SoundSource.PLAYERS, 0.75f, 1f);
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.unceasing").withStyle(ChatFormatting.DARK_PURPLE),
                Component.translatable("tooltip.soulsweapons.unceasing.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.unceasing.2").withStyle(ChatFormatting.GRAY)
        );
    }
}

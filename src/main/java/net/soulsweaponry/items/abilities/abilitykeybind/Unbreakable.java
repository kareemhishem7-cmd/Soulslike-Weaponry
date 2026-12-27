package net.soulsweaponry.items.abilities.abilitykeybind;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public record Unbreakable(
        int minCooldown, int cooldown, int reducedCooldownPerLvl,
        int effectsDuration, int absorptionAmp, int resistanceAmp
) implements IKeybindAbility {

    @Override
    public void useKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        if (!this.isCoolingDown(player, stack)) {
            this.applyItemCooldown(stack.getItem(), player, this.getScaledCooldownShield(stack));
            stack.hurtAndBreak(3, player, WeaponUtil.getActiveHandSlot(player));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, this.effectsDuration, this.absorptionAmp));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, this.effectsDuration, this.resistanceAmp));
            world.playSound(null, player.blockPosition(), SoundRegistry.NIGHTFALL_SHIELD_EVENT, SoundSource.PLAYERS, 1f, 1f);
        }
    }

    private int getScaledCooldownShield(ItemStack stack) {
        return Math.max(this.minCooldown, this.cooldown - WeaponUtil.getUpgradeLevel(stack) * this.reducedCooldownPerLvl);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.unbreakable").withStyle(ChatFormatting.DARK_PURPLE),
                Component.translatable("tooltip.soulsweapons.unbreakable.description.1").withStyle(ChatFormatting.GRAY)
        );
    }
}

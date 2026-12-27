package net.soulsweaponry.items.abilities.posthit;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.entitydata.EchoDamageData;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record ApplyEchoEffect(
        int duration, float durationPerLvl, int amp, float ampPerLvl,
        float savedDamageMod, float savedDamageAddedModPerLvl,
        int minCooldown, int cooldown, int reducedCooldownPerLvl
) implements IAbility {

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player && !this.isCoolingDown(player, stack) && !target.hasEffect(EffectRegistry.ECHO)) {
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            int duration = (int) (this.duration + this.durationPerLvl * lvl);
            int amp = (int) (this.amp + this.ampPerLvl * lvl);
            float savedDamageMod = this.savedDamageMod + this.savedDamageAddedModPerLvl * lvl;
            EchoDamageData.setEchoDamageSavedMod(target, savedDamageMod);
            target.addEffect(new MobEffectInstance(EffectRegistry.ECHO, duration, amp));
            this.applyItemCooldown(stack, player, Math.max(this.minCooldown, this.cooldown - this.reducedCooldownPerLvl * lvl));
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.echo").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD),
                Component.translatable("tooltip.soulsweapons.echo.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.echo.2").withStyle(ChatFormatting.GRAY)
        );
    }
}

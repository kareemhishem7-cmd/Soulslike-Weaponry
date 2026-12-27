package net.soulsweaponry.items.abilities.posthit;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.ChainLightning;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.ComponentRegistry;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

/**
 * Triggers Chain Lightning post hit only if the user has the {@link EffectRegistry#STORMVEIL} effect. Radius and
 * damage to it is based on the amplifier of the effect.
 */
public record StormveilSurge(float rangePerAmp, float damagePerAmp, int minCooldown, int cooldown, int reducedCooldownPerLvl) implements IAbility {

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.hasEffect(EffectRegistry.STORMVEIL)) {
            MobEffectInstance instance = attacker.getEffect(EffectRegistry.STORMVEIL);
            int amp = instance.getAmplifier();
            float radius = this.rangePerAmp * (amp + 1);
            float damage = this.damagePerAmp * (amp + 1);
            ChainLightning.trigger(attacker.level(), target, attacker, damage, radius);
            Boolean empowered = stack.get(ComponentRegistry.STORMVEIL_SURGE_EMPOWERED);
            if (empowered != null && empowered) {
                LightningBolt lightningEntity = new LightningBolt(EntityType.LIGHTNING_BOLT, attacker.level());
                lightningEntity.setPosRaw(target.getX(), target.getY(), target.getZ());
                attacker.level().addFreshEntity(lightningEntity);
                stack.set(ComponentRegistry.STORMVEIL_SURGE_EMPOWERED, false);
                attacker.removeEffect(EffectRegistry.STORMVEIL);
                // Reduce Stormveil to 20 ticks (originally remove, but want to keep immunity to lightning for a second still)
                attacker.addEffect(new MobEffectInstance(EffectRegistry.STORMVEIL, 20));
                if (attacker instanceof Player player) {
                    this.applyEffectCooldown(player, Math.max(this.minCooldown, this.cooldown - WeaponUtil.getUpgradeLevel(stack) * this.reducedCooldownPerLvl));
                }
            }
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.stormveil_surge").withStyle(ChatFormatting.DARK_AQUA),
                Component.translatable("tooltip.soulsweapons.stormveil_surge.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.stormveil_surge.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.stormveil_surge.3").withStyle(ChatFormatting.GRAY)
        );
    }
}

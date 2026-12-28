package net.soulsweaponry.items.abilities.userdamaged;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * When having the {@link EffectRegistry#LIFE_LEACH}, deal damage back to mobs attacking the user
 * and apply other effects.
 */
public record Infectious(
        float damage, float bonusDamagePerLvl, float knockback, float bonusKnockbackPerLvl,
        List<Holder<MobEffect>> effectsOnTarget, int effectsDuration, float effectsDurationPerLvl,
        int effectsAmp, float effectsAmpPerLvl, int fireSeconds, int fireSecondsPerLvl
) implements IAbility {

    @Override
    public boolean onUserDamaged(DamageSource source, float amount, ItemStack stack, LivingEntity player) {
        if (source.getEntity() instanceof LivingEntity attacker && player.hasEffect(EffectRegistry.LIFE_LEACH)) {
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            int duration = (int) (this.effectsDuration + this.effectsDurationPerLvl * lvl);
            int amp = (int) (this.effectsAmp + this.effectsAmpPerLvl * lvl);
            int fire = this.fireSeconds + this.fireSecondsPerLvl * lvl;
            double x = player.getX() - attacker.getX();
            double z = player.getZ() - attacker.getZ();
            attacker.hurt(player.damageSources().wither(), this.damage + this.bonusDamagePerLvl * lvl);
            attacker.knockback(this.knockback + this.bonusKnockbackPerLvl * lvl, x, z);
            this.effectsOnTarget.forEach(effect -> attacker.addEffect(new MobEffectInstance(effect, duration, amp)));
            if (fire > 0) {
                attacker.igniteForSeconds(fire);
            }
            if (!player.level().isClientSide()) {
                for (int i = 0; i < 50; i++) {
                    ParticleHandler.singleParticle(player.level(), ParticleRegistry.BLACK_FLAME,
                            player.getRandomX(1D), player.getY(0.5) + player.getRandom().nextDouble() * 2 - 1D, player.getRandomZ(1D),
                            player.getRandom().nextGaussian() * 0.1f, player.getRandom().nextGaussian() * 0.1f, player.getRandom().nextGaussian() * 0.1f);
                }
            }
            player.playSound(SoundEvents.WITHER_SHOOT, 1f, 1f);
        }
        return true;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        int fire = this.fireSeconds + this.fireSecondsPerLvl * WeaponUtil.getUpgradeLevel(stack);
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(Component.translatable("tooltip.soulsweapons.infectious").withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable("tooltip.soulsweapons.infectious.1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.soulsweapons.infectious.2").withStyle(ChatFormatting.GRAY));
        if (fire > 0) {
            tooltip.add(Component.translatable("tooltip.soulsweapons.infectious.3").withStyle(ChatFormatting.GRAY));
        }
        return tooltip;
    }
}

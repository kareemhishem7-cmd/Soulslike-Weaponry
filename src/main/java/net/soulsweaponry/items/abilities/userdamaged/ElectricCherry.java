package net.soulsweaponry.items.abilities.userdamaged;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.items.abilities.ChainLightning;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.registry.SoundRegistry;

import java.util.List;

public record ElectricCherry(float chance, float baseDamage, float damagePerAmp, float baseRange, float rangePerAmp, int stunDuration) implements IAbility {

    public static final ElectricCherry EFFECT_INSTANCE = new ElectricCherry(
            ConfigConstructor.tonitrus_stormveil_effect_electric_cherry_chance,
            ConfigConstructor.tonitrus_stormveil_effect_electric_cherry_base_damage, ConfigConstructor.tonitrus_stormveil_effect_electric_cherry_damage_per_amp_level,
            ConfigConstructor.tonitrus_stormveil_effect_electric_cherry_base_radius, ConfigConstructor.tonitrus_stormveil_effect_electric_cherry_radius_per_amp_level,
            (int) ConfigConstructor.tonitrus_stormveil_effect_electric_cherry_heavy_slow_duration
    );

    public void trigger(LivingEntity user, LivingEntity attacker, float amp) {
        if (user.getRandom().nextFloat() < this.chance) {
            float radius = this.baseRange + this.rangePerAmp * (amp + 1);
            float damage = this.baseDamage + this.damagePerAmp * (amp + 1);
            ChainLightning.trigger(attacker.level(), attacker, user, damage, radius, (target) -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, this.stunDuration, 20)));

            user.level().playSound(null, user.blockPosition(), SoundRegistry.STORMVEIL_THORNS, SoundSource.PLAYERS, 1f, 1f);
            if (!user.level().isClientSide) {
                for (int i = 0; i < 50; i++) {
                    ParticleHandler.singleParticle(user.level(), ParticleRegistry.SOUL_SPARK, user.getRandomX(1D), user.getY(0.5) + user.getRandom().nextDouble() * 2 - 1D, user.getRandomZ(1D),
                            user.getRandom().nextGaussian() / 10f, user.getRandom().nextGaussian() / 10f, user.getRandom().nextGaussian() / 10f);
                }
            }
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.electric_cherry").withStyle(ChatFormatting.AQUA),
                Component.translatable("tooltip.soulsweapons.electric_cherry.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.electric_cherry.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.electric_cherry.3").withStyle(ChatFormatting.GRAY)
        );
    }
}

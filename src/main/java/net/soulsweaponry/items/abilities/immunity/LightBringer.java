package net.soulsweaponry.items.abilities.immunity;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;
import java.util.Set;

public class LightBringer extends EffectImmunity {

    private final int positiveEffectsDuration;
    private final float effectsBonusDurationPerLvl;
    private final int positiveEffectsAmp;
    private final float effectsBonusAmpPerLvl;

    public LightBringer(int positiveEffectsDuration, float effectsBonusDurationPerLvl, int positiveEffectsAmp, float effectsBonusAmpPerLvl) {
        super(Set.of(MobEffects.DARKNESS, MobEffects.BLINDNESS));
        this.positiveEffectsDuration = positiveEffectsDuration;
        this.effectsBonusDurationPerLvl = effectsBonusDurationPerLvl;
        this.positiveEffectsAmp = positiveEffectsAmp;
        this.effectsBonusAmpPerLvl = effectsBonusAmpPerLvl;
    }

    @Override
    public void onStatusEffectDeclined(LivingEntity entity, MobEffectInstance declinedEffectInstance, ItemStack stack) {
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        int duration = (int) (this.positiveEffectsDuration + this.effectsBonusDurationPerLvl * lvl);
        int amp = (int) (this.positiveEffectsAmp + this.effectsBonusAmpPerLvl * lvl);
        entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, duration, amp));
        entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration, amp));
        entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, duration, amp));
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.lightbringer").withStyle(ChatFormatting.GOLD),
                Component.translatable("tooltip.soulsweapons.lightbringer.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.lightbringer.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.lightbringer.3").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.lightbringer.4").withStyle(ChatFormatting.DARK_GRAY).withStyle(ChatFormatting.ITALIC),
                Component.translatable("tooltip.soulsweapons.lightbringer.5").withStyle(ChatFormatting.DARK_GRAY).withStyle(ChatFormatting.ITALIC)
        );
    }
}

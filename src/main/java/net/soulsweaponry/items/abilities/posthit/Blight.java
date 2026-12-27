package net.soulsweaponry.items.abilities.posthit;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.ArrayList;
import java.util.List;

public class Blight extends ApplyStackingEffect {

    public final int ampNeededForExtraEffect;
    public final String extraEffectId;
    public final int extraEffectAmp;
    public final float bonusExtraEffectAmpPerLvl;
    public final int extraEffectDuration;
    public final int extraEffectDurationPerLvl;

    public Blight(String statusEffectId, int startAmp, int bonusAmpPostHit, float bonusAmpPostHitPerLvl,
                  int maxAmp, float bonusMaxAmpPerLvl, int duration, int bonusDurationPerLvl,
                  int ampNeededForExtraEffect, String extraEffectId, int extraEffectAmp,
                  float bonusExtraEffectAmpPerLvl, int extraEffectDuration, int extraEffectDurationPerLvl
    ) {
        super(true, statusEffectId, startAmp, bonusAmpPostHit, bonusAmpPostHitPerLvl, maxAmp, bonusMaxAmpPerLvl, duration, bonusDurationPerLvl);
        this.ampNeededForExtraEffect = ampNeededForExtraEffect;
        this.extraEffectId = extraEffectId;
        this.extraEffectAmp = extraEffectAmp;
        this.bonusExtraEffectAmpPerLvl = bonusExtraEffectAmpPerLvl;
        this.extraEffectDuration = extraEffectDuration;
        this.extraEffectDurationPerLvl = extraEffectDurationPerLvl;
    }

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHit(stack, target, attacker);
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        Holder<MobEffect> statusEffect = WeaponUtil.parseStatusEffectId(this.statusEffectId);
        if (!target.hasEffect(statusEffect)) {
            return;
        }
        MobEffectInstance effect = target.getEffect(statusEffect);
        int needed = effect.getAmplifier();
        if (needed >= this.ampNeededForExtraEffect) {
            int amp = (int) (this.extraEffectAmp + this.bonusExtraEffectAmpPerLvl * lvl);
            int duration = this.extraEffectDuration + this.extraEffectDurationPerLvl * lvl;
            Holder<MobEffect> extraEffect = WeaponUtil.parseStatusEffectId(this.extraEffectId);
            target.addEffect(new MobEffectInstance(extraEffect, duration, amp));
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        List<Component> tooltip = new ArrayList<>(super.getTooltipAbilities(stack));
        Component prevEffect = WeaponUtil.parseStatusEffectId(this.statusEffectId).value().getDisplayName();
        Component newEffect = WeaponUtil.parseStatusEffectId(this.extraEffectId).value().getDisplayName();
        MutableComponent formattedPrev = prevEffect.copy().withStyle(ChatFormatting.LIGHT_PURPLE);
        MutableComponent formattedNew = newEffect.copy().withStyle(ChatFormatting.WHITE);
        tooltip.add(Component.translatable("tooltip.soulsweapons.blight.1", formattedPrev,
                this.ampNeededForExtraEffect, formattedNew).withStyle(ChatFormatting.GRAY));
        if (WeaponUtil.parseStatusEffectId(this.statusEffectId).equals(EffectRegistry.BLIGHT)) {
            tooltip.add(Component.translatable("tooltip.soulsweapons.blight.2").withStyle(ChatFormatting.DARK_GRAY));
        }
        return tooltip;
    }
}

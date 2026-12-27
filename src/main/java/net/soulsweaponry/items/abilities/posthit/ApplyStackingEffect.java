package net.soulsweaponry.items.abilities.posthit;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public class ApplyStackingEffect implements IAbility {

    public final boolean applyOnTarget;
    public final String statusEffectId;
    public final int startAmp;
    public final int bonusAmpPostHit;
    public final float bonusAmpPostHitPerLvl;
    public final int maxAmp;
    public final float bonusMaxAmpPerLvl;
    public final int duration;
    public final int bonusDurationPerLvl;

    public ApplyStackingEffect(boolean applyOnTarget, String statusEffectId, int startAmp,
                               int bonusAmpPostHit, float bonusAmpPostHitPerLvl,
                               int maxAmp, float bonusMaxAmpPerLvl,
                               int duration, int bonusDurationPerLvl
    ) {
        this.applyOnTarget = applyOnTarget;
        this.statusEffectId = statusEffectId;
        this.startAmp = startAmp;
        this.bonusAmpPostHit = bonusAmpPostHit;
        this.bonusAmpPostHitPerLvl = bonusAmpPostHitPerLvl;
        this.maxAmp = maxAmp;
        this.bonusMaxAmpPerLvl = bonusMaxAmpPerLvl;
        this.duration = duration;
        this.bonusDurationPerLvl = bonusDurationPerLvl;
    }

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        LivingEntity entity = this.applyOnTarget ? target : attacker;
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        Holder<MobEffect> statusEffect = WeaponUtil.parseStatusEffectId(this.statusEffectId);
        int duration = this.duration + this.bonusDurationPerLvl * lvl;
        if (entity.hasEffect(statusEffect)) {
            MobEffectInstance effect = entity.getEffect(statusEffect);
            int amp = effect.getAmplifier();
            int maxAmp = (int) (this.maxAmp + this.bonusMaxAmpPerLvl * lvl);
            int newAmp = (int) Math.min(maxAmp, amp + this.bonusAmpPostHit + this.bonusAmpPostHitPerLvl * lvl);
            entity.addEffect(new MobEffectInstance(statusEffect, duration, newAmp));
        } else {
            entity.addEffect(new MobEffectInstance(statusEffect, duration, this.startAmp));
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        Component text = WeaponUtil.parseStatusEffectId(this.statusEffectId).value().getDisplayName();
        MutableComponent formatted = text.copy().withStyle(ChatFormatting.LIGHT_PURPLE);
        return List.of(
                Component.translatable("tooltip.soulsweapons.tainted_edge").withStyle(ChatFormatting.LIGHT_PURPLE).withStyle(ChatFormatting.BOLD),
                Component.translatable("tooltip.soulsweapons.tainted_edge.1", formatted).withStyle(ChatFormatting.GRAY)
        );
    }
}

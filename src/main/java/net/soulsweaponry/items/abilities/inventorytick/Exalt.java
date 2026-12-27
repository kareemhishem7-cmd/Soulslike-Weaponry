package net.soulsweaponry.items.abilities.inventorytick;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record Exalt(float ampPerMissingHealthPercent, float bonusPerLvl, int maxAmp, float maxPerLvl, int duration) implements IAbility {

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        if (entity instanceof LivingEntity living) {
            if (living.isOnFire() && living.tickCount % 20 == 0) {
                living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, false, false));
            }
            if (living.getHealth() < living.getMaxHealth()) {
                int amp = this.getExaltAmplifier(living, stack);
                boolean visible = amp > 2 + this.maxPerLvl * WeaponUtil.getUpgradeLevel(stack);
                living.addEffect(new MobEffectInstance(EffectRegistry.EXALTED, this.duration, amp, false, visible));
            }
        }
    }

    public int getExaltAmplifier(LivingEntity user, ItemStack stack) {
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        float health = user.getHealth();
        float maxHealth = user.getMaxHealth();
        if (maxHealth <= 0f) {
            return 0;
        }
        float healthPct = (health / maxHealth) * 100f;
        float missingPct = 100f - healthPct;
        float rawAmp = missingPct * (this.ampPerMissingHealthPercent + this.bonusPerLvl * lvl);

        int amp = (int) Math.floor(rawAmp);
        int maxAmp = (int) (this.maxAmp + this.maxPerLvl * lvl);
        if (amp < 0) amp = 0;
        if (amp > maxAmp) amp = maxAmp;

        return amp;
    }


    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.exalt").withStyle(ChatFormatting.RED),
                Component.translatable("tooltip.soulsweapons.exalt.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.exalt.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.exalt.3").withStyle(ChatFormatting.GRAY)
        );
    }
}

package net.soulsweaponry.items.abilities.posthit;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.ComponentRegistry;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;

public record BladeDance(float bonusDamagePerAmp, float bonusAttackSpeedPerAmp, int maxBladeDanceAmp,
                         BiConsumer<LivingEntity, ItemStack> onMaxStacksEffects,
                         int maxStacksMinCooldown, int maxStacksCooldown, int maxStacksReducedCooldownPerLvl
) implements IAbility {

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        int amp = attacker.hasEffect(EffectRegistry.BLADE_DANCE) ? attacker.getEffect(EffectRegistry.BLADE_DANCE).getAmplifier() + 1 : 0;
        amp = Math.min(amp, this.maxBladeDanceAmp);
        attacker.addEffect(new MobEffectInstance(EffectRegistry.BLADE_DANCE, 160, amp));
        if (!WeaponUtil.isFightModLoaded() && amp == this.maxBladeDanceAmp) {
            int counter = Optional.ofNullable(stack.get(ComponentRegistry.BLADE_DANCE_POST_HIT_COUNTER)).orElse(0);
            stack.set(ComponentRegistry.BLADE_DANCE_POST_HIT_COUNTER, counter + 1);
            if (Optional.ofNullable(stack.get(ComponentRegistry.BLADE_DANCE_POST_HIT_COUNTER)).orElse(0) >= 3) {
                double damage = attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);
                for (Entity entity : attacker.level().getEntities(attacker, attacker.getBoundingBox().inflate(2D, 1D, 2D))) {
                    if (entity instanceof LivingEntity living) {
                        living.hurt(attacker.damageSources().mobAttack(attacker), (float) damage);
                    }
                }
                for (int i = 0; i < 360; i += 30) {
                    float r = 2f;
                    double x0 = attacker.getX();
                    double z0 = attacker.getZ();
                    double x = x0 + r * Math.cos(i * Math.PI / 180);
                    double z = z0 + r * Math.sin(i * Math.PI / 180);
                    ParticleHandler.singleParticle(attacker.level(), ParticleTypes.SWEEP_ATTACK, x, attacker.getY(0.5f), z, 0, 0, 0);
                }
                stack.set(ComponentRegistry.BLADE_DANCE_POST_HIT_COUNTER, 0);
            }
        }
    }

    public void updateBladeDanceItem(ItemStack stack, int effectAmplifier) {
        float damage = WeaponUtil.getBaseAttackDamage(stack);
        float attackSpeed = WeaponUtil.getBaseAttackSpeed(stack);
        effectAmplifier += 1;
        damage += this.bonusDamagePerAmp * effectAmplifier;
        attackSpeed += this.bonusAttackSpeedPerAmp * effectAmplifier;
        WeaponUtil.modifyStackAttributes(stack, damage, attackSpeed);
    }

    /**
     * Resets the item back to original stats.
     */
    public void resetBladeDanceItem(ItemStack stack) {
        this.updateBladeDanceItem(stack, -1);
    }

    public int totalMaxStacksEffectCooldown(ItemStack stack) {
        return Math.max(this.maxStacksMinCooldown(), this.maxStacksCooldown()
                - this.maxStacksReducedCooldownPerLvl() * WeaponUtil.getUpgradeLevel(stack));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        if (entity instanceof LivingEntity living) {
            int amp = -1;
            var inst = living.getEffect(EffectRegistry.BLADE_DANCE);
            if (inst != null) {
                amp = inst.getAmplifier();
            }
            updateBladeDanceItem(stack, amp);
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        int cooldown = this.totalMaxStacksEffectCooldown(stack);
        List<Component> tooltip = new ArrayList<>(List.of(
                Component.translatable("tooltip.soulsweapons.blade_dance").withStyle(ChatFormatting.GOLD),
                Component.translatable("tooltip.soulsweapons.blade_dance.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.blade_dance.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.blade_dance.3").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.blade_dance.4").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.blade_dance.5", this.maxBladeDanceAmp).withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.blade_dance.6", Mth.floor(cooldown / 20f)).withStyle(ChatFormatting.GRAY)
        ));
        if (!WeaponUtil.isFightModLoaded()) {
            tooltip.add(Component.translatable("tooltip.soulsweapons.blade_dance.7").withStyle(ChatFormatting.GRAY));
        }
        return tooltip;
    }
}

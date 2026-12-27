package net.soulsweaponry.items.abilities.inventorytick;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.util.WeaponUtil;

import java.util.*;

public class FlipEffects implements IAbility {

    /**
     * Will contain harmful effects as the key, and the opposite beneficial effect as value
     */
    private static final HashMap<Holder<MobEffect>, Holder<MobEffect>> FLIPPABLE_EFFECTS = new HashMap<>();
    private final float newEffectDurationMod;
    private final float newEffectAmpMod;
    private final int minCooldown;
    private final int cooldown;
    private final int reducedCooldownPerLvl;

    public FlipEffects(
            float newEffectDurationMod, float newEffectAmpMod, int minCooldown, int cooldown, int reducedCooldownPerLvl
    ) {
        this.newEffectDurationMod = newEffectDurationMod;
        this.newEffectAmpMod = newEffectAmpMod;
        this.minCooldown = minCooldown;
        this.cooldown = cooldown;
        this.reducedCooldownPerLvl = reducedCooldownPerLvl;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        if (entity instanceof Player player && !this.isCoolingDown(player, stack)) {
            this.flipEffects(player, stack);
        }
    }

    private void flipEffects(Player player, ItemStack stack) {
        List<MobEffectInstance> statusEffectsCopy = new ArrayList<>(player.getActiveEffects());
        List<Holder<MobEffect>> effectsToRemove = new ArrayList<>();
        boolean triggered = false;
        for (MobEffectInstance instance : statusEffectsCopy) {
            Holder<MobEffect> effect = instance.getEffect();
            if (effect.value().getCategory() == MobEffectCategory.HARMFUL) {
                int duration = (int) (instance.getDuration() * this.newEffectDurationMod);
                int amplifier = (int) (instance.getAmplifier() * this.newEffectAmpMod);
                Holder<MobEffect> newEffect = FLIPPABLE_EFFECTS.get(instance.getEffect());
                if (newEffect == null) {
                    newEffect = MobEffects.REGENERATION;
                }
                effectsToRemove.add(effect);
                triggered = true;
                player.addEffect(new MobEffectInstance(newEffect, duration, amplifier));
            }
        }
        for (Holder<MobEffect> effectToRemove : effectsToRemove) {
            player.removeEffect(effectToRemove);
        }
        if (triggered && !player.isCreative()) {
            this.applyItemCooldown(stack, player, Math.max(this.minCooldown, this.cooldown - this.reducedCooldownPerLvl * WeaponUtil.getUpgradeLevel(stack)));
        }
    }

    static {
        FLIPPABLE_EFFECTS.put(MobEffects.MOVEMENT_SLOWDOWN, MobEffects.MOVEMENT_SPEED);
        FLIPPABLE_EFFECTS.put(MobEffects.DIG_SLOWDOWN, MobEffects.DIG_SPEED);
        FLIPPABLE_EFFECTS.put(MobEffects.WEAKNESS, MobEffects.DAMAGE_BOOST);
        FLIPPABLE_EFFECTS.put(MobEffects.BLINDNESS, MobEffects.NIGHT_VISION);
        FLIPPABLE_EFFECTS.put(MobEffects.HUNGER, MobEffects.SATURATION);
        FLIPPABLE_EFFECTS.put(MobEffects.LEVITATION, MobEffects.SLOW_FALLING);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.effect_reversal").withStyle(ChatFormatting.DARK_AQUA),
                Component.translatable("tooltip.soulsweapons.effect_reversal.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.effect_reversal.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.effect_reversal.3").withStyle(ChatFormatting.DARK_GRAY)
        );
    }
}

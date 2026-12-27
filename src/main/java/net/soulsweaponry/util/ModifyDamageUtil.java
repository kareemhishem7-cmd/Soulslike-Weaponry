package net.soulsweaponry.util;

import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entity.projectile.arrow.TrueDamageArrow;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.items.abilities.bonusdamage.BonusCritHitDamage;
import net.soulsweaponry.items.abilities.posthit.Permafrost;
import net.soulsweaponry.registry.DamageSourceRegistry;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.SoundRegistry;

import java.util.Optional;

public class ModifyDamageUtil {

    /**
     * Modifies the damage taken after other calculations to the given entity, mainly called in {@code LivingEntityMixin} class
     * in {@code modifyAppliedDamage} method.
     * @param entity Entity to modify damage on
     * @param newAmount Amount to be modified
     * @param source Damage source
     * @return new damage amount to be taken
     */
    public static float modifyDamageTakenTail(LivingEntity entity, float newAmount, DamageSource source) {
        if (entity.hasEffect(EffectRegistry.DECAY)) {
            boolean immune = true;
            for (ItemStack stack : entity.getArmorSlots()) {
                immune = isDecayImmune(stack);
            }
            if (!immune) {
                for (ItemStack stack : entity.getHandSlots()) {
                    immune = isDecayImmune(stack);
                }
            }
            if (!immune) {
                int amplifier = entity.getEffect(EffectRegistry.DECAY).getAmplifier();
                float amountAdded = newAmount * ((amplifier + 1) * 0.2f);
                newAmount += amountAdded;
            }
        }
        if ((source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC)) && entity.hasEffect(EffectRegistry.MAGIC_RESISTANCE)) {
            int amplifier = entity.getEffect(EffectRegistry.MAGIC_RESISTANCE).getAmplifier();
            float amountReduced = newAmount * ((amplifier + 1)*.2f);
            newAmount -= amountReduced;
        }
        if (entity.hasEffect(EffectRegistry.POSTURE_BREAK) && !source.is(DamageTypeTags.IS_PROJECTILE)) {
            int amplifier = entity.getEffect(EffectRegistry.POSTURE_BREAK).getAmplifier();
            float baseAdded = entity instanceof Player ? ConfigConstructor.posture_break_player_damage_per_amp : ConfigConstructor.posture_break_damage_per_amp;
            float totalAdded = baseAdded * (amplifier + 1) + ConfigConstructor.posture_break_percent_health_damage * entity.getMaxHealth();
            if (source.getEntity() instanceof LivingEntity living) {
                Optional<BonusCritHitDamage> op = IHasAbilities.getAbility(living.getItemInHand(InteractionHand.MAIN_HAND), BonusCritHitDamage.class);
                if (op.isPresent()) {
                    totalAdded += (float) (totalAdded * op.get().percentBonus());
                }
            }
            newAmount += totalAdded;
            entity.level().playSound(null, entity.blockPosition(), SoundRegistry.CRIT_HIT_EVENT, SoundSource.HOSTILE, .5f, 1f);
            entity.removeEffect(EffectRegistry.POSTURE_BREAK);
            if (entity.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) entity.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            if (entity.hasEffect(MobEffects.WEAKNESS)) entity.removeEffect(MobEffects.WEAKNESS);
            if (entity.hasEffect(MobEffects.DIG_SLOWDOWN)) entity.removeEffect(MobEffects.DIG_SLOWDOWN);
            if (entity.hasEffect(EffectRegistry.FREEZING)) {
                int amp = entity.getEffect(EffectRegistry.FREEZING).getAmplifier();
                Permafrost.iceExplosion(entity.level(), entity.blockPosition(), entity, (amp + 1) * 1.5f, amp);
                entity.removeEffect(EffectRegistry.FREEZING);
            }
        }
        if (entity.hasEffect(EffectRegistry.BLIGHT) && entity.getArmorValue() > 0) {
            int amplifier = entity.getEffect(EffectRegistry.BLIGHT).getAmplifier() + 1; // ln(0) does not end well!
            int armorValue = entity.getArmorValue();
            // Original value increases in % based on f(x) = (ln(x) * y) / 6, where x is the amplifier level, y is the armor of the target.
            float increase = (float) (newAmount * (((Math.log(amplifier) * armorValue) / 6f) / 10f));
            newAmount += increase;
        }
        if (source.getDirectEntity() instanceof TrueDamageArrow projectile) {
            float trueDamage = projectile.getTrueDamage();
            newAmount += entity instanceof Player ? trueDamage * ConfigConstructor.kraken_slayer_player_true_damage_taken_modifier : trueDamage;
        }
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = entity.getItemInHand(hand);
            if (stack.getItem() instanceof IHasAbilities hasAbilities) {
                for (IAbility ability : hasAbilities.getAbilities()) {
                    newAmount = ability.modifyUserDamageTaken(entity, newAmount, source, stack, hand);
                }
            }
            if (source.getEntity() instanceof LivingEntity attacker) {
                ItemStack stackAttacker = attacker.getItemInHand(hand);
                if (stackAttacker.getItem() instanceof IHasAbilities hasAbilities) {
                    for (IAbility ability : hasAbilities.getAbilities()) {
                        newAmount = ability.modifyTargetDamageTaken(entity, newAmount, source, stack, attacker, hand);
                    }
                }
            }
        }
        return newAmount;
    }

    private static boolean isDecayImmune(ItemStack stack) {
        boolean immune = false;
        if (stack.getItem() instanceof IHasAbilities hasAbilities) {
            immune = hasAbilities.getAbilities().stream().anyMatch(a -> a.getStatusEffectsImmuneTo().contains(EffectRegistry.DECAY));
        }
        return immune;
    }
}

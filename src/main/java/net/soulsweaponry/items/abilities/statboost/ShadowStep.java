package net.soulsweaponry.items.abilities.statboost;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

/**
 * Post hit will give the player Shadow Step effect, granting movement speed and boosting the damage to the item
 * that has this ability.
 * @param baseBonusDamage
 * @param bonusDamagePerAmp bonus damage per Shadow Step amplifier
 * @param shadowStepTicks
 * @param shadowStepBaseAmp
 * @param bonusAmpPerLvl
 * @param minCooldown
 * @param cooldown
 * @param reducedCooldownPerLvl
 */
public record ShadowStep(float baseBonusDamage, float bonusDamagePerAmp, int shadowStepTicks, int shadowStepBaseAmp, float bonusAmpPerLvl, int minCooldown, int cooldown, int reducedCooldownPerLvl) implements IAbility {

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player && !this.isCoolingDown(player, stack)) {
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            attacker.addEffect(new MobEffectInstance(EffectRegistry.SHADOW_STEP, this.shadowStepTicks,
                    (int) (this.shadowStepBaseAmp + this.bonusAmpPerLvl * lvl)));
            this.applyItemCooldown(stack.getItem(), player,
                    Math.max(this.minCooldown, this.cooldown - this.reducedCooldownPerLvl * lvl));
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        float damage = WeaponUtil.getBaseAttackDamage(stack);
        float attackSpeed = WeaponUtil.getBaseAttackSpeed(stack);
        if (entity instanceof LivingEntity living && living.hasEffect(EffectRegistry.SHADOW_STEP)) {
            int amp = living.getEffect(EffectRegistry.SHADOW_STEP).getAmplifier();
            damage += this.baseBonusDamage + this.bonusDamagePerAmp * amp;
        }
        WeaponUtil.modifyStackAttributes(stack, damage, attackSpeed);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        String seconds = String.valueOf(Mth.floor((float) this.shadowStepTicks * 0.05f));
        return List.of(
                Component.translatable("tooltip.soulsweapons.early_combat").withStyle(ChatFormatting.AQUA),
                Component.translatable("tooltip.soulsweapons.early_combat_description_1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.early_combat_description_2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.early_combat_description_3")
                        .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC).append(Component.literal(seconds).withStyle(ChatFormatting.AQUA))
        );
    }
}

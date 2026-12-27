package net.soulsweaponry.items.abilities.posthit;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

/**
 * @param killTriggerCap health cap before switching up one shot chance numbers
 * @param killChanceOverCap one shot chance over the killTriggerCap
 * @param killChanceUnderCap one shot chance under the killTriggerCap
 * @param missingHealthTriggerCap health cap before switching up missing health bonus damage chance numbers
 * @param missingHealthChanceOverCap chance to do bonus damage based on targets missing health over cap
 * @param missingHealthChanceUnderCap chance to do bonus damage based on targets missing health under cap
 * @param missingHealthMod bonus damage based on targets missing health
 * @param missingHealthPlayerMod bonus damage based on targets missing health if the target is a player
 * @param missingHealthMaxBonus max bonus damage the missing health bonus can deal
 */
public record FinalWounds(float killTriggerCap, float killChanceOverCap, float killChanceUnderCap, float missingHealthTriggerCap,
                          float missingHealthChanceOverCap, float missingHealthChanceUnderCap, float missingHealthMod, float missingHealthPlayerMod,
                          float missingHealthMaxBonus) implements IAbility {

    private static final List<EntityType<?>> NO_KILL_ENTITIES = WeaponUtil.getEntityListOffArray(ConfigConstructor.mehrunes_razor_no_instakill_entity_blacklist);

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!NO_KILL_ENTITIES.contains(target.getType())) {
            double rand = attacker.getRandom().nextDouble();
            float ratio = target.getMaxHealth() >= this.killTriggerCap ? this.killChanceOverCap : this.killChanceUnderCap;
            if (rand <= ratio) {
                target.kill();
            }
        }
    }

    @Override
    public float getBonusAttackDamage(Entity target, float baseAttackDamage, DamageSource damageSource) {
        if (target instanceof LivingEntity living && damageSource.getEntity() instanceof LivingEntity attacker) {
            float ratio = living.getMaxHealth() >= this.missingHealthTriggerCap ? this.missingHealthChanceOverCap : this.missingHealthChanceUnderCap;
            if (attacker.getRandom().nextDouble() <= ratio) {
                double missing = living.getMaxHealth() - living.getHealth();
                return (float) Math.min(
                        missing * (target instanceof Player ? this.missingHealthPlayerMod : this.missingHealthMod),
                        this.missingHealthMaxBonus
                );
            }
        }
        return 0;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.final_wounds").withStyle(ChatFormatting.DARK_PURPLE),
                Component.translatable("tooltip.soulsweapons.final_wounds.1", String.format("%.1f", ConfigConstructor.mehrunes_razor_missing_health_chance_under_health_cap * 100) + "%").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.final_wounds.2", ConfigConstructor.mehrunes_razor_missing_health_max_bonus_damage).withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.final_wounds.3", String.format("%.1f", ConfigConstructor.mehrunes_razor_missing_health_chance_over_health_cap * 100) + "%", ConfigConstructor.mehrunes_razor_missing_health_trigger_cap).withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.final_wounds.4", String.format("%.2f", ConfigConstructor.mehrunes_razor_kill_chance_under_health_cap * 100) + "%").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.final_wounds.5", String.format("%.2f", ConfigConstructor.mehrunes_razor_kill_chance_over_health_cap * 100) + "%", ConfigConstructor.mehrunes_razor_kill_trigger_cap).withStyle(ChatFormatting.DARK_GRAY)
        );
    }
}

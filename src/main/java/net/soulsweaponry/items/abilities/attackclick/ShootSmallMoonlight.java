package net.soulsweaponry.items.abilities.attackclick;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.entity.projectile.MoonlightProjectile;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.*;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record ShootSmallMoonlight(
        float projectileSpeed, float damage, float bonusDamagePerLvl, float bonusDamagePerEffectAmp,
        int minCooldown, int cooldown, float reducedCooldownPerLvl, int cooldownWithEffect
) implements IAbility {

    @Override
    public void onAttackClickServer(ServerLevel world, ItemStack stack, Player player) {
        if (!this.isCoolingDown(player, stack)) {
            //Damaging the itemstack messes with Better Combat, therefore postHit damages weapon twice instead
            boolean hasEffect = player.hasEffect(EffectRegistry.MOON_HERALD);
            int amp = hasEffect ? player.getEffect(EffectRegistry.MOON_HERALD).getAmplifier() + 1 : 0;
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            this.shootMoonlight(world, stack, player, amp, lvl);
            world.playSound(null, player.blockPosition(), SoundRegistry.MOONLIGHT_SMALL_EVENT, SoundSource.PLAYERS, 1f, 1f);
            player.swing(InteractionHand.MAIN_HAND, true);
            int cooldown = hasEffect ? this.cooldownWithEffect : (int) Math.max(this.minCooldown, this.cooldown - this.reducedCooldownPerLvl * lvl);
            this.applyItemCooldownNoCheck(stack, player, player.isCreative() ? 5 : cooldown);
        }
    }

    public void shootMoonlight(ServerLevel world, ItemStack stack, Player player, int amp, int lvl) {
        float damage = this.damage + this.bonusDamagePerLvl * lvl;
        damage += this.bonusDamagePerEffectAmp * amp;
        MoonlightProjectile projectile = new MoonlightProjectile(EntityRegistry.MOONLIGHT_ENTITY_TYPE, world, player, stack);
        projectile.setAgeAndPoints(15, 30, (byte) 1);
        projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, this.projectileSpeed, 0f);
        projectile.setBaseDamage(damage);
        world.addFreshEntity(projectile);
    }

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, LivingEntity.getSlotForHand(attacker.getUsedItemHand()));
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.moonlight").withStyle(ChatFormatting.AQUA),
                Component.translatable("tooltip.soulsweapons.moonlight_attack.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.moonlight_attack.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.moonlight_attack.3").withStyle(ChatFormatting.GRAY)
        );
    }
}

package net.soulsweaponry.items.abilities.stoppedusing;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.entity.projectile.noclip.MoonveilWave;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.items.abilities.stoppedusing.sneaking.MoonveilVertical;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.ArrayList;
import java.util.List;

public record MoonveilHorizontal(int maxAge, float baseDamage, float bonusDamagePerLvl, int minCooldown, int cooldown, int reducedCooldownPerLvl) implements IChargeToUse {

    @Override
    public void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (user instanceof Player player && !player.getCooldowns().isOnCooldown(stack.getItem()) && !world.isClientSide()) {
            if (ticksUsed >= 10) {
                int lvl = WeaponUtil.getUpgradeLevel(stack);
                MoonveilWave entity = new MoonveilWave(world, user, this.maxAge);
                entity.setAreaParticle(ParticleRegistry.MOONVEIL_PARTICLE);
                entity.setAreaParticleCount((byte) 15);
                entity.setDespawnParticleCount(40);
                entity.setDespawnParticle(ParticleRegistry.BLUE_FLAME);
                entity.setPosRaw(player.getX(), player.getEyeY() - 0.3f, player.getZ());
                entity.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.0f, 1.0F);
                entity.setBaseDamage(this.baseDamage + this.bonusDamagePerLvl * lvl);
                world.addFreshEntity(entity);
                world.playSound(null, user.blockPosition(), SoundRegistry.MOONVEIL_HORIZONTAL, SoundSource.PLAYERS, 1f, 1f);
                stack.hurtAndBreak(3, player, WeaponUtil.getActiveHandSlot(player));
                this.applyItemCooldown(stack.getItem(), player, Math.max(this.minCooldown, this.cooldown - this.reducedCooldownPerLvl * lvl));
            }
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        List<Component> tooltip = new ArrayList<>();
        if (IHasAbilities.getAbility(stack, MoonveilVertical.class).isEmpty()) {
            MoonveilVertical.applyMoonveilWaveTooltip(tooltip);
        }
        return tooltip;
    }
}

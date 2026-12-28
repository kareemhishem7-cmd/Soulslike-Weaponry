package net.soulsweaponry.items.abilities.stoppedusing.sneaking;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.entity.projectile.noclip.MoonveilWave;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.ArrayList;
import java.util.List;

public record MoonveilVertical(int maxAge, float baseDamage, float bonusDamagePerLvl, int minCooldown, int cooldown, int reducedCooldownPerLvl) implements ISneakChargeToUse {

    @Override
    public void sneakingOnStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (user instanceof Player player && !player.getCooldowns().isOnCooldown(stack.getItem()) && !world.isClientSide()) {
            if (ticksUsed >= 10) {
                int lvl = WeaponUtil.getUpgradeLevel(stack);
                MoonveilWave entity = new MoonveilWave(EntityRegistry.MOONVEIL_VERTICAL, world, user, this.maxAge);
                entity.setAreaParticle(ParticleRegistry.MOONVEIL_PARTICLE);
                entity.setAreaParticleCount((byte) 10);
                entity.setDespawnParticle(ParticleRegistry.BLUE_FLAME);
                entity.setPosRaw(player.getX(), player.getEyeY() - 1f, player.getZ());
                entity.setDespawnParticleCount(40);
                entity.setModelRotationX(90);
                entity.setModelTranslationY(1f);
                entity.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1f, 1.0F);
                entity.setBaseDamage(this.baseDamage + this.bonusDamagePerLvl * lvl);
                world.addFreshEntity(entity);
                world.playSound(null, user.blockPosition(), SoundRegistry.MOONVEIL_VERTICAL, SoundSource.PLAYERS, 1f, 1f);
                stack.hurtAndBreak(3, player, WeaponUtil.getActiveHandSlot(player));
                this.applyItemCooldown(stack.getItem(), player, Math.max(this.minCooldown, this.cooldown - this.reducedCooldownPerLvl * lvl));
            }
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        List<Component> tooltip = new ArrayList<>();
        applyMoonveilWaveTooltip(tooltip);
        return tooltip;
    }

    public static void applyMoonveilWaveTooltip(List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.soulsweapons.transient_moonlight").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.soulsweapons.transient_moonlight.1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.soulsweapons.transient_moonlight.2").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.soulsweapons.transient_moonlight.3").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.soulsweapons.transient_moonlight.4").withStyle(ChatFormatting.GRAY));
    }
}

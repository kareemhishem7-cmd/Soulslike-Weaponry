package net.soulsweaponry.items.abilities.stoppedusing;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.entity.projectile.noclip.GhostGlaiveEntity;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record ThrowGhostGlaive(float projectileDamage, float bonusDamagePerLvl,
                               float projectileSpeed, int postureLoss, int maxProjectileAge,
                               int minCooldown, int cooldown, int reducedCooldownPerLvl
) implements IChargeToUse {

    @Override
    public void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (user instanceof Player playerEntity) {
            if (ticksUsed >= 10) {
                stack.hurtAndBreak(3, playerEntity, WeaponUtil.getActiveHandSlot(playerEntity));
                GhostGlaiveEntity entity = new GhostGlaiveEntity(world, playerEntity, this.maxProjectileAge);
                entity.setBaseDamage(this.projectileDamage + WeaponUtil.getUpgradeLevel(stack) * this.bonusDamagePerLvl);
                entity.setPosRaw(playerEntity.getX(), playerEntity.getEyeY() - 0.3f, playerEntity.getZ());
                entity.shootFromRotation(playerEntity, playerEntity.getXRot(), playerEntity.getYRot(), 0.0F, this.projectileSpeed, 1.0F);
                entity.setPostureLoss(this.postureLoss);
                world.addFreshEntity(entity);
                world.playSound(playerEntity, playerEntity.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1f, .5f);
                this.applyItemCooldown(stack.getItem(), playerEntity, Math.max(this.minCooldown, this.cooldown - WeaponUtil.getUpgradeLevel(stack) * this.reducedCooldownPerLvl));
            }
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.ghost_glaive").withStyle(ChatFormatting.YELLOW),
                Component.translatable("tooltip.soulsweapons.ghost_glaive.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.ghost_glaive.2", this.postureLoss).withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.ghost_glaive.3").withStyle(ChatFormatting.GRAY)
        );
    }
}

package net.soulsweaponry.items.abilities.stoppedusing;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.entity.projectile.DraupnirSpearEntity;
import net.soulsweaponry.items.abilities.abilitykeybind.ExplodeSavedEntities;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record ThrowDraupnirSpear(float projectileSpeed, int minCooldown, int cooldown, int reducedCooldownPerLvl) implements IChargeToUse {

    @Override
    public void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (user instanceof Player playerEntity && !this.isCoolingDown(playerEntity, stack) && ticksUsed >= 10) {
            DraupnirSpearEntity entity = new DraupnirSpearEntity(world, playerEntity, stack);
            entity.shootFromRotation(playerEntity, playerEntity.getXRot(), playerEntity.getYRot(), 0.0F, this.projectileSpeed, 1.0F);
            entity.pickup = AbstractArrow.Pickup.DISALLOWED;
            world.addFreshEntity(entity);
            world.playSound(null, entity, SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
            ExplodeSavedEntities.saveEntityOnItem(stack, entity);
            this.applyItemCooldown(stack.getItem(), playerEntity, this.getScaledCooldownThrow(stack));
            stack.hurtAndBreak(1, playerEntity, WeaponUtil.getActiveHandSlot(playerEntity));
        }
    }

    private int getScaledCooldownThrow(ItemStack stack) {
        return Math.max(this.minCooldown, this.cooldown - WeaponUtil.getUpgradeLevel(stack) * this.reducedCooldownPerLvl);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.spear_arsenal").withStyle(ChatFormatting.GOLD),
                Component.translatable("tooltip.soulsweapons.spear_arsenal.1").withStyle(ChatFormatting.GRAY)
        );
    }
}

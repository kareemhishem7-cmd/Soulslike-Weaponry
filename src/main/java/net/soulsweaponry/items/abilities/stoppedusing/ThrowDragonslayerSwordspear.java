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
import net.soulsweaponry.entity.projectile.DragonslayerSwordspearEntity;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record ThrowDragonslayerSwordspear(float speed, int minCooldown, int cooldown, int reducedCooldownPerLvl, float rainingCooldownMod) implements IChargeToUse {

    @Override
    public void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (user instanceof Player playerEntity) {
            if (ticksUsed >= 10) {
                stack.hurtAndBreak(1, playerEntity, WeaponUtil.getActiveHandSlot(playerEntity));
                DragonslayerSwordspearEntity entity = new DragonslayerSwordspearEntity(world, playerEntity, stack);
                entity.shootFromRotation(playerEntity, playerEntity.getXRot(), playerEntity.getYRot(), 0.0F, this.speed, 1.0F);
                entity.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                world.addFreshEntity(entity);
                world.playSound(null, entity, SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
                this.applyItemCooldown(stack.getItem(), playerEntity, this.getScaledCooldownThrow(world, stack));
            }
        }
    }

    private int getScaledCooldownThrow(Level world, ItemStack stack) {
        return (int) Math.max(this.minCooldown, (this.cooldown - WeaponUtil.getUpgradeLevel(stack) * this.reducedCooldownPerLvl) * (world.isRaining() ? this.rainingCooldownMod : 1f));
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.throw_dragonslayer_swordspear").withStyle(ChatFormatting.GOLD),
                Component.translatable("tooltip.soulsweapons.throw_dragonslayer_swordspear.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.throw_dragonslayer_swordspear.2").withStyle(ChatFormatting.GRAY)
        );
    }
}

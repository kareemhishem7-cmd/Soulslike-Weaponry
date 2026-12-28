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
import net.soulsweaponry.entity.projectile.CometSpearEntity;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record ThrowCometSpear(float speed, int minCooldown, int cooldown, int reducedCooldownPerLvl) implements IChargeToUse {

    @Override
    public void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (user instanceof Player playerEntity) {
            if (ticksUsed >= 10) {
                int level = WeaponUtil.getUpgradeLevel(stack);
                stack.hurtAndBreak(2, playerEntity, WeaponUtil.getActiveHandSlot(playerEntity));
                this.applyItemCooldown(stack.getItem(), playerEntity,
                        Math.max(this.minCooldown, this.cooldown - level * this.reducedCooldownPerLvl));

                CometSpearEntity entity = new CometSpearEntity(world, playerEntity, stack);
                entity.shootFromRotation(playerEntity, playerEntity.getXRot(), playerEntity.getYRot(), 0.0F, this.speed, 1.0F);
                entity.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                world.addFreshEntity(entity);
                world.playSound(null, entity, SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
            }
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.throw_comet_spear").withStyle(ChatFormatting.GOLD),
                Component.translatable("tooltip.soulsweapons.throw_comet_spear.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.throw_comet_spear.2").withStyle(ChatFormatting.GRAY)
        );
    }
}

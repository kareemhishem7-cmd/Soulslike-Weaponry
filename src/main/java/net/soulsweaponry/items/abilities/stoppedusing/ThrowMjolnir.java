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
import net.soulsweaponry.entity.projectile.MjolnirProjectile;
import net.soulsweaponry.util.WeaponUtil;

import java.util.ArrayList;
import java.util.List;

public record ThrowMjolnir(float baseVelocity, float bonusVelocityPerLvl) implements IChargeToUse {

    @Override
    public void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (user instanceof Player player && ticksUsed >= 10) {
            MjolnirProjectile projectile = new MjolnirProjectile(world, player, stack);
            projectile.saveOnPlayer(player);
            projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, this.baseVelocity + WeaponUtil.getUpgradeLevel(stack) * this.bonusVelocityPerLvl, 1.0f);
            projectile.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            world.addFreshEntity(projectile);
            world.playSound(null, projectile, SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0f, 1.0f);
            if (!player.getAbilities().instabuild) {
                player.getInventory().removeItem(stack);
            }
            stack.hurtAndBreak(3, player, WeaponUtil.getActiveHandSlot(player));
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(Component.translatable("tooltip.soulsweapons.mjolnir_throw").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
        tooltip.add(Component.translatable("tooltip.soulsweapons.mjolnir_throw.1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.soulsweapons.mjolnir_throw.2").withStyle(ChatFormatting.GRAY));
        ThrowLeviathanAxe.appendReturningTooltip(tooltip);
        return tooltip;
    }
}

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
import net.soulsweaponry.client.registry.KeyBindRegistry;
import net.soulsweaponry.entity.projectile.LeviathanAxeEntity;
import net.soulsweaponry.util.WeaponUtil;

import java.util.ArrayList;
import java.util.List;

public record ThrowLeviathanAxe(float baseSpeed, float speedPerLvl) implements IChargeToUse {

    @Override
    public void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (user instanceof Player playerEntity) {
            if (ticksUsed >= 10) {
                stack.hurtAndBreak(3, playerEntity, WeaponUtil.getActiveHandSlot(playerEntity));
                LeviathanAxeEntity entity = new LeviathanAxeEntity(world, user, stack);
                entity.saveOnPlayer(playerEntity);
                float speed = WeaponUtil.getUpgradeLevel(stack) * this.speedPerLvl;
                entity.shootFromRotation(playerEntity, playerEntity.getXRot(), playerEntity.getYRot(), 0.0F, this.baseSpeed + speed, 1.0F);
                entity.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                world.addFreshEntity(entity);
                world.playSound(playerEntity, playerEntity.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1f, .5f);
                if (!playerEntity.getAbilities().instabuild) {
                    playerEntity.getInventory().removeItem(stack);
                }
            }
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(Component.translatable("tooltip.soulsweapons.heavy_throw").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.translatable("tooltip.soulsweapons.heavy_throw_description").withStyle(ChatFormatting.GRAY));
        appendReturningTooltip(tooltip);
        return tooltip;
    }

    public static void appendReturningTooltip(List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.soulsweapons.returning").withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.translatable("tooltip.soulsweapons.returning_description_1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.soulsweapons.returning_description_2").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.soulsweapons.returning_description_3").append(KeyBindRegistry.returnThrownWeapon.getTranslatedKeyMessage()).withStyle(ChatFormatting.DARK_GRAY));
    }
}

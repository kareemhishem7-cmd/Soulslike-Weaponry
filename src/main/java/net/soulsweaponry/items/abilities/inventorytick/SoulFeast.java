package net.soulsweaponry.items.abilities.inventorytick;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.util.IAnimatedDeath;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record SoulFeast(float range, float bonusRangePerLvl, float heal, float healPerLvl) implements IAbility {

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        if (entity instanceof Player player) {
            if (player.level().isClientSide()) {
                return;
            }
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            float range = this.range + this.bonusRangePerLvl * lvl;
            float heal = this.heal + this.healPerLvl * lvl;
            for (Entity target : player.level().getEntities(player, player.getBoundingBox().inflate(range))) { //TODO IAnimatedDeaths can be remade
                if (target instanceof LivingEntity living && living.isDeadOrDying() && (living instanceof IAnimatedDeath animatedDeath ? animatedDeath.getDeathTicks() == 1 : living.deathTime == 1)) {
                    player.heal(heal);
                }
            }
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.soul_feast").withStyle(ChatFormatting.RED),
                Component.translatable("tooltip.soulsweapons.soul_feast.1").withStyle(ChatFormatting.GRAY)
        );
    }
}

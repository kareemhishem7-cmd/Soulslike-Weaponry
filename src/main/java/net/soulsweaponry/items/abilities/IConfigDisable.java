package net.soulsweaponry.items.abilities;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.config.ConfigConstructor;

public interface IConfigDisable {

    boolean isDisabled(ItemStack stack);

    default void notifyDisabled(LivingEntity user) {
        if (ConfigConstructor.inform_player_about_disabled_use) {
            if (user instanceof Player player) {
                player.displayClientMessage(Component.translatableWithFallback("soulsweapons.weapon.useDisabled","This item is disabled"), true);
            } else {
                user.sendSystemMessage(Component.translatableWithFallback("soulsweapons.weapon.useDisabled","This item is disabled"));
            }
        }
    }

    default void notifyDisabledBossRespawning(LivingEntity user) {
        if (ConfigConstructor.inform_player_about_disabled_boss_respawning) {
            if (user instanceof Player player) {
                player.displayClientMessage(Component.translatableWithFallback("soulsweapons.weapon.bossRespawnDisabled","This boss respawn mechanic has been disabled!"), true);
            } else {
                user.sendSystemMessage(Component.translatableWithFallback("soulsweapons.weapon.bossRespawnDisabled","This boss respawn mechanic has been disabled!"));
            }
        }
    }
}
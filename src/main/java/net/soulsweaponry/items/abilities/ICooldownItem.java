package net.soulsweaponry.items.abilities;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.registry.EffectRegistry;

public interface ICooldownItem {

    /**
     * Applies item cooldown as long as the player is not in creative mode.
     */
    default void applyItemCooldown(Item item, Player player, int cooldown) {
        if (!player.isCreative()) {
            player.getCooldowns().addCooldown(item, cooldown);
        }
    }

    /**
     * Applies item cooldown as long as the player is not in creative mode.
     */
    default void applyItemCooldown(ItemStack stack, Player player, int cooldown) {
        this.applyItemCooldown(stack.getItem(), player, cooldown);
    }

    /**
     * Will still apply cooldown regardless if the player is creative or not.
     */
    default void applyItemCooldownNoCheck(Item item, Player player, int cooldown) {
        player.getCooldowns().addCooldown(item, cooldown);
    }

    /**
     * Will still apply cooldown regardless if the player is creative or not.
     */
    default void applyItemCooldownNoCheck(ItemStack item, Player player, int cooldown) {
        this.applyItemCooldownNoCheck(item.getItem(), player, cooldown);
    }

    /**
     * Applies the {@link EffectRegistry#COOLDOWN} effect on the player.
     */
    default void applyEffectCooldown(Player player, int cooldown) {
        this.applyEffectCooldown(player, cooldown, true);
    }

    /**
     * Applies the {@link EffectRegistry#COOLDOWN} effect on the player.
     */
    default void applyEffectCooldown(Player player, int cooldown, boolean showParticles) {
        if (!player.isCreative()) {
            player.addEffect(new MobEffectInstance(EffectRegistry.COOLDOWN, cooldown, 0, false, showParticles));
        }
    }


    default void notifyCooldown(LivingEntity user) {
        if (!ConfigConstructor.inform_player_about_cooldown_effect) {
            return;
        }
        if (user instanceof Player player) {
            player.displayClientMessage(Component.translatableWithFallback("soulsweapons.weapon.on_cooldown","Can't cast this ability with the Cooldown effect!"), true);
        } else {
            user.sendSystemMessage(Component.translatableWithFallback("soulsweapons.weapon.on_cooldown","Can't cast this ability with the Cooldown effect!"));
        }
    }

    default boolean isCoolingDown(Player user, ItemStack stack) {
        return user.getCooldowns().isOnCooldown(stack.getItem());
    }

    default boolean hasCooldownEffect(Player user) {
        return user.hasEffect(EffectRegistry.COOLDOWN);
    }
}

package net.soulsweaponry.items.abilities.userdamaged;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.DamageSourceRegistry;

import java.util.List;

public record FireThorns(float chance, float damage, int fireSeconds) implements IAbility {

    @Override
    public boolean onUserDamaged(DamageSource source, float amount, ItemStack stack, LivingEntity user) {
        if (source.getEntity() instanceof LivingEntity attacker && user.getRandom().nextFloat() < this.chance) {
            attacker.hurt(DamageSourceRegistry.create(user.level(), DamageSourceRegistry.PLAYER_FIRE, user), this.damage);
            attacker.igniteForSeconds(this.fireSeconds);
        }
        return true;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.firethorns").withStyle(ChatFormatting.DARK_RED),
                Component.translatable("tooltip.soulsweapons.firethorns.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.firethorns.2").withStyle(ChatFormatting.GRAY)
        );
    }
}

package net.soulsweaponry.items.abilities.inventorytick;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record SoulOfCinder(int duration, int durationPerLvl, int amp, float ampPerLvl) implements IAbility {

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        if (selected && entity instanceof LivingEntity living && living.tickCount % 20 == 0 && living.isOnFire()) {
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            living.addEffect(new MobEffectInstance(EffectRegistry.SOUL_OF_CINDER, this.duration + this.durationPerLvl * lvl, (int) (this.amp + this.ampPerLvl * lvl)));
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.soul_of_cinder").withStyle(ChatFormatting.GOLD),
                Component.translatable("tooltip.soulsweapons.soul_of_cinder.1").withStyle(ChatFormatting.GRAY)
        );
    }
}

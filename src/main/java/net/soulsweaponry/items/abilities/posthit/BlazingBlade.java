package net.soulsweaponry.items.abilities.posthit;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.soulsweaponry.compat.PrometheusCompat;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record BlazingBlade(float baseFireSeconds, float bonusSecondsPerLvl, float fireAspectLvlBonus) implements IAbility {

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        int time = (int) (this.baseFireSeconds + this.bonusSecondsPerLvl * WeaponUtil.getUpgradeLevel(stack));
        if (FabricLoader.getInstance().isModLoaded("soul_fire_d")) {
            int soulFireLvl = PrometheusCompat.getSoulFireAspect(stack, attacker.registryAccess());
            if (soulFireLvl > 0) {
                time += (int) (this.fireAspectLvlBonus * soulFireLvl);
                PrometheusCompat.igniteSoulFire(target, time);
                return;
            }
        }
        time += (int) (this.fireAspectLvlBonus * WeaponUtil.getLevel(stack, Enchantments.FIRE_ASPECT));
        target.igniteForSeconds(time);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.blazing_blade").withStyle(ChatFormatting.GOLD),
                Component.translatable("tooltip.soulsweapons.blazing_blade.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.blazing_blade.2").withStyle(ChatFormatting.GRAY)
        );
    }
}

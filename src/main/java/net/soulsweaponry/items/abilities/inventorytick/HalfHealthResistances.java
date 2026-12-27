package net.soulsweaponry.items.abilities.inventorytick;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

/**
 * @param activeThreshold % the users health should be at to give effects
 * @param resistanceAmp
 * @param resistanceAmpPerLvl
 * @param magicResistAmp
 * @param magicResistAmpPerLvl
 */
public record HalfHealthResistances(
        float activeThreshold, float bonusActivateThresholdPerLvl,
        int resistanceAmp, float resistanceAmpPerLvl, int magicResistAmp, float magicResistAmpPerLvl
) implements IAbility {

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        if (entity instanceof Player player && player.getHealth() <= player.getMaxHealth() * this.getThreshold(lvl)) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, (int) (this.resistanceAmp + this.resistanceAmpPerLvl * lvl), false, false));
            player.addEffect(new MobEffectInstance(EffectRegistry.MAGIC_RESISTANCE, 40, (int) (this.magicResistAmp + this.magicResistAmpPerLvl * lvl), false, false));
        }
    }

    public float getThreshold(int lvl) {
        return this.activeThreshold + this.bonusActivateThresholdPerLvl * lvl;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        MutableComponent health = Component.nullToEmpty(String.format("%.0f", this.getThreshold(WeaponUtil.getUpgradeLevel(stack)) * 100) + "%").copy();
        return List.of(
                Component.translatable("tooltip.soulsweapons.unbreakable_effect").withStyle(ChatFormatting.AQUA),
                Component.translatable("tooltip.soulsweapons.unbreakable_effect.1", health.withStyle(ChatFormatting.RED)).withStyle(ChatFormatting.GRAY)
        );
    }
}

package net.soulsweaponry.entity.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class Decay extends MobEffect {

    EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public Decay() {
        super(MobEffectCategory.HARMFUL, 0x0e0024);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % (Math.max((10 - amplifier * 2), 1)) == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) {
            for (EquipmentSlot slot : slots) {
                ItemStack stack = entity.getItemBySlot(slot);
                stack.hurtAndBreak(amplifier + 1, player, slot);
            }
        }
        return true;
    }
}

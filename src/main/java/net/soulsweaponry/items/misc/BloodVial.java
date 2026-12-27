package net.soulsweaponry.items.misc;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.registry.ItemRegistry;

public class BloodVial extends Item {

    public BloodVial(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (user.getHealth() == user.getMaxHealth()) {
            return InteractionResultHolder.fail(stack);
        }
        user.heal(this.getHeal());
        user.addEffect(new MobEffectInstance(MobEffects.REGENERATION, this.getRegenDuration(), this.getRegenAmp()));
        if (!user.isCreative()) {
            user.getInventory().add(new ItemStack(ItemRegistry.GLASS_VIAL));
            user.awardStat(Stats.ITEM_USED.get(this));
            stack.shrink(1);
        }
        world.playSound(null, user.blockPosition(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 1f, 1f);
        return InteractionResultHolder.success(stack);
    }

    public float getHeal() {
        return ConfigConstructor.blood_vial_heal;
    }

    public int getRegenDuration() {
        return (int) ConfigConstructor.blood_vial_regen_duration_ticks;
    }

    public int getRegenAmp() {
        return (int) ConfigConstructor.blood_vial_regen_amp;
    }
}

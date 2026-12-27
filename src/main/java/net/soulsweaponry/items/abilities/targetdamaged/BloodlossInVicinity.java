package net.soulsweaponry.items.abilities.targetdamaged;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;

import java.util.List;

public record BloodlossInVicinity(MobEffectInstance... effectInstance) implements IAbility {

    @Override
    public void onTargetBleedTrigger(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        for (MobEffectInstance effect : effectInstance) {
            attacker.addEffect(new MobEffectInstance(effect));
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.scent_of_blood").withStyle(ChatFormatting.WHITE),
                Component.translatable("tooltip.soulsweapons.scent_of_blood.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.scent_of_blood.2").withStyle(ChatFormatting.GRAY)
        );
    }
}

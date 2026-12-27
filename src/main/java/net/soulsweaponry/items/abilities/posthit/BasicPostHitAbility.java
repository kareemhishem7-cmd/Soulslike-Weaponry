package net.soulsweaponry.items.abilities.posthit;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;
import org.apache.logging.log4j.util.TriConsumer;

import java.util.List;

public record BasicPostHitAbility(
        TriConsumer<ItemStack, LivingEntity, LivingEntity> postHit,
        List<Component> tooltip
) implements IAbility {

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        this.postHit.accept(stack, target, attacker);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return this.tooltip;
    }
}

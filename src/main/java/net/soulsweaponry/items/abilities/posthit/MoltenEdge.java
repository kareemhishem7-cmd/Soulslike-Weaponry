package net.soulsweaponry.items.abilities.posthit;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;

import java.util.List;

/**
 * Chance to inflict fire aspect post hit.
 * @param chance
 * @param fireSeconds
 */
public record MoltenEdge(float chance, int fireSeconds) implements IAbility {

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.getRandom().nextFloat() < this.chance) {
            target.igniteForSeconds(this.fireSeconds);
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.molten_edge").withStyle(ChatFormatting.GOLD),
                Component.translatable("tooltip.soulsweapons.molten_edge.1").withStyle(ChatFormatting.GRAY)
        );
    }
}

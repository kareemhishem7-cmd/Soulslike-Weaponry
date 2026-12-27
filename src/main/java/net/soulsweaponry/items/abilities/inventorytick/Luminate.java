package net.soulsweaponry.items.abilities.inventorytick;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.ComponentRegistry;

import java.util.List;
import java.util.Optional;

/**
 * TODO for another time: Make the item light up if it is active like how Dynamic Lights or shaders do it
 * Remember to add an item model predicate if the texture should change too.
 */
public class Luminate implements IAbility {

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        this.setActive(stack, this.isHostileAround(world, entity));
    }

    private boolean isHostileAround(Level world, Entity holder) {
        for (Entity around : world.getEntities(holder, holder.getBoundingBox().inflate(16))) {
            if (around instanceof Monster) {
                return true;
            }
        }
        return false;
    }

    private void setActive(ItemStack stack, boolean bl) {
        stack.set(ComponentRegistry.LUMINATE, bl);
    }

    public boolean isActive(ItemStack stack) {
        return Optional.ofNullable(stack.get(ComponentRegistry.LUMINATE)).orElse(false);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.luminate").withStyle(ChatFormatting.AQUA),
                Component.translatable("tooltip.soulsweapons.luminate.1").withStyle(ChatFormatting.GRAY)
        );
    }
}

package net.soulsweaponry.items.abilities.inventorytick;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.util.PentaConsumer;

import java.util.List;

/**
 * Basic record for inventory tick abilities that do a simple thing such as continuously adding an effect to the entity.
 * @param inventoryTick consumer with the params <ItemStack stack, World world, LivingEntity entity, int slot, boolean selected>
 * @param tooltips
 * @param updateRate each tick the inventoryTick consumer is called, for example if it is 100 then every 100 ticks it is called
 */
public record BasicInventoryTickAbility(PentaConsumer<ItemStack, Level, LivingEntity, Integer, Boolean> inventoryTick, List<Component> tooltips, int updateRate) implements IAbility {

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        if (entity.tickCount % this.updateRate == 0 && entity instanceof LivingEntity livingEntity) {
            this.inventoryTick.accept(stack, world, livingEntity, slot, selected);
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return this.tooltips;
    }
}

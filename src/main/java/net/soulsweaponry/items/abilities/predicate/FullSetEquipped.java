package net.soulsweaponry.items.abilities.predicate;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;

import java.util.List;
import java.util.function.Supplier;

/**
 * Requires each armor slot to match the input items for the abilities to work.
 */
public record FullSetEquipped(Supplier<Item> head, Supplier<Item> chest, Supplier<Item> legs, Supplier<Item> boots) implements IAbility {

    @Override
    public boolean preventUsePredicate(ItemStack stack, Player user) {
        ItemStack boots = user.getInventory().getArmor(0);
        ItemStack leggings = user.getInventory().getArmor(1);
        ItemStack chestplate = user.getInventory().getArmor(2);
        ItemStack helmet = user.getInventory().getArmor(3);
        boolean bootsSlot = boots.is(this.boots.get());
        boolean leggingsSlot = leggings.is(this.legs.get());
        boolean chestSlot = chestplate.is(this.chest.get());
        boolean helmetSlot = helmet.is(this.head.get());
        return !bootsSlot || !leggingsSlot || !chestSlot || !helmetSlot || !helmet.equals(stack);
        // Only make the head get called instead of each 4 items so the ability isn't called many times
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.set_bonus").withStyle(ChatFormatting.AQUA),
                Component.translatable("tooltip.soulsweapons.set_bonus.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.set_bonus.2").withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.set_bonus.3",
                        this.head.get().getDescription(),
                        this.chest.get().getDescription()
                ).withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.set_bonus.4",
                        this.legs.get().getDescription(),
                        this.boots.get().getDescription()
                ).withStyle(ChatFormatting.DARK_GRAY)
        );
    }
}

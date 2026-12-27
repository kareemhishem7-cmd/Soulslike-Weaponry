package net.soulsweaponry.items.misc;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class LoreItem extends ModdedItem {

    private final int linesOfLore;
    private final boolean isInfo;

    public LoreItem(Properties settings, int linesOfLore) {
        this(settings, linesOfLore, false);
    }

    public LoreItem(Properties settings, int linesOfLore, boolean isInfo) {
        super(settings);
        this.linesOfLore = linesOfLore;
        this.isInfo = isInfo;
    }

    private String getIdName() {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(this);
        return id.getPath();
    }

    public List<Component> getInfo() {
        List<Component> tooltips = new ArrayList<>(linesOfLore);
        for (int i = 1; i <= linesOfLore; i++) {
            tooltips.add(Component.translatable("tooltip.soulsweapons." + getIdName() + ".part_" + i).withStyle(ChatFormatting.DARK_GRAY));
        }
        return tooltips;
    }

    @Override
    public List<Component> getItemLore() {
        return !this.isInfo && !this.getInfo().isEmpty() ? this.getInfo() : List.of();
    }

    @Override
    public List<Component> getAdditionalItemTooltips() {
        return this.isInfo && !this.getInfo().isEmpty() ? this.getInfo() : List.of();
    }

    @Override
    public boolean isDisabled(ItemStack stack) {
        return false;
    }
}

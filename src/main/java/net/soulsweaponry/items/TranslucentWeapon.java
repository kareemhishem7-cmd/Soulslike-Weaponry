package net.soulsweaponry.items;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.items.abilities.use.InvisibleItem;

public class TranslucentWeapon extends ModdedSword {

    private static final InvisibleItem INVISIBLE_ITEM = new InvisibleItem();

    public TranslucentWeapon(ToolMaterial toolMaterial, int attackDamage, float ingameAttackSpeed, Properties settings) {
        super(toolMaterial, attackDamage, ingameAttackSpeed, settings);
        this.addAbility(INVISIBLE_ITEM);
    }

    @Override
    public boolean isDisabled(ItemStack stack) {
        return ConfigConstructor.disable_use_translucent_weapons;
    }
}

package net.soulsweaponry.items;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.items.abilities.IHasAbilities;

import java.util.ArrayList;
import java.util.List;

public abstract class ModdedSword extends Item implements IHasAbilities {

    protected final List<IAbility> abilities = new ArrayList<>();
    private final ToolMaterial toolMaterial;

    public ModdedSword(ToolMaterial toolMaterial, int attackDamage, float ingameAttackSpeed, Properties settings) {
        super(settings.sword(toolMaterial, attackDamage, -(4f - ingameAttackSpeed)));
        this.toolMaterial = toolMaterial;
    }

    public ToolMaterial getTier() {
        return this.toolMaterial;
    }

    @Override
    public List<IAbility> getAbilities() {
        return this.abilities;
    }
}

package net.soulsweaponry.items;

import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.items.abilities.IHasAbilities;

import java.util.ArrayList;
import java.util.List;

public abstract class ModdedSword extends SwordItem implements IHasAbilities {

    protected final List<IAbility> abilities = new ArrayList<>();

    public ModdedSword(Tier toolMaterial, int attackDamage, float ingameAttackSpeed, Properties settings) {
        super(toolMaterial, settings.attributes(SwordItem.createAttributes(toolMaterial, attackDamage, - (4f - ingameAttackSpeed))));
    }

    @Override
    public List<IAbility> getAbilities() {
        return this.abilities;
    }
}
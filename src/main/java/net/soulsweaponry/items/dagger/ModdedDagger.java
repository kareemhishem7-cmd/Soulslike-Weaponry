package net.soulsweaponry.items.dagger;

import net.minecraft.world.item.Tier;
import net.soulsweaponry.items.ModdedSword;
import net.soulsweaponry.items.abilities.bonusdamage.BonusCritHitDamage;

public abstract class ModdedDagger extends ModdedSword {

    public ModdedDagger(Tier toolMaterial, int attackDamage, float ingameAttackSpeed, Properties settings, double critHitBonus) {
        super(toolMaterial, attackDamage, ingameAttackSpeed, settings);
        this.addAbility(new BonusCritHitDamage(critHitBonus));
    }
}

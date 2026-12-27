package net.soulsweaponry.items;

import net.minecraft.world.item.Tier;
import net.soulsweaponry.items.abilities.targetdeath.SoulHarvest;

public abstract class SoulHarvestingItem extends ModdedSword {

    private static final SoulHarvest SOUL_HARVEST = new SoulHarvest();

    public SoulHarvestingItem(Tier toolMaterial, int attackDamage, float attackSpeed, Properties settings) {
        super(toolMaterial, attackDamage, attackSpeed, settings);
        this.addAbility(SOUL_HARVEST);
    }
}

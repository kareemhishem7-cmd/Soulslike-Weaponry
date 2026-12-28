package net.soulsweaponry.items.armor;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.items.abilities.armorattributes.BleedResistance;
import net.soulsweaponry.items.abilities.armorattributes.PostureResistance;

import java.util.ArrayList;
import java.util.List;

public abstract class ModdedArmor extends Item implements IHasAbilities {

    protected final List<IAbility> abilities = new ArrayList<>();
    protected final ArmorMaterial material;
    protected final ArmorType type;

    public ModdedArmor(ArmorMaterial material, ArmorType type, Properties settings) {
        super(settings.humanoidArmor(material, type));
        this.material = material;
        this.type = type;
        PostureResistance postureResistances = new PostureResistance(this.getPostureBuildupResistances(), this.getBasePostureIncrease());
        BleedResistance bleedResistances = new BleedResistance(this.getBleedBuildupResistances(), this.getBleedDamageResistances());
        this.addAbility(postureResistances, bleedResistances);
    }

    public ArmorMaterial getMaterial() {
        return this.material;
    }

    public ArmorType getType() {
        return this.type;
    }

    public EquipmentSlot getEquipmentSlot() {
        return this.type.getSlot();
    }

    @Override
    public List<IAbility> getAbilities() {
        return this.abilities;
    }

    public float[] getBleedBuildupResistances() {
        return null;
    }

    public float[] getBleedDamageResistances() {
        return null;
    }

    public float[] getPostureBuildupResistances() {
        return null;
    }

    public float[] getBasePostureIncrease() {
        return null;
    }
}

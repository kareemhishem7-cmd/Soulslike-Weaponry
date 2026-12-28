package net.soulsweaponry.util;

import net.rpg_foundation.ranged_weapon.api.EntityAttributes_RangedWeapon;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.gun.GunItem;
import net.soulsweaponry.recipe.ItemUpgradeRecipe;
import net.soulsweaponry.registry.ComponentRegistry;
import org.jetbrains.annotations.Nullable;

public class UpgradeUtil {

    private static final Identifier UPGRADE_DAMAGE_ID = Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "upgrade.damage");
    private static final Identifier UPGRADE_ATTACK_SPEED_ID = Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "upgrade.attack_speed");
    private static final Identifier UPGRADE_RANGED_DAMAGE_ID = Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "upgrade.ranged.damage");
    private static final Identifier UPGRADE_RANGED_HASTE_ID  = Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "upgrade.ranged.haste");
    private static final Identifier UPGRADE_MINING_EFFICIENCY_ID  = Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "upgrade.mining.efficiency");

    private static Identifier armorUpgradeId(String slotName) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "upgrade.armor." + slotName);
    }

    private static Identifier armorToughnessUpgradeId(String slotName) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "upgrade.armor_toughness." + slotName);
    }

    private static EquipmentSlotGroup getArmorSlot(EquipmentSlot slot) {
        return EquipmentSlotGroup.bySlot(slot);
    }

    private static boolean isArmorSlot(EquipmentSlot slot) {
        return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
    }

    public static ItemAttributeModifiers getEffectiveAttrComponent(ItemStack stack) {
        ItemAttributeModifiers fromStack = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        return fromStack != null && !fromStack.modifiers().isEmpty() ? fromStack : stack.getItem().components().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
    }

    /**
     * Rebuilds all "upgrade.*" modifiers based on:
     *  <li> current item type (armor / ranged / gun / melee) </li>
     *  <li> given upgrade level </li>
     *  <li> primary/secondary per-level bonuses </li>
     *  <p>
     *  Mainly called in {@link net.soulsweaponry.recipe.ItemUpgradeRecipe#applyUpgrades(ItemStack, int)}
     *  and when switching items in {@link net.soulsweaponry.api.trickweapon.TrickWeaponUtil}.
     */
    public static void rebuildUpgradeAttributesForCurrentForm(ItemStack stack, int level, float primaryPerLevel, float secondaryPerLevel) {
        if (level <= 0) {
            UpgradeUtil.clearAllUpgradeModifiers(stack);
            return;
        }
        UpgradeUtil.clearAllUpgradeModifiers(stack);

        float primary = primaryPerLevel * level;
        float secondary = secondaryPerLevel * level;
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable != null && isArmorSlot(equippable.slot())) {
            UpgradeUtil.setOrReplaceArmorUpgrade(stack, equippable.slot(), primary);
            UpgradeUtil.setOrReplaceArmorToughnessUpgrade(stack, equippable.slot(), secondary);
        } else if (stack.getItem() instanceof ProjectileWeaponItem ranged) {
            if (ranged instanceof GunItem) {
                stack.set(ComponentRegistry.GUN_BONUS_DAMAGE, primary);
            } else {
                UpgradeUtil.setOrReplaceRangedDamageUpgrade(stack, primary);
                UpgradeUtil.setOrReplaceRangedHasteUpgrade(stack, secondary);
            }
        } else if (stack.has(DataComponents.TOOL)) {
            UpgradeUtil.setOrReplaceDamageUpgrade(stack, primary);
            UpgradeUtil.setOrReplaceMiningEfficiencyUpgrade(stack, secondary);
        } else {
            UpgradeUtil.setOrReplaceDamageUpgrade(stack, primary);
            if (secondary > 0) {
                UpgradeUtil.setOrReplaceAttackSpeedUpgrade(stack, secondary);
            }
        }
    }

    /**
     * Removes all SoulsWeaponry upgrade modifiers (upgrade.*)
     * but leaves vanilla + other mods' modifiers alone.
     */
    public static void clearAllUpgradeModifiers(ItemStack stack) {
        ItemAttributeModifiers current = getEffectiveAttrComponent(stack);
        if (current == null || current.modifiers().isEmpty()) {
            return;
        }
        ItemAttributeModifiers.Builder b = ItemAttributeModifiers.builder();
        for (ItemAttributeModifiers.Entry e : current.modifiers()) {
            AttributeModifier mod = e.modifier();
            Identifier id = mod.id();
            // Keep any modifier that isn't of "soulsweapons:upgrade.*"
            if (id == null
                    || !id.getNamespace().equals(SoulsWeaponry.ModId)
                    || !id.getPath().startsWith("upgrade.")) {
                b.add(e.attribute(), e.modifier(), e.slot());
            }
        }
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, b.build());
    }

    /**
     * Adds/replaces a single upgrade modifier while preserving all other modifiers.
     * This adds a "blue" addition modifier instead of changing the main value unlike other methods in WeaponUtil.
     */
    private static void addOrReplaceUpgradeModifier(ItemStack stack, Holder<Attribute> attribute, EquipmentSlotGroup slot, Identifier id, float amount, AttributeModifier.Operation operation) {
        ItemAttributeModifiers current = getEffectiveAttrComponent(stack);

        ItemAttributeModifiers.Builder b = ItemAttributeModifiers.builder();
        for (ItemAttributeModifiers.Entry e : current.modifiers()) {
            Identifier existing = e.modifier().id();
            if (existing == null || !existing.equals(id)) {
                b.add(e.attribute(), e.modifier(), e.slot());
            }
        }

        AttributeModifier mod = new AttributeModifier(id, amount, operation);
        b.add(attribute, mod, slot);
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, b.build());
    }

    private static void addOrReplaceUpgradeModifier(ItemStack stack, Holder<Attribute> attribute, EquipmentSlotGroup slot, Identifier id, float amount) {
        addOrReplaceUpgradeModifier(stack, attribute, slot, id, amount, AttributeModifier.Operation.ADD_VALUE);
    }

    /**
     * Tool/weapon path: cumulative +ATTACK_DAMAGE (MAINHAND).
     * 'total' should already be (perLevelBonus * level).
     */
    public static void setOrReplaceDamageUpgrade(ItemStack stack, float total) {
        addOrReplaceUpgradeModifier(stack, Attributes.ATTACK_DAMAGE, EquipmentSlotGroup.MAINHAND, UPGRADE_DAMAGE_ID, total);
    }

    /**
     * Tool/weapon path: cumulative +MINING_EFFICIENCY (MAINHAND).
     * 'total' should already be (perLevelBonus * level).
     */
    public static void setOrReplaceMiningEfficiencyUpgrade(ItemStack stack, float total) {
        addOrReplaceUpgradeModifier(stack, Attributes.MINING_EFFICIENCY, EquipmentSlotGroup.MAINHAND, UPGRADE_MINING_EFFICIENCY_ID, total);
    }

    /**
     * Tool/weapon path: cumulative +ATTACK_SPEED (MAINHAND).
     * 'total' should already be (perLevelBonus * level).
     */
    public static void setOrReplaceAttackSpeedUpgrade(ItemStack stack, float total) {
        addOrReplaceUpgradeModifier(stack, Attributes.ATTACK_SPEED, EquipmentSlotGroup.MAINHAND, UPGRADE_ATTACK_SPEED_ID, total);
    }

    /**
     * Armor path: cumulative +ARMOR (Armor slot).
     * 'total' should already be (perLevelBonus * level).
     */
    public static void setOrReplaceArmorUpgrade(ItemStack stack, EquipmentSlot armorSlot, float total) {
        EquipmentSlotGroup slot = getArmorSlot(armorSlot);
        addOrReplaceUpgradeModifier(stack, Attributes.ARMOR, slot, armorUpgradeId(armorSlot.name().toLowerCase(java.util.Locale.ROOT)), total);
    }

    /**
     * Armor path: cumulative +ARMOR_TOUGHNESS (Armor slot).
     * 'total' should already be (perLevelBonus * level).
     */
    public static void setOrReplaceArmorToughnessUpgrade(ItemStack stack, EquipmentSlot armorSlot, float total) {
        EquipmentSlotGroup slot = getArmorSlot(armorSlot);
        addOrReplaceUpgradeModifier(stack, Attributes.ARMOR_TOUGHNESS, slot, armorToughnessUpgradeId(armorSlot.name().toLowerCase(java.util.Locale.ROOT)), total);
    }

    /**
     * Smithing upgrade for ranged damage: +total as a MULTIPLIER to base.
     * total = 0.1f -> +10%; 0.3f -> +30%, etc.
     */
    public static void setOrReplaceRangedDamageUpgrade(ItemStack stack, float totalMultiplier) {
        addOrReplaceUpgradeModifier(stack, EntityAttributes_RangedWeapon.DAMAGE.entry, EquipmentSlotGroup.MAINHAND, UPGRADE_RANGED_DAMAGE_ID, totalMultiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    /**
     * Smithing upgrade for draw speed (haste). Base is 100; API
     * examples also use ADD_MULTIPLIED_BASE for haste.
     */
    public static void setOrReplaceRangedHasteUpgrade(ItemStack stack, float totalMultiplier) {
        addOrReplaceUpgradeModifier(stack, EntityAttributes_RangedWeapon.HASTE.entry, EquipmentSlotGroup.MAINHAND, UPGRADE_RANGED_HASTE_ID, totalMultiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Nullable
    public static ItemUpgradeRecipe findItemUpgradeRecipeForBase(Level world, ItemStack baseStack) {
        if (!(world instanceof ServerLevel serverLevel)) return null;
        RecipeManager manager = serverLevel.recipeAccess();
        for (RecipeHolder<? extends Recipe<?>> entry : manager.getRecipes()) {
            Recipe<?> recipe = entry.value();
            if (recipe instanceof ItemUpgradeRecipe itemUpgradeRecipe) {
                if (itemUpgradeRecipe.isBaseIngredient(baseStack)) {
                    return itemUpgradeRecipe;
                }
            }
        }
        return null;
    }
}

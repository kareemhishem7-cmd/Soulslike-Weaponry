package net.soulsweaponry.entity.mobs;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.registry.ArmorRegistry;
import net.soulsweaponry.registry.WeaponRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Forlorn extends Remnant {
    
    public Forlorn(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
        Forlorn.initEquip(this, Collections.emptyMap());
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
    }

    public static AttributeSupplier.Builder createForlornAttributes() {
        return Mob.createMobAttributes()
        .add(Attributes.FOLLOW_RANGE, 25D)
        .add(Attributes.MAX_HEALTH, BossConfig.forlorn_health)
        .add(Attributes.ARMOR, BossConfig.forlorn_bonus_armor)
        .add(Attributes.MOVEMENT_SPEED, 0.3000000003D)
        .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    public int getSoulAmount() {
        return 10;
    }

    public static void initEquip(LivingEntity entity, Map<ResourceKey<Enchantment>, Integer> enchants) {
        HashMap<EquipmentSlot, ItemStack> equip = new HashMap<>();
        if (entity.getRandom().nextBoolean()) {
            equip.put(EquipmentSlot.MAINHAND, new ItemStack(WeaponRegistry.FORLORN_SCYTHE));
        } else {
            equip.put(EquipmentSlot.MAINHAND, new ItemStack(WeaponRegistry.GUTS_SWORD));
        }
        equip.put(EquipmentSlot.HEAD, new ItemStack(ArmorRegistry.FORLORN_HELMET));
        equip.put(EquipmentSlot.CHEST, new ItemStack(ArmorRegistry.FORLORN_CHESTPLATE));
        equip.put(EquipmentSlot.LEGS, new ItemStack(ArmorRegistry.FORLORN_LEGGINGS));
        equip.put(EquipmentSlot.FEET, new ItemStack(ArmorRegistry.FORLORN_BOOTS));
        for (EquipmentSlot slot : equip.keySet()) {
            ItemStack item = equip.get(slot);
            for (ResourceKey<Enchantment> enchant : enchants.keySet()) {
                WeaponUtil.applyEnchantment(entity.level(), item, enchant, enchants.get(enchant));
            }
            entity.setItemSlot(slot, item);
        }
    }
}

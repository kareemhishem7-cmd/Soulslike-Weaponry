package net.soulsweaponry.registry;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.items.gun.*;

public class GunRegistry {

    public static GunItem HUNTER_PISTOL = new HunterPistol(new Item.Properties().durability(700).rarity(Rarity.RARE));
    public static GunItem BLUNDERBUSS = new Blunderbuss(new Item.Properties().durability(900).rarity(Rarity.RARE));
    public static GunItem GATLING_GUN = new GatlingGun(new Item.Properties().durability(1000).rarity(Rarity.RARE));
    public static GunItem HUNTER_CANNON = new HunterCannon(new Item.Properties().durability(1250).rarity(Rarity.RARE));
    
    public static void init() {
        ItemRegistry.registerGunItem(HUNTER_PISTOL, "hunter_pistol", ConfigConstructor.is_fireproof_hunter_pistol);
        ItemRegistry.registerGunItem(BLUNDERBUSS, "blunderbuss", ConfigConstructor.is_fireproof_blunderbuss);
        ItemRegistry.registerGunItem(GATLING_GUN, "gatling_gun", ConfigConstructor.is_fireproof_gatling_gun);
        ItemRegistry.registerGunItem(HUNTER_CANNON, "hunter_cannon", ConfigConstructor.is_fireproof_hunter_cannon);
    }
}

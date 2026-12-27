package net.soulsweaponry.datagen.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.soulsweaponry.registry.ArmorRegistry;
import net.soulsweaponry.registry.GunRegistry;
import net.soulsweaponry.registry.ItemRegistry;
import net.soulsweaponry.registry.WeaponRegistry;
import net.soulsweaponry.util.ModTags;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ItemTagsProvider extends FabricTagProvider.ItemTagProvider {

    /**
     * Items in this list will be added to tags so that they are enchanted properly due to new enchanting system
     */
    public static final List<Item> SWORDS = new ArrayList<>();
    public static final List<Item> BOWS = new ArrayList<>();
    public static final List<Item> CROSSBOWS = new ArrayList<>();
    public static final List<Item> AXES = new ArrayList<>();
    public static final List<Item> MACES = new ArrayList<>();
    public static final List<Item> ARMORS = new ArrayList<>();

    // Not used for enchanting necessarily
    public static final List<Item> HEAVY_WEAPONS = new ArrayList<>();
    public static final List<Item> SOUL_HARVESTING_WEAPONS = new ArrayList<>();

    public ItemTagsProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
        super(output, completableFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        this.tag(ModTags.Items.GUNS)
                .add(GunRegistry.BLUNDERBUSS)
                .add(GunRegistry.GATLING_GUN)
                .add(GunRegistry.HUNTER_CANNON)
                .add(GunRegistry.HUNTER_PISTOL);

        this.tag(ModTags.Items.GUN_ENCHANTABLE)
                .addTag(ModTags.Items.GUNS);

        this.tag(ItemTags.PICKAXES)
                .add(ItemRegistry.MOONSTONE_PICKAXE);

        this.tag(ItemTags.HOES)
                .add(ItemRegistry.MOONSTONE_HOE);

        this.tag(ItemTags.SHOVELS)
                .add(ItemRegistry.MOONSTONE_SHOVEL);

        this.tag(ItemTags.AXES)
                .add(AXES.toArray(Item[]::new))
                .add(ItemRegistry.MOONSTONE_AXE);

        this.tag(ItemTags.SWORDS)
                .add(SWORDS.toArray(Item[]::new));

        this.tag(ItemTags.BOW_ENCHANTABLE)
                .add(BOWS.toArray(Item[]::new));

        this.tag(ConventionalItemTags.BOW_TOOLS)
                .add(BOWS.toArray(Item[]::new));

        this.tag(ItemTags.CROSSBOW_ENCHANTABLE)
                .add(CROSSBOWS.toArray(Item[]::new));

        this.tag(ConventionalItemTags.CROSSBOW_TOOLS)
                .add(CROSSBOWS.toArray(Item[]::new));

        this.tag(ConventionalItemTags.ARMORS)
                .add(ARMORS.toArray(Item[]::new));

        this.tag(ItemTags.MACE_ENCHANTABLE)
                .add(MACES.toArray(Item[]::new));

        this.tag(ConventionalItemTags.MELEE_WEAPON_TOOLS)
                .add(SWORDS.toArray(Item[]::new))
                .add(MACES.toArray(Item[]::new))
                .add(AXES.toArray(Item[]::new));

        this.tag(ModTags.Items.HEAVY_WEAPONS)
                .add(HEAVY_WEAPONS.toArray(Item[]::new));

        this.tag(ModTags.Items.SCYTHES)
                .add(WeaponRegistry.DARKIN_SCYTHE_PRE)
                .add(WeaponRegistry.DARKIN_SCYTHE_PRIME)
                .add(WeaponRegistry.SHADOW_ASSASSIN_SCYTHE)
                .add(WeaponRegistry.SOUL_REAPER)
                .add(WeaponRegistry.FORLORN_SCYTHE);

        this.tag(ModTags.Items.SUMMONABLE_WEAPONS)
                .add(WeaponRegistry.FREYR_SWORD);

        this.tag(ModTags.Items.STAVES)
                .add(WeaponRegistry.DRAGON_STAFF)
                .add(WeaponRegistry.WITHERED_WABBAJACK);

        this.tag(ModTags.Items.UPGRADABLE_MOONLIGHT_SWORDS)
                .add(WeaponRegistry.MOONLIGHT_GREATSWORD)
                .add(WeaponRegistry.MOONLIGHT_SHORTSWORD);

        this.tag(ModTags.Items.SOUL_HARVESTING_WEAPONS)
                .add(SOUL_HARVESTING_WEAPONS.toArray(Item[]::new));

        this.tag(ModTags.Items.DRAGONBANE_MATERIAL)
                .add(Items.NETHERITE_INGOT)
                .addOptional(ResourceLocation.fromNamespaceAndPath("iceandfire", "dragonbone"));

        this.tag(ModTags.Items.DUO_BOSS_SOULS)
                .add(ItemRegistry.LORD_SOUL_DAY_STALKER)
                .add(ItemRegistry.LORD_SOUL_NIGHT_PROWLER);

        this.tag(ModTags.Items.LORD_SOUL)
                .add(ItemRegistry.LORD_SOUL_VOID)
                .add(ItemRegistry.LORD_SOUL_DARK)
                .add(ItemRegistry.LORD_SOUL_RED)
                .add(ItemRegistry.LORD_SOUL_PURPLE)
                .add(ItemRegistry.LORD_SOUL_ROSE)
                .add(ItemRegistry.LORD_SOUL_WHITE)
                .add(ItemRegistry.LORD_SOUL_NIGHT_PROWLER)
                .add(ItemRegistry.LORD_SOUL_DAY_STALKER);

        this.tag(ModTags.Items.LOST_SOUL)
                .add(ItemRegistry.LOST_SOUL)
                .addOptional(ResourceLocation.fromNamespaceAndPath("terramity", "lost_soul"));

        this.tag(ModTags.Items.DEMON_HEARTS)
                .add(ItemRegistry.DEMON_HEART)
                .addOptional(ResourceLocation.fromNamespaceAndPath("bewitchment", "demon_heart"));

        this.tag(ModTags.Items.LOST_SOUL_REPAIR)
                .add(ItemRegistry.SOUL_INGOT)
                .addTag(ModTags.Items.LOST_SOUL);

        this.tag(ModTags.Items.TRICK_WEAPONS)
                .add(WeaponRegistry.KIRKHAMMER)
                .add(WeaponRegistry.HOLY_MOONLIGHT_GREATSWORD)
                .add(WeaponRegistry.HOLY_MOONLIGHT_SWORD)
                .add(WeaponRegistry.SILVER_SWORD)
                .add(WeaponRegistry.SIMONS_BOWBLADE)
                .add(WeaponRegistry.SIMONS_BLADE)
                .add(WeaponRegistry.HOLY_GREATSWORD);

        this.tag(ConventionalItemTags.MUSIC_DISCS)
                .add(ItemRegistry.CHUNGUS_DISC)
                .add(ItemRegistry.DRAUGR_BOSS_DISC)
                .add(ItemRegistry.FALLEN_ICON_DISC);

        this.tag(ModTags.Items.MELEE_ITEM_UPGRADABLES)
                .addTag(ConventionalItemTags.MELEE_WEAPON_TOOLS);

        this.tag(ModTags.Items.RANGED_ITEM_UPGRADABLES)
                .addTag(ConventionalItemTags.BOW_TOOLS)
                .addTag(ConventionalItemTags.CROSSBOW_TOOLS);

        this.tag(ItemTags.HEAD_ARMOR)
                .add(ArmorRegistry.CHAOS_CROWN)
                .add(ArmorRegistry.CHAOS_HELMET)
                .add(ArmorRegistry.FORLORN_HELMET)
                .add(ArmorRegistry.SOUL_INGOT_HELMET)
                .add(ArmorRegistry.SOUL_ROBES_HELMET);

        this.tag(ItemTags.CHEST_ARMOR)
                .add(ArmorRegistry.ARKENPLATE)
                .add(ArmorRegistry.CHAOS_ROBES)
                .add(ArmorRegistry.ENHANCED_ARKENPLATE)
                .add(ArmorRegistry.ENHANCED_WITHERED_CHEST)
                .add(ArmorRegistry.WITHERED_CHEST)
                .add(ArmorRegistry.FORLORN_CHESTPLATE)
                .add(ArmorRegistry.SOUL_INGOT_CHESTPLATE)
                .add(ArmorRegistry.SOUL_ROBES_CHESTPLATE);

        this.tag(ItemTags.LEG_ARMOR)
                .add(ArmorRegistry.FORLORN_LEGGINGS)
                .add(ArmorRegistry.SOUL_INGOT_LEGGINGS)
                .add(ArmorRegistry.SOUL_ROBES_LEGGINGS);

        this.tag(ItemTags.FOOT_ARMOR)
                .add(ArmorRegistry.FORLORN_BOOTS)
                .add(ArmorRegistry.SOUL_INGOT_BOOTS)
                .add(ArmorRegistry.SOUL_ROBES_BOOTS);
    }
}
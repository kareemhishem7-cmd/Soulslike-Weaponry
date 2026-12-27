package net.soulsweaponry.registry;

import net.minecraft.item.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.datagen.DatagenUtil;
import net.soulsweaponry.datagen.advancements.AdvancementsProvider;
import net.soulsweaponry.datagen.tags.ItemTagsProvider;
import net.soulsweaponry.items.*;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.items.abilities.posthit.UltraHeavy;
import net.soulsweaponry.items.material.ModToolMaterials;
import net.soulsweaponry.items.misc.*;
import net.soulsweaponry.util.RecipeHandler;

import java.util.HashSet;
import java.util.Set;

public class ItemRegistry {

    public static final Set<Item> FIREPROOF_ITEMS = new HashSet<>();

    public static final FoodProperties DEMON_HEART_EDIBLE = new FoodProperties.Builder()
            .nutrition(4).saturationModifier(6f).alwaysEdible()
            .effect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 150, 0), 1)
            .effect(new MobEffectInstance(EffectRegistry.BLOODTHIRSTY, 150, 0), 10)
            .effect(new MobEffectInstance(MobEffects.CONFUSION, 400, 0), 1).build();

    public static final LoreItem LORD_SOUL_RED = new LoreItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant(), 4);
    public static final LoreItem LORD_SOUL_DARK = new LoreItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant(), 3);
    public static final LoreItem LORD_SOUL_VOID = new LoreItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant(), 3);
    public static final LoreItem LORD_SOUL_ROSE = new LoreItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant(), 3);
    public static final LoreItem LORD_SOUL_PURPLE = new LoreItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant(), 3);
    public static final LoreItem LORD_SOUL_WHITE = new LoreItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant(), 3);
    public static final LoreItem LORD_SOUL_DAY_STALKER = new LoreItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant(), 2);
    public static final LoreItem LORD_SOUL_NIGHT_PROWLER = new LoreItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant(), 3);
    public static final Item LOST_SOUL = new LoreItem(new Item.Properties().rarity(Rarity.RARE), 5);
    public static final Item MOONSTONE = new Item(new Item.Properties());
    public static final Item CHUNGUS_EMERALD = new LoreItem(new Item.Properties().rarity(Rarity.UNCOMMON), 1, true);
    public static final Item DEMON_HEART = new LoreItem(new Item.Properties().food(DEMON_HEART_EDIBLE), 3);
    public static final Item MOLTEN_DEMON_HEART= new Item(new Item.Properties());
    public static final Item DEMON_CHUNK = new LoreItem(new Item.Properties(), 1, true);
    public static final Item CRIMSON_INGOT = new Item(new Item.Properties());
    public static final Item SOUL_INGOT = new Item(new Item.Properties());
    public static final Item SILVER_BULLET = new Item(new Item.Properties().stacksTo(20));
    public static final Item BOSS_COMPASS = new BossCompass(new Item.Properties().rarity(Rarity.RARE));
    public static final Item MOONSTONE_RING = new MoonstoneRing(new Item.Properties().rarity(Rarity.EPIC).durability(25));
    public static final Item SHARD_OF_UNCERTAINTY = new LoreItem(new Item.Properties().rarity(Rarity.RARE).fireResistant(), 1, true);
    public static final Item VERGLAS = new Item(new Item.Properties());
    public static final Item SKOFNUNG_STONE = new SkofnungStone(new Item.Properties().durability(20));
    public static final Item IRON_SKULL = new Item(new Item.Properties());
    public static final Item TWINKLING_TITANITE = new Item(new Item.Properties().rarity(Rarity.RARE));

    public static final Item BLOOD_VIAL_RECIPE_PAGE = new LoreItem(new Item.Properties().rarity(Rarity.UNCOMMON).fireResistant(), 12, true);

    public static final Item MOONSTONE_SHOVEL = new ShovelItem(ModToolMaterials.MOONSTONE_TOOL, new Item.Properties()
            .attributes(ShovelItem.createAttributes(ModToolMaterials.MOONSTONE_TOOL, 1.5f, -3.0f)));
    public static final Item MOONSTONE_PICKAXE = new PickaxeItem(ModToolMaterials.MOONSTONE_TOOL, new Item.Properties()
            .attributes(PickaxeItem.createAttributes(ModToolMaterials.MOONSTONE_TOOL, 1, -2.8f)));
    public static final Item MOONSTONE_AXE = new AxeItem(ModToolMaterials.MOONSTONE_TOOL, new Item.Properties()
            .attributes(AxeItem.createAttributes(ModToolMaterials.MOONSTONE_TOOL, 5.0f, -3.0f)));
    public static final Item MOONSTONE_HOE = new HoeItem(ModToolMaterials.MOONSTONE_TOOL, new Item.Properties()
            .attributes(HoeItem.createAttributes(ModToolMaterials.MOONSTONE_TOOL, -3, 0.0f)));

    public static final LoreItem WITHERED_DEMON_HEART = new LoreItem(new Item.Properties().rarity(Rarity.RARE).fireResistant(), 4);
    public static final LoreItem ARKENSTONE = new LoreItem(new Item.Properties().rarity(Rarity.RARE).fireResistant(), 4);
    public static final LoreItem ESSENCE_OF_EVENTIDE = new LoreItem(new Item.Properties().rarity(Rarity.RARE).fireResistant(), 4, true);
    public static final LoreItem ESSENCE_OF_LUMINESCENCE = new LoreItem(new Item.Properties().rarity(Rarity.RARE).fireResistant(), 3);
    public static final Item CHAOS_ORB = new ChaosOrb(new Item.Properties().rarity(Rarity.EPIC).fireResistant());
    public static final Item GLASS_VIAL = new Item(new Item.Properties());
    public static final Item BLOOD_VIAL = new BloodVial(new Item.Properties().stacksTo(20));

    public static final Item CHUNGUS_DISC = new Item(new Item.Properties().jukeboxPlayable(SoundRegistry.BIG_CHUNGUS_SONG_EVENT_KEY).stacksTo(1));
    public static final Item FALLEN_ICON_DISC = new Item(new Item.Properties().jukeboxPlayable(SoundRegistry.FALLEN_ICON_MONO_KEY).stacksTo(1));
    public static final Item DRAUGR_BOSS_DISC = new Item(new Item.Properties().jukeboxPlayable(SoundRegistry.DRAUGR_BOSS_SONG_MONO_KEY).stacksTo(1));
    //public static final Item FRENZIED_SHADE_DISC = new Item(new Item.Settings().jukeboxPlayable(SoundRegistry.FRENZIED_SHADE_SONG_MONO_KEY).maxCount(1));

    public static void init() {
        registerItem(LORD_SOUL_RED, "lord_soul_red");
        registerItem(LORD_SOUL_DARK, "lord_soul_dark");
        registerItem(LORD_SOUL_VOID, "lord_soul_void");
        registerItem(LORD_SOUL_ROSE, "lord_soul_rose");
        registerItem(LORD_SOUL_PURPLE, "lord_soul_purple");
        registerItem(LORD_SOUL_WHITE, "lord_soul_white");
        registerItem(LORD_SOUL_DAY_STALKER, "lord_soul_day_stalker");
        registerItem(LORD_SOUL_NIGHT_PROWLER, "lord_soul_night_prowler");
        registerItem(LOST_SOUL, "lost_soul");
        registerItem(MOONSTONE, "moonstone");
        registerItem(CHUNGUS_EMERALD, "chungus_emerald");
        registerItem(DEMON_HEART, "demon_heart");
        registerItem(MOLTEN_DEMON_HEART, "molten_demon_heart");
        registerItem(DEMON_CHUNK, "demon_chunk");
        registerItem(CRIMSON_INGOT, "crimson_ingot");
        registerItem(SOUL_INGOT, "soul_ingot");
        registerGunItem(SILVER_BULLET, "silver_bullet", false);
        registerItem(BOSS_COMPASS, "boss_compass");
        registerItem(MOONSTONE_RING, "moonstone_ring", ConfigConstructor.is_fireproof_moonlight_ring);
        registerItem(SHARD_OF_UNCERTAINTY, "shard_of_uncertainty");
        registerItem(VERGLAS, "verglas");
        registerItem(SKOFNUNG_STONE, "skofnung_stone");
        registerItem(IRON_SKULL, "iron_skull");
        registerItem(TWINKLING_TITANITE, "twinkling_titanite");
        registerItem(BLOOD_VIAL_RECIPE_PAGE, "blood_vial_recipe_page");

        registerItem(MOONSTONE_SHOVEL, "moonstone_shovel");
        registerItem(MOONSTONE_PICKAXE, "moonstone_pickaxe");
        registerItem(MOONSTONE_AXE, "moonstone_axe");
        registerItem(MOONSTONE_HOE, "moonstone_hoe");

        registerItem(WITHERED_DEMON_HEART, "withered_demon_heart");
        registerItem(ARKENSTONE, "arkenstone");
        registerItem(ESSENCE_OF_EVENTIDE, "essence_of_eventide");
        registerItem(ESSENCE_OF_LUMINESCENCE, "essence_of_luminescence");
        registerItem(CHAOS_ORB, "chaos_orb");
        registerItem(GLASS_VIAL, "glass_vial");
        registerItem(BLOOD_VIAL, "blood_vial");

        registerItem(CHUNGUS_DISC, "chungus_disc");
        registerItem(FALLEN_ICON_DISC, "fallen_icon_disc");
        registerItem(DRAUGR_BOSS_DISC, "draugr_boss_disc");
        //registerItem(FRENZIED_SHADE_DISC, "frenzied_shade_disc");
    }

    public static <I extends Item> I registerItem(I item, String name) {
        SoulsWeaponry.ITEM_GROUP_LIST.add(item);
        if (DatagenUtil.isDatagenRunning()) {
            switch (item) {
                case SwordItem s -> ItemTagsProvider.SWORDS.add(item);
                case AxeItem a -> ItemTagsProvider.AXES.add(item);
                case BowItem b -> ItemTagsProvider.BOWS.add(item);
                case CrossbowItem c -> ItemTagsProvider.CROSSBOWS.add(item);
                case MaceItem m -> ItemTagsProvider.MACES.add(item);
                case ArmorItem ar -> ItemTagsProvider.ARMORS.add(item);
                default -> {}
            }
            if (IHasAbilities.getAbility(item.getDefaultStack(), UltraHeavy.class).isPresent()) {
                ItemTagsProvider.HEAVY_WEAPONS.add(item);
            }
            if (item instanceof SoulHarvestingItem) {
                ItemTagsProvider.SOUL_HARVESTING_WEAPONS.add(item);
            }
        }
		return Registry.register(Registries.ITEM, Identifier.of(SoulsWeaponry.ModId, name), item);
	}

    public static <I extends Item> I registerItem(I item, String name, boolean fireproof) {
        registerFireproof(item, fireproof);
        return registerItem(item, name);
    }

    /**
     * Register an item that should be included in the all_weapons advancement
     */
    public static <I extends Item> I registerLegendaryItem(I item, String name, boolean fireproof) {
        if (DatagenUtil.isDatagenRunning()) {
            AdvancementsProvider.ALL_WEAPONS.add(item);
        }
        return registerItem(item, name, fireproof);
    }

    public static <I extends Item> I registerItemRemovableRecipe(I item, String name, boolean removeRecipe, boolean fireproof) {
        RecipeHandler.RECIPE_IDS.put(ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, name), removeRecipe);
        return registerItem(item, name, fireproof);
    }

    public static <I extends Item> I registerArmorItem(I item, String name, boolean removeRecipe, boolean fireproof) {
        if (ConfigConstructor.disable_armor_recipes) {
            return registerItemRemovableRecipe(item, name, true, fireproof);
        } else {
            return registerItemRemovableRecipe(item, name, removeRecipe, fireproof);
        }
    }

    /**
     * Register a weapon that has a recipe that can be disabled
     */
    public static <I extends Item> I registerWeaponItem(I item, String name, boolean removeRecipe, boolean fireproof) {
        if (ConfigConstructor.disable_weapon_recipes) {
            return registerItemRemovableRecipe(item, name, true, fireproof);
        } else {
            return registerItemRemovableRecipe(item, name, removeRecipe, fireproof);
        }
    }

    /**
     * Register a weapon/item that should be included in the all_weapons advancement and has a recipe that can be disabled
     */
    public static <I extends Item> I registerLegendaryWeapon(I item, String name, boolean removeRecipe, boolean fireproof) {
        if (DatagenUtil.isDatagenRunning()) {
            AdvancementsProvider.ALL_WEAPONS.add(item);
        }
        return registerWeaponItem(item, name, removeRecipe, fireproof);
    }

    public static <I extends Item> I registerGunItem(I item, String name, boolean fireproof) {
        if (DatagenUtil.isDatagenRunning()) {
            AdvancementsProvider.ALL_GUNS.add(item);
        }
        return registerItemRemovableRecipe(item, name, ConfigConstructor.disable_gun_recipes, fireproof);
    }

    public static void registerFireproof(Item item, boolean fireproof) {
        if (fireproof) {
            FIREPROOF_ITEMS.add(item);
        }
    }
}

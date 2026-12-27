package net.soulsweaponry.datagen.advancements;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancement.*;
import net.minecraft.advancement.criterion.*;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.DistancePredicate;
import net.minecraft.advancements.critereon.DistanceTrigger;
import net.minecraft.advancements.critereon.EffectsChangedTrigger;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.KilledTrigger;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.MobEffectsPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.registry.*;
import net.soulsweaponry.util.ModTags;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class AdvancementsProvider extends FabricAdvancementProvider {

    /**
     * List that should contain all the weapons that are needed to acquire all_weapons advancement
     */
    public static final List<Item> ALL_WEAPONS = new ArrayList<>();
    public static final List<Item> ALL_GUNS = new ArrayList<>();

    public AdvancementsProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(output, registryLookup);
    }

    @Override
    public void generateAdvancement(HolderLookup.Provider registryLookup, Consumer<AdvancementHolder> consumer) {
        AdvancementHolder root = Advancement.Builder.advancement()
                .display(
                        ItemRegistry.LOST_SOUL, // The display icon
                        Component.translatable("advancements.soulsweapons.root.title"), // Title
                        Component.translatable("advancements.soulsweapons.root.description"), // Description
                        ResourceLocation.parse("textures/gui/advancements/backgrounds/obsidian.png"), // Background image
                        AdvancementType.TASK, // Options: TASK, CHALLENGE, GOAL
                        false, // Show toast top right
                        false, // Announce to chat
                        false // Hidden in the advancement tab
                )
                // The first string used in criterion is the name referenced by other advancements when they want to have 'requirements'
                .addCriterion("crafting_table", InventoryChangeTrigger.TriggerInstance.hasItems(Items.CRAFTING_TABLE))
                .save(consumer, SoulsWeaponry.ModId + ":root"); // "root" is the name

        // Items/base ones
        AdvancementHolder lordSoul = this.generateAdvancement(consumer, "lord_soul", root, ItemRegistry.LORD_SOUL_ROSE,
                AdvancementType.CHALLENGE, true, true, false, ModTags.Items.LORD_SOUL);
        AdvancementHolder moonstone = this.generateAdvancement(consumer, "moonstone", root, ItemRegistry.MOONSTONE,
                AdvancementType.TASK, true, true, false, ItemRegistry.MOONSTONE);
        AdvancementHolder verglas = this.generateAdvancement(consumer, "verglas", root, ItemRegistry.VERGLAS,
                AdvancementType.TASK, true, true, false, ItemRegistry.VERGLAS);
        AdvancementHolder uncertainty = this.generateAdvancement(consumer, "uncertainty", root, ItemRegistry.SHARD_OF_UNCERTAINTY,
                AdvancementType.TASK, true, true, false, ItemRegistry.SHARD_OF_UNCERTAINTY);
        AdvancementHolder demonHeart = this.generateAdvancement(consumer, "demon_heart", root, ItemRegistry.DEMON_HEART,
                AdvancementType.TASK, true, true, false, ItemRegistry.DEMON_HEART);
        AdvancementHolder bloodthirsty = this.generateAdvancement(consumer, "bloodthirsty", demonHeart, WeaponRegistry.BLOODTHIRSTER,
                AdvancementType.TASK, true, true, false,
                InventoryChangeTrigger.TriggerInstance.hasItems(WeaponRegistry.BLOODTHIRSTER),
                EffectsChangedTrigger.TriggerInstance.hasEffects(MobEffectsPredicate.Builder.effects().and(EffectRegistry.BLOODTHIRSTY)));

        // Boss kills
        AdvancementHolder returningKnight = this.generateAdvancement(consumer, "returning_knight", root, ItemRegistry.ARKENSTONE, AdvancementType.CHALLENGE, true, true, false,
                KilledTrigger.TriggerInstance.playerKilledEntity(EntityPredicate.Builder.entity().of(EntityRegistry.RETURNING_KNIGHT)));
        AdvancementHolder draugrBoss = this.generateAdvancement(consumer, "draugr_boss", root, ItemRegistry.ESSENCE_OF_EVENTIDE, AdvancementType.GOAL, true, true, false,
                KilledTrigger.TriggerInstance.playerKilledEntity(EntityPredicate.Builder.entity().of(EntityRegistry.DRAUGR_BOSS)),
                InventoryChangeTrigger.TriggerInstance.hasItems(ItemRegistry.ESSENCE_OF_EVENTIDE));
        AdvancementHolder moonknight = this.generateAdvancement(consumer, "moonknight", draugrBoss, ItemRegistry.ESSENCE_OF_LUMINESCENCE, AdvancementType.CHALLENGE, true, true, false,
                KilledTrigger.TriggerInstance.playerKilledEntity(EntityPredicate.Builder.entity().of(EntityRegistry.MOONKNIGHT)));
        AdvancementHolder decayingKing = this.generateAdvancement(consumer, "end_of_reigns", bloodthirsty, ItemRegistry.WITHERED_DEMON_HEART, AdvancementType.CHALLENGE, true, true, false,
                KilledTrigger.TriggerInstance.playerKilledEntity(EntityPredicate.Builder.entity().of(EntityRegistry.ACCURSED_LORD_BOSS)));
        AdvancementHolder chaosMonarch = this.generateAdvancement(consumer, "ender_of_world_ender", uncertainty, ArmorRegistry.CHAOS_CROWN, AdvancementType.CHALLENGE, true, true, false,
                KilledTrigger.TriggerInstance.playerKilledEntity(EntityPredicate.Builder.entity().of(EntityRegistry.CHAOS_MONARCH)));

        // Armor
        AdvancementHolder arkenplate = this.generateAdvancement(consumer, "arkenplate", returningKnight, ArmorRegistry.ARKENPLATE,
                AdvancementType.TASK, true, true, false, ArmorRegistry.ARKENPLATE);
        AdvancementHolder infusedArkenplate = this.generateAdvancement(consumer, "infused_arkenplate", arkenplate, ArmorRegistry.ENHANCED_ARKENPLATE,
                AdvancementType.CHALLENGE, true, true, false, ArmorRegistry.ENHANCED_ARKENPLATE);
        AdvancementHolder hallowheart = this.generateAdvancement(consumer, "hallowheart", decayingKing, ArmorRegistry.WITHERED_CHEST,
                AdvancementType.TASK, true, true, false, ArmorRegistry.WITHERED_CHEST);
        AdvancementHolder infusedHallowheart = this.generateAdvancement(consumer, "infused_hallowheart", hallowheart, ArmorRegistry.ENHANCED_WITHERED_CHEST,
                AdvancementType.CHALLENGE, true, true, false, ArmorRegistry.ENHANCED_WITHERED_CHEST);

        // Guns
        AdvancementHolder pistol = this.generateAdvancement(consumer, "hunter_pistol", root, GunRegistry.HUNTER_PISTOL,
                AdvancementType.GOAL, true, true, false, GunRegistry.HUNTER_PISTOL);
        AdvancementHolder blunderbuss = this.generateAdvancement(consumer, "blunderbuss", pistol, GunRegistry.BLUNDERBUSS,
                AdvancementType.GOAL, true, true, false, GunRegistry.BLUNDERBUSS);
        AdvancementHolder gatlingGun = this.generateAdvancement(consumer, "gatling_gun", blunderbuss, GunRegistry.GATLING_GUN,
                AdvancementType.GOAL, true, true, false, GunRegistry.GATLING_GUN);
        AdvancementHolder cannon = this.generateAdvancement(consumer, "cannon", gatlingGun, GunRegistry.HUNTER_CANNON,
                AdvancementType.GOAL, true, true, false, GunRegistry.HUNTER_CANNON);

        // Weapons
        AdvancementHolder bluemoonSwords = this.generateAdvancementAcceptEither(consumer, "bluemoon_tools", moonstone, WeaponRegistry.BLUEMOON_GREATSWORD,
                AdvancementType.TASK, true, true, false,
                WeaponRegistry.BLUEMOON_GREATSWORD, WeaponRegistry.BLUEMOON_SHORTSWORD);
        AdvancementHolder moonlightSwords = this.generateAdvancementAcceptEither(consumer, "moonlight_tools", bluemoonSwords, WeaponRegistry.MOONLIGHT_GREATSWORD,
                AdvancementType.GOAL, true, true, false,
                WeaponRegistry.MOONLIGHT_GREATSWORD, WeaponRegistry.MOONLIGHT_SHORTSWORD);
        AdvancementHolder allMoonlight = this.generateAdvancement(consumer, "all_moonlight_weapons", moonlightSwords, WeaponRegistry.DARK_MOON_GREATSWORD,
                AdvancementType.GOAL, true, true, false,
                WeaponRegistry.MOONLIGHT_GREATSWORD, WeaponRegistry.MOONLIGHT_SHORTSWORD, WeaponRegistry.BLUEMOON_GREATSWORD, WeaponRegistry.BLUEMOON_SHORTSWORD,
                WeaponRegistry.MOONVEIL, WeaponRegistry.DARK_MOON_GREATSWORD, WeaponRegistry.PURE_MOONLIGHT_GREATSWORD, WeaponRegistry.HOLY_MOONLIGHT_GREATSWORD, WeaponRegistry.HOLY_MOONLIGHT_SWORD);
        AdvancementHolder transformScythe = this.generateAdvancementAcceptEither(consumer, "transform_scythe", lordSoul, WeaponRegistry.DARKIN_SCYTHE_PRE,
                AdvancementType.CHALLENGE, true, true, false,
                WeaponRegistry.DARKIN_SCYTHE_PRIME, WeaponRegistry.SHADOW_ASSASSIN_SCYTHE);
        AdvancementHolder rageblade = this.generateAdvancement(consumer, "rageblade", lordSoul, WeaponRegistry.GUINSOOS_RAGEBLADE,
                AdvancementType.GOAL, true, true, false, WeaponRegistry.GUINSOOS_RAGEBLADE);
        AdvancementHolder nightfall = this.generateAdvancement(consumer, "nightfall", returningKnight, WeaponRegistry.NIGHTFALL,
                AdvancementType.GOAL, true, true, false, WeaponRegistry.NIGHTFALL);
        AdvancementHolder dragonslayerSwordspear = this.generateAdvancement(consumer, "dragonslayer_swordspear", lordSoul, WeaponRegistry.DRAGONSLAYER_SWORDSPEAR,
                AdvancementType.GOAL, true, true, false, WeaponRegistry.DRAGONSLAYER_SWORDSPEAR);
        AdvancementHolder leviathanAxe = this.generateAdvancement(consumer, "leviathan_axe", verglas, WeaponRegistry.LEVIATHAN_AXE,
                AdvancementType.GOAL, true, true, false, WeaponRegistry.LEVIATHAN_AXE);
        AdvancementHolder whirligigSawblade = this.generateAdvancement(consumer, "whirligig_sawblade", lordSoul, WeaponRegistry.WHIRLIGIG_SAWBLADE,
                AdvancementType.GOAL, true, true, false, WeaponRegistry.WHIRLIGIG_SAWBLADE);
        AdvancementHolder heapOfIron = this.generateAdvancement(consumer, "heap_of_iron", root, WeaponRegistry.GUTS_SWORD,
                AdvancementType.GOAL, true, true, false, WeaponRegistry.GUTS_SWORD);
        AdvancementHolder wands = this.generateAdvancement(consumer, "lords_on_stick", chaosMonarch, WeaponRegistry.DRAGON_STAFF,
                AdvancementType.GOAL, true, true, false, WeaponRegistry.DRAGON_STAFF, WeaponRegistry.WITHERED_WABBAJACK);
        AdvancementHolder trickWeapon = this.generateAdvancement(consumer, "trickweapon", pistol, WeaponRegistry.HOLY_GREATSWORD,
                AdvancementType.GOAL, true, true, false, ModTags.Items.TRICK_WEAPONS);
        AdvancementHolder hodirGlaive = this.generateAdvancement(consumer, "glaive_of_hodir", lordSoul, WeaponRegistry.GLAIVE_OF_HODIR,
                AdvancementType.GOAL, true, true, false, WeaponRegistry.GLAIVE_OF_HODIR);
        AdvancementHolder excalibur = this.generateAdvancement(consumer, "excalibur", lordSoul, WeaponRegistry.EXCALIBUR,
                AdvancementType.CHALLENGE, true, true, false,
                InventoryChangeTrigger.TriggerInstance.hasItems(WeaponRegistry.EXCALIBUR),
                KilledTrigger.TriggerInstance.playerKilledEntity(EntityPredicate.Builder.entity().of(EntityType.WARDEN)));

        // Special
        AdvancementHolder chaosOrb = this.generateAdvancement(consumer, "chaos_orb", decayingKing, ItemRegistry.CHAOS_ORB,
                AdvancementType.GOAL, true, true, false, ItemRegistry.CHAOS_ORB);
        AdvancementHolder killDayNightBoss = this.generateAdvancement(consumer, "kill_day_night_boss", chaosOrb, ItemRegistry.LORD_SOUL_DAY_STALKER,
                AdvancementType.CHALLENGE, true, true, false, ModTags.Items.DUO_BOSS_SOULS);
        AdvancementHolder dreamOn = this.generateAdvancement(consumer, "dream_on", lordSoul, Items.GOLDEN_BOOTS,
                AdvancementType.CHALLENGE, true, true, false,
                DistanceTrigger.TriggerInstance.fallFromHeight(
                        EntityPredicate.Builder.entity().effects(MobEffectsPredicate.Builder.effects().and(EffectRegistry.CALCULATED_FALL)),
                        DistancePredicate.vertical(MinMaxBounds.Doubles.atLeast(50.0f)),
                        LocationPredicate.Builder.atYLocation(MinMaxBounds.Doubles.ANY)
                ));
        AdvancementHolder allWeapons = this.generateAdvancement(consumer, "all_weapons", allMoonlight, ItemRegistry.LORD_SOUL_PURPLE,
                AdvancementType.CHALLENGE, true, true, false, ALL_WEAPONS.toArray(Item[]::new));
    }

    /**
     * Advancement for when acquiring an item in a specific tag
     */
    public AdvancementHolder generateAdvancement(Consumer<AdvancementHolder> consumer, String advancementId, AdvancementHolder root, Item display,
                                           AdvancementType frame, boolean showToast, boolean announceToChat, boolean hidden, TagKey<Item> tagCondition) {
        return this.generateAdvancement(consumer, advancementId, root, display, frame, showToast, announceToChat, hidden,
                InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(tagCondition).build()));
    }

    /**
     * Advancement for when acquiring an item or multiple items (all items must be acquired if multiple are stated)
     */
    public AdvancementHolder generateAdvancement(Consumer<AdvancementHolder> consumer, String advancementId, AdvancementHolder root, Item display,
                                           AdvancementType frame, boolean showToast, boolean announceToChat, boolean hidden, Item... itemCondition) {
        Advancement.Builder builder = this.generateAdvancementBase(root, display, advancementId, frame, showToast, announceToChat, hidden);
        for (Item item : itemCondition) {
            builder.addCriterion(
                    item.toString(),
                    InventoryChangeTrigger.TriggerInstance.hasItems(item)
            );
        }
        return builder.save(consumer, SoulsWeaponry.ModId + ":" + advancementId);
    }

    /**
     * Helper method for building advancement based on conditions, such as {@code InventoryChangedCriterion.Conditions} or {@code OnKilledCriterion.Conditions}
     */
    public AdvancementHolder generateAdvancement(Consumer<AdvancementHolder> consumer, String advancementId, AdvancementHolder root, Item display,
                                           AdvancementType frame, boolean showToast, boolean announceToChat, boolean hidden, Criterion<?>... conditions) {
        Advancement.Builder builder = this.generateAdvancementBase(root, display, advancementId, frame, showToast, announceToChat, hidden);
        for (int i = 0; i < conditions.length; i++) {
            builder.addCriterion("condition_" + i, conditions[i]);
        }
        return builder.save(consumer, SoulsWeaponry.ModId + ":" + advancementId);
    }

    /**
     * Advancement for when acquiring either of multiple items
     */
    public AdvancementHolder generateAdvancementAcceptEither(Consumer<AdvancementHolder> consumer, String advancementId, AdvancementHolder root, Item display,
                                           AdvancementType frame, boolean showToast, boolean announceToChat, boolean hidden, Item... itemCondition) {
        Advancement.Builder builder = this.generateAdvancementBase(root, display, advancementId, frame, showToast, announceToChat, hidden);
        List<String> criteriaNames = new ArrayList<>();
        for (Item item : itemCondition) {
            String itemName = item.toString();
            builder.addCriterion(itemName, InventoryChangeTrigger.TriggerInstance.hasItems(item));
            criteriaNames.add(itemName);
        }
        // Single requirement to accept either of the items
        builder.requirements(AdvancementRequirements.anyOf(criteriaNames));
        return builder.save(consumer, SoulsWeaponry.ModId + ":" + advancementId);
    }

    /**
     * Helper method to generate an advancement base for the mod. NB! You still need to add conditions yourself!
     */
    public Advancement.Builder generateAdvancementBase(AdvancementHolder root, Item display, String advancementId,
                                           AdvancementType frame, boolean showToast, boolean announceToChat, boolean hidden) {
        return Advancement.Builder.advancement()
                .parent(root)
                .display(
                        display,
                        Component.translatable("advancements.soulsweapons." + advancementId + ".title"),
                        Component.translatable("advancements.soulsweapons." + advancementId + ".description"),
                        null, // children to parent advancements don't need a background set
                        frame,
                        showToast,
                        announceToChat,
                        hidden
                );
    }
}

package net.soulsweaponry.registry;

import com.google.common.collect.Lists;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.datagen.DatagenUtil;
import net.soulsweaponry.datagen.loot_tables.EntityLootTablesProvider;
import net.soulsweaponry.entity.AreaEffectSphere;
import net.soulsweaponry.entity.ai.goal.NightProwlerGoal;
import net.soulsweaponry.entity.mobs.*;
import net.soulsweaponry.entity.projectile.*;
import net.soulsweaponry.entity.projectile.arrow.ChargedArrow;
import net.soulsweaponry.entity.projectile.arrow.MoonlightArrow;
import net.soulsweaponry.entity.projectile.arrow.SilverArrow;
import net.soulsweaponry.entity.projectile.arrow.TrueDamageArrow;
import net.soulsweaponry.entity.projectile.noclip.*;

public class EntityRegistry {

    private static final String ModId = SoulsWeaponry.ModId;
    public static final EntityType<WitheredDemon> WITHERED_DEMON = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "withered_demon"), EntityType.Builder.of(WitheredDemon::new, MobCategory.MONSTER).sized(0.9f, 2f).build());
    public static final EntityType<AccursedLordBoss> ACCURSED_LORD_BOSS = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "accursed_lord_boss"), EntityType.Builder.of(AccursedLordBoss::new, MobCategory.MONSTER).sized(3F, 6F).build());
    public static final EntityType<DraugrBoss> DRAUGR_BOSS = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "draugr_boss"), EntityType.Builder.of(DraugrBoss::new, MobCategory.MONSTER).sized(1.5F, 3F).build());
    public static final EntityType<NightShade> NIGHT_SHADE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "night_shade"), EntityType.Builder.of(NightShade::new, MobCategory.MONSTER).sized(1.5F, 3.5F).build());
    public static final EntityType<ReturningKnight> RETURNING_KNIGHT = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "returning_knight"), EntityType.Builder.of(ReturningKnight::new, MobCategory.MONSTER).sized(3F, 8F).build());
    public static final EntityType<Remnant> REMNANT = Registry.register(BuiltInRegistries.ENTITY_TYPE ,ResourceLocation.fromNamespaceAndPath(ModId, "remnant"), EntityType.Builder.of(Remnant::new, MobCategory.CREATURE).sized(0.7f, 1.95F).build()); // 0.6F, 1.95F (zombie hitbox)
    public static final EntityType<DarkSorcerer> DARK_SORCERER = Registry.register(BuiltInRegistries.ENTITY_TYPE ,ResourceLocation.fromNamespaceAndPath(ModId, "dark_sorcerer"), EntityType.Builder.of(DarkSorcerer::new, MobCategory.CREATURE).sized(0.7F, 1.95F).build());
    public static final EntityType<BigChungus> BIG_CHUNGUS = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "big_chungus"), EntityType.Builder.of(BigChungus::new, MobCategory.MONSTER).sized(0.75f, 1f).build());
    public static final EntityType<SoulReaperGhost> SOUL_REAPER_GHOST = Registry.register(BuiltInRegistries.ENTITY_TYPE ,ResourceLocation.fromNamespaceAndPath(ModId, "soul_reaper_ghost"), EntityType.Builder.of(SoulReaperGhost::new, MobCategory.CREATURE).sized(0.7F, 1.95F).build());
    public static final EntityType<Forlorn> FORLORN = Registry.register(BuiltInRegistries.ENTITY_TYPE ,ResourceLocation.fromNamespaceAndPath(ModId, "forlorn"), EntityType.Builder.of(Forlorn::new, MobCategory.CREATURE).sized(0.7F, 1.95F).build());
    public static final EntityType<EvilForlorn> EVIL_FORLORN = Registry.register(BuiltInRegistries.ENTITY_TYPE ,ResourceLocation.fromNamespaceAndPath(ModId, "evil_forlorn"), EntityType.Builder.of(EvilForlorn::new, MobCategory.MONSTER).sized(0.7F, 1.95F).build());
    public static final EntityType<Soulmass> SOULMASS = Registry.register(BuiltInRegistries.ENTITY_TYPE ,ResourceLocation.fromNamespaceAndPath(ModId, "soulmass"), EntityType.Builder.of(Soulmass::new, MobCategory.CREATURE).sized(2.7F, 3.5F).build());
    public static final EntityType<ChaosMonarch> CHAOS_MONARCH = Registry.register(BuiltInRegistries.ENTITY_TYPE ,ResourceLocation.fromNamespaceAndPath(ModId, "chaos_monarch"), EntityType.Builder.of(ChaosMonarch::new, MobCategory.MONSTER).sized(2.5F, 6F).build());
    public static final EntityType<Moonknight> MOONKNIGHT = Registry.register(BuiltInRegistries.ENTITY_TYPE ,ResourceLocation.fromNamespaceAndPath(ModId, "moonknight"), EntityType.Builder.of(Moonknight::new, MobCategory.MONSTER).sized(3F, 8F).build());
    public static final EntityType<FrostGiant> FROST_GIANT = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "frost_giant"), EntityType.Builder.of(FrostGiant::new, MobCategory.MONSTER).sized(1.25F, 2.6F).build());
    public static final EntityType<RimeSpectre> RIME_SPECTRE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "rime_spectre"), EntityType.Builder.of(RimeSpectre::new, MobCategory.MONSTER).sized(1F, 2F).build());
    public static final EntityType<DayStalker> DAY_STALKER = registerWithSpawnEgg(EntityType.Builder.of(DayStalker::new, MobCategory.MONSTER).sized(3.5F, 5.5F).build(), "day_stalker", 0x212121, 0xff8000);
    public static final EntityType<NightProwler> NIGHT_PROWLER = registerWithSpawnEgg(EntityType.Builder.of(NightProwler::new, MobCategory.MONSTER).sized(3.5F, 5.5F).build(), "night_prowler", 0x345385, 0xff177c);
    public static final EntityType<WarmthEntity> WARMTH_ENTITY = registerWithSpawnEgg(EntityType.Builder.of(WarmthEntity::new, MobCategory.MONSTER).sized(1f, 1f).build(), "warmth_entity", 0xdb8700, 0xfff7eb);

    public static final EntityType<MoonlightProjectile> MOONLIGHT_ENTITY_TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "moonlight_projectile"), EntityType.Builder.<MoonlightProjectile>of(MoonlightProjectile::new, MobCategory.MISC).sized(1F, 1F).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<MoonlightProjectile> MOONLIGHT_BIG_ENTITY_TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "big_moonlight_projectile"), EntityType.Builder.<MoonlightProjectile>of(MoonlightProjectile::new, MobCategory.MISC).sized(2F, 1F).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<MoonlightProjectile> DARK_MOON_PROJECTILE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "dark_moon_projectile"), EntityType.Builder.<MoonlightProjectile>of(MoonlightProjectile::new, MobCategory.MISC).sized(2F, 1F).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<MoonlightProjectile> VERTICAL_MOONLIGHT_ENTITY_TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "vertical_moonlight_projectile"), EntityType.Builder.<MoonlightProjectile>of(MoonlightProjectile::new, MobCategory.MISC).sized(1F, 3F).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<MoonlightProjectile> HORIZONTAL_MOONLIGHT_ENTITY_TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "horizontal_moonlight_projectile"), EntityType.Builder.<MoonlightProjectile>of(MoonlightProjectile::new, MobCategory.MISC).sized(3F, 1F).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<MoonlightProjectile> SUNLIGHT_PROJECTILE_SMALL = registerEntity("sunlight_projectile_small", EntityType.Builder.<MoonlightProjectile>of(MoonlightProjectile::new, MobCategory.MISC).sized(1F, 1F).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<MoonlightProjectile> SUNLIGHT_PROJECTILE_BIG = registerEntity("sunlight_projectile_big", EntityType.Builder.<MoonlightProjectile>of(MoonlightProjectile::new, MobCategory.MISC).sized(2F, 1F).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<MoonlightProjectile> VERTICAL_SUNLIGHT_PROJECTILE = registerEntity("vertical_sunlight_projectile", EntityType.Builder.<MoonlightProjectile>of(MoonlightProjectile::new, MobCategory.MISC).sized(1F, 3F).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<DragonslayerSwordspearEntity> SWORDSPEAR_ENTITY_TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "swordspear_entity"), EntityType.Builder.<DragonslayerSwordspearEntity>of(DragonslayerSwordspearEntity::new, MobCategory.MISC).sized(1F, 1F).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<CometSpearEntity> COMET_SPEAR_ENTITY_TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "comet_spear_entity"), EntityType.Builder.<CometSpearEntity>of(CometSpearEntity::new, MobCategory.MISC).sized(1F, 1F).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<ChargedArrow> CHARGED_ARROW_ENTITY_TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "charged_arrow_entity"), EntityType.Builder.<ChargedArrow>of(ChargedArrow::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<SilverBulletEntity> SILVER_BULLET_ENTITY_TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "silver_bullet_entity"), EntityType.Builder.<SilverBulletEntity>of(SilverBulletEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<Cannonball> CANNONBALL = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "cannonball_entity_type"), EntityType.Builder.<Cannonball>of(Cannonball::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<LeviathanAxeEntity> LEVIATHAN_AXE_ENTITY_TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "leviathan_axe_entity"), EntityType.Builder.<LeviathanAxeEntity>of(LeviathanAxeEntity::new, MobCategory.MISC).sized(.5F, 1F).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<MjolnirProjectile> MJOLNIR_ENTITY_TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "mjolnir_entity"), EntityType.Builder.<MjolnirProjectile>of(MjolnirProjectile::new, MobCategory.MISC).sized(.75F, .75F).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<FreyrSwordEntity> FREYR_SWORD_ENTITY_TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "freyr_sword_entity"), EntityType.Builder.<FreyrSwordEntity>of(FreyrSwordEntity::new, MobCategory.MISC).sized(.3F, 2F).build());
    public static final EntityType<ShadowOrb> SHADOW_ORB = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "shadow_orb_entity"), EntityType.Builder.<ShadowOrb>of(ShadowOrb::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(30).build());
    public static final EntityType<DraupnirSpearEntity> DRAUPNIR_SPEAR_TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "draupnir_spear_entity"), EntityType.Builder.<DraupnirSpearEntity>of(DraupnirSpearEntity::new, MobCategory.MISC).sized(1F, 1F).clientTrackingRange(4).updateInterval(30).build());
    public static final EntityType<AreaEffectSphere> AREA_EFFECT_SPHERE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "area_effect_sphere"), EntityType.Builder.<AreaEffectSphere>of(AreaEffectSphere::new, MobCategory.MISC).sized(3F, 3F).fireImmune().clientTrackingRange(4).updateInterval(Integer.MAX_VALUE).build());
    public static final EntityType<DragonStaffProjectile> DRAGON_STAFF_PROJECTILE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "dragon_staff_projectile"), EntityType.Builder.<DragonStaffProjectile>of(DragonStaffProjectile::new, MobCategory.MISC).sized(1F, 1F).clientTrackingRange(4).updateInterval(10).build());
    public static final EntityType<WitheredWabbajackProjectile> WITHERED_WABBAJACK_PROJECTILE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "withered_wabbajack_projectile"), EntityType.Builder.<WitheredWabbajackProjectile>of(WitheredWabbajackProjectile::new, MobCategory.MISC).sized(0.3125f, 0.3125f).clientTrackingRange(4).updateInterval(10).build());
    public static final EntityType<ChaosSkull> CHAOS_SKULL = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "chaos_skull"), EntityType.Builder.<ChaosSkull>of(ChaosSkull::new, MobCategory.MISC).sized(0.4f, 0.4f).clientTrackingRange(4).updateInterval(10).build());
    public static final EntityType<ChaosOrbEntity> CHAOS_ORB_ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "chaos_orb_entity"), EntityType.Builder.<ChaosOrbEntity>of(ChaosOrbEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(4).updateInterval(10).build());
    public static final EntityType<GrowingFireball> GROWING_FIREBALL_ENTITY = registerEntity("growing_fireball", EntityType.Builder.<GrowingFireball>of(GrowingFireball::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(10).updateInterval(20).build());
    public static final EntityType<NightSkull> NIGHT_SKULL = registerEntity("night_skull", EntityType.Builder.<NightSkull>of(NightSkull::new, MobCategory.MISC).sized(0.5f, 0.75f).clientTrackingRange(15).updateInterval(20).build());
    public static final EntityType<FogEntity> FOG_ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "fog_entity"), EntityType.Builder.of(FogEntity::new, MobCategory.MISC).sized(8f, 3f).fireImmune().clientTrackingRange(4).updateInterval(Integer.MAX_VALUE).build());
    public static final EntityType<BlackflameSnakeEntity> BLACKFLAME_SNAKE_ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "blackflame_snake_entity"), EntityType.Builder.<BlackflameSnakeEntity>of(BlackflameSnakeEntity::new, MobCategory.MISC).sized(2f, 2f).fireImmune().clientTrackingRange(4).updateInterval(Integer.MAX_VALUE).build());
    public static final EntityType<NoDragWitherSkull> NO_DRAG_WITHER_SKULL = registerEntity("no_drag_wither_skull", EntityType.Builder.of(NoDragWitherSkull::new, MobCategory.MISC).sized(0.3125f, 0.3125f).clientTrackingRange(15).updateInterval(20).build());
    public static final EntityType<NightProwlerGoal.DeathSpiralEntity> DEATH_SPIRAL_ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "death_spiral"), EntityType.Builder.of(NightProwlerGoal.DeathSpiralEntity::new, MobCategory.MISC).sized(2f, 2f).fireImmune().clientTrackingRange(4).updateInterval(Integer.MAX_VALUE).build());
    public static final EntityType<NightsEdge> NIGHTS_EDGE = registerEntity("nights_edge", EntityType.Builder.of(NightsEdge::new, MobCategory.MISC).sized(0.75f, 2f).clientTrackingRange(6).updateInterval(Integer.MAX_VALUE).build());
    public static final EntityType<NightWaveEntity> NIGHT_WAVE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "night_wave"), EntityType.Builder.of(NightWaveEntity::new, MobCategory.MISC).sized(3.5f, 1f).fireImmune().clientTrackingRange(4).updateInterval(Integer.MAX_VALUE).build());
    public static final EntityType<FlamePillar> FLAME_PILLAR = registerEntity("flame_pillar", EntityType.Builder.<FlamePillar>of(FlamePillar::new, MobCategory.MISC).sized(1.5f, 1.5f).fireImmune().clientTrackingRange(4).updateInterval(Integer.MAX_VALUE).build());
    public static final EntityType<TrueDamageArrow> KRAKEN_SLAYER_PROJECTILE = registerEntity("kraken_slayer_projectile", EntityType.Builder.<TrueDamageArrow>of(TrueDamageArrow::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<MoonlightArrow> MOONLIGHT_ARROW = registerEntity("moonlight_arrow", EntityType.Builder.<MoonlightArrow>of(MoonlightArrow::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<ArrowStormEntity> ARROW_STORM_ENTITY = registerEntity("arrow_storm_entity", EntityType.Builder.of(ArrowStormEntity::new, MobCategory.MISC).sized(3f, 1.5f).fireImmune().clientTrackingRange(4).updateInterval(Integer.MAX_VALUE).build());
    public static final EntityType<HolyMoonlightPillar> HOLY_MOONLIGHT_PILLAR = registerEntity("holy_moonlight_pillar", EntityType.Builder.of(HolyMoonlightPillar::new, MobCategory.MISC).sized(1.85f, 1.85f).fireImmune().clientTrackingRange(4).updateInterval(Integer.MAX_VALUE).build());
    public static final EntityType<WarmupLightningEntity> WARMUP_LIGHTNING = registerEntity("warmup_lightning", EntityType.Builder.of(WarmupLightningEntity::new, MobCategory.MISC).sized(1.5f, 1.5f).fireImmune().clientTrackingRange(4).updateInterval(Integer.MAX_VALUE).build());
    public static final EntityType<GhostGlaiveEntity> GHOST_GLAIVE_TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "ghost_glaive"), EntityType.Builder.<GhostGlaiveEntity>of(GhostGlaiveEntity::new, MobCategory.MISC).sized(1F, 1F).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<MoonveilWave> MOONVEIL_HORIZONTAL = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "moonveil_horizontal"), EntityType.Builder.<MoonveilWave>of(MoonveilWave::new, MobCategory.MISC).sized(4.5f, 0.5f).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<MoonveilWave> MOONVEIL_VERTICAL = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "moonveil_vertical"), EntityType.Builder.<MoonveilWave>of(MoonveilWave::new, MobCategory.MISC).sized(0.5f, 3.0f).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<BlackflameExplosionEntity> BLACKFLAME_EXPLOSION_ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "blackflame_explosion_entity"), EntityType.Builder.<BlackflameExplosionEntity>of(BlackflameExplosionEntity::new, MobCategory.MISC).sized(2f, 2f).fireImmune().clientTrackingRange(4).updateInterval(Integer.MAX_VALUE).build());
    public static final EntityType<AbsorbedProjectilesOrb> ABSORBED_PROJECTILES_ORB_ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, "absorbed_projectiles_orb_entity"), EntityType.Builder.<AbsorbedProjectilesOrb>of(AbsorbedProjectilesOrb::new, MobCategory.MISC).sized(1f, 1f).fireImmune().clientTrackingRange(4).updateInterval(Integer.MAX_VALUE).build());
    public static final EntityType<SilverArrow> SILVER_ARROW = registerEntity("silver_arrow", EntityType.Builder.<SilverArrow>of(SilverArrow::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(4).updateInterval(20).build());
    public static final EntityType<FrozenLightning> FROZEN_LIGHTNING = registerEntity("frozen_lightning", EntityType.Builder.<FrozenLightning>of(FrozenLightning::new, MobCategory.MISC).sized(2f, 5f).clientTrackingRange(16).updateInterval(20).build());
    public static final EntityType<PrimedTnt> CHUNGUS_HEAD = registerEntity("chungus_head", EntityType.Builder.<PrimedTnt>of(PrimedTnt::new, MobCategory.MISC).sized(1f, 1f).clientTrackingRange(16).updateInterval(20).build());
    public static final EntityType<AirCombustion> AIR_COMBUSTION = registerEntity("air_combustion", EntityType.Builder.<AirCombustion>of(AirCombustion::new, MobCategory.MISC).sized(1f, 1f).clientTrackingRange(16).updateInterval(20).build());
    public static final EntityType<MoltenMetal> MOLTEN_METAL = registerEntity("molten_metal", EntityType.Builder.<MoltenMetal>of(MoltenMetal::new, MobCategory.MISC).sized(1f, 0.3f).clientTrackingRange(16).updateInterval(20).build());

    public static final Item WITHERED_DEMON_SPAWN_EGG = new SpawnEggItem(WITHERED_DEMON, 10027008, 0, new Item.Properties());
    public static final Item ACCURSED_LORD_BOSS_SPAWN_EGG = new SpawnEggItem(ACCURSED_LORD_BOSS, 0, 10027008, new Item.Properties());
    public static final Item DRAUGR_BOSS_SPAWN_EGG = new SpawnEggItem(DRAUGR_BOSS, 10263708, 7694143, new Item.Properties());
    public static final Item NIGHT_SHADE_SPAWN_EGG = new SpawnEggItem(NIGHT_SHADE, 398638, 16576575, new Item.Properties());
    public static final Item RETURNING_KNIGHT_SPAWN_EGG = new SpawnEggItem(RETURNING_KNIGHT, 2251096, 6554982, new Item.Properties());
    public static final Item REMNANT_SPAWN_EGG = new SpawnEggItem(REMNANT, 6447971, 65514, new Item.Properties());
    public static final Item DARK_SORCERER_SPAWN_EGG = new SpawnEggItem(DARK_SORCERER, 0, 2572343, new Item.Properties());
    public static final Item BIG_CHUNGUS_SPAWN_EGG = new SpawnEggItem(BIG_CHUNGUS, 12636653, 0, new Item.Properties());
    public static final Item SOUL_REAPER_GHOST_SPAWN_EGG = new SpawnEggItem(SOUL_REAPER_GHOST, 13480150, 13200614, new Item.Properties());
    public static final Item FORLORN_SPAWN_EGG = new SpawnEggItem(FORLORN, 4859716, 5701896, new Item.Properties());
    public static final Item EVIL_FORLORN_SPAWN_EGG = new SpawnEggItem(EVIL_FORLORN, 5701896, 4859716, new Item.Properties());
    public static final Item SOULMASS_SPAWN_EGG = new SpawnEggItem(SOULMASS, 4494266, 9658504, new Item.Properties());
    public static final Item CHAOS_MONARCH_SPAWN_EGG = new SpawnEggItem(CHAOS_MONARCH, 4325468, 0, new Item.Properties());
    public static final Item MOONKNIGHT_SPAWN_EGG = new SpawnEggItem(MOONKNIGHT, 13357520, 390585, new Item.Properties());
    public static final Item FROST_GIANT_SPAWN_EGG = new SpawnEggItem(FROST_GIANT, 0x02523f, 0x46dffa, new Item.Properties());
    public static final Item RIME_SPECTRE_SPAWN_EGG = new SpawnEggItem(RIME_SPECTRE, 0x6ae6fc, 0x064854, new Item.Properties());

    public static void init() {
        FabricDefaultAttributeRegistry.register(WITHERED_DEMON, WitheredDemon.createDemonAttributes());
        FabricDefaultAttributeRegistry.register(ACCURSED_LORD_BOSS, AccursedLordBoss.createDemonAttributes());
        FabricDefaultAttributeRegistry.register(DRAUGR_BOSS, DraugrBoss.createBossAttributes());
        FabricDefaultAttributeRegistry.register(NIGHT_SHADE, NightShade.createBossAttributes());
        FabricDefaultAttributeRegistry.register(RETURNING_KNIGHT, ReturningKnight.createBossAttributes());
        FabricDefaultAttributeRegistry.register(BIG_CHUNGUS, BigChungus.createChungusAttributes());
        FabricDefaultAttributeRegistry.register(REMNANT, Remnant.createRemnantAttributes());
        FabricDefaultAttributeRegistry.register(DARK_SORCERER, DarkSorcerer.createSorcererAttributes());
        FabricDefaultAttributeRegistry.register(SOUL_REAPER_GHOST, SoulReaperGhost.createGhostAttributes());
        FabricDefaultAttributeRegistry.register(FORLORN, Forlorn.createForlornAttributes());
        FabricDefaultAttributeRegistry.register(EVIL_FORLORN, EvilForlorn.createForlornAttributes());
        FabricDefaultAttributeRegistry.register(SOULMASS, Soulmass.createSoulmassAttributes());
        FabricDefaultAttributeRegistry.register(CHAOS_MONARCH, ChaosMonarch.createBossAttributes());
        FabricDefaultAttributeRegistry.register(FREYR_SWORD_ENTITY_TYPE, FreyrSwordEntity.createEntityAttributes());
        FabricDefaultAttributeRegistry.register(MOONKNIGHT, Moonknight.createBossAttributes());
        FabricDefaultAttributeRegistry.register(FROST_GIANT, FrostGiant.createGiantAttributes());
        FabricDefaultAttributeRegistry.register(RIME_SPECTRE, RimeSpectre.createSpectreAttributes());
        FabricDefaultAttributeRegistry.register(WARMTH_ENTITY, WarmthEntity.createEntityAttributes());
        FabricDefaultAttributeRegistry.register(DAY_STALKER, DayStalker.createBossAttributes());
        FabricDefaultAttributeRegistry.register(NIGHT_PROWLER, NightProwler.createBossAttributes());
        FabricDefaultAttributeRegistry.register(NIGHTS_EDGE, NightsEdge.createAttributes());

        ItemRegistry.registerItem(WITHERED_DEMON_SPAWN_EGG, "withered_demon_spawn_egg");
        ItemRegistry.registerItem(ACCURSED_LORD_BOSS_SPAWN_EGG, "accursed_lord_boss_spawn_egg");
        ItemRegistry.registerItem(DRAUGR_BOSS_SPAWN_EGG, "draugr_boss_spawn_egg");
        ItemRegistry.registerItem(NIGHT_SHADE_SPAWN_EGG, "night_shade_spawn_egg");
        ItemRegistry.registerItem(RETURNING_KNIGHT_SPAWN_EGG, "returning_knight_spawn_egg");
        ItemRegistry.registerItem(BIG_CHUNGUS_SPAWN_EGG, "big_chungus_spawn_egg");
        ItemRegistry.registerItem(REMNANT_SPAWN_EGG, "remnant_spawn_egg");
        ItemRegistry.registerItem(DARK_SORCERER_SPAWN_EGG, "dark_sorcerer_spawn_egg");
        ItemRegistry.registerItem(SOUL_REAPER_GHOST_SPAWN_EGG, "soul_reaper_ghost_spawn_egg");
        ItemRegistry.registerItem(FORLORN_SPAWN_EGG, "forlorn_spawn_egg");
        ItemRegistry.registerItem(EVIL_FORLORN_SPAWN_EGG, "evil_forlorn_spawn_egg");
        ItemRegistry.registerItem(SOULMASS_SPAWN_EGG, "soulmass_spawn_egg");
        ItemRegistry.registerItem(CHAOS_MONARCH_SPAWN_EGG, "chaos_monarch_spawn_egg");
        ItemRegistry.registerItem(MOONKNIGHT_SPAWN_EGG, "moonknight_spawn_egg");
        ItemRegistry.registerItem(FROST_GIANT_SPAWN_EGG, "frost_giant_spawn_egg");
        ItemRegistry.registerItem(RIME_SPECTRE_SPAWN_EGG, "rime_spectre_spawn_egg");

        if (DatagenUtil.isDatagenRunning()) {
            registerBossDrops("accursed_lord_boss", ItemRegistry.LORD_SOUL_RED, WeaponRegistry.DARKIN_BLADE, ItemRegistry.WITHERED_DEMON_HEART);
            registerBossDrops("chaos_monarch", WeaponRegistry.WITHERED_WABBAJACK, ItemRegistry.LORD_SOUL_VOID, ArmorRegistry.CHAOS_CROWN, ArmorRegistry.CHAOS_ROBES, Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, ItemRegistry.BLOOD_VIAL_RECIPE_PAGE);
            registerBossDrops("day_stalker", WeaponRegistry.DAWNBREAKER, ItemRegistry.LORD_SOUL_DAY_STALKER);
            registerBossDrops("draugr_boss", WeaponRegistry.DRAUGR);
            registerBossDrops("moonknight", WeaponRegistry.MOONLIGHT_GREATSWORD, ItemRegistry.LORD_SOUL_WHITE, ItemRegistry.ESSENCE_OF_LUMINESCENCE, ItemRegistry.MOONSTONE, ItemRegistry.MOONSTONE);
            registerBossDrops("night_prowler", WeaponRegistry.SOUL_REAPER, WeaponRegistry.FORLORN_SCYTHE, ItemRegistry.LORD_SOUL_NIGHT_PROWLER);
            registerBossDrops("returning_knight", WeaponRegistry.NIGHTFALL, ItemRegistry.LORD_SOUL_ROSE, ItemRegistry.ARKENSTONE, ItemRegistry.SOUL_INGOT, ItemRegistry.SOUL_INGOT);
            registerBossDrops("night_shade", ItemRegistry.LORD_SOUL_DARK, ItemRegistry.ESSENCE_OF_EVENTIDE);
        }
    }

    private static <I extends PathfinderMob> EntityType<I> registerWithSpawnEgg(EntityType<I> type, String id, int primaryColor, int secondaryColor) {
        Item egg = new SpawnEggItem(type, primaryColor, secondaryColor, new Item.Properties());
        ItemRegistry.registerItem(egg, id + "_spawn_egg");
        /*
        * Due to bug regarding Valhelsia Core redirecting the mixin used in the model provider, the generation of model jsons has been deprecated.
        * TODO: this can be re-instated by making sure to only add when running datagen (see DatagenUtil)
        * ModelProvider.ITEMS.put(egg, ModelProvider.SPAWN_EGG);
        */
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, id), type);
    }

    private static <E extends Entity> EntityType<E> registerEntity(String id, EntityType<E> entity) {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ModId, id), entity);
    }

    private static void registerBossDrops(String id, Item... items) {
        EntityLootTablesProvider.BOSS_DROPS.put(id, Lists.newArrayList(items));
    }
}

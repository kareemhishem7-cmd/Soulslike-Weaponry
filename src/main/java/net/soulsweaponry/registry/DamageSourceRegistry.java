package net.soulsweaponry.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.soulsweaponry.SoulsWeaponry;

public class DamageSourceRegistry {

    public static ResourceKey<DamageType> BLEED = createType("bleed");
    public static ResourceKey<DamageType> OBLITERATED = createType("obliterated");
    public static ResourceKey<DamageType> OBLIVION = createType("oblivion");
    public static ResourceKey<DamageType> FREYR_SWORD = createType("freyr_sword");
    public static ResourceKey<DamageType> SHADOW_ORB = createType("shadow_orb");
    public static ResourceKey<DamageType> BEAM = createType("beam");
    public static ResourceKey<DamageType> DRAGON_MIST = createType("dragon_mist");
    public static ResourceKey<DamageType> PLAYER_LIGHTNING = createType("player_lightning");
    public static ResourceKey<DamageType> PLAYER_FIRE = createType("player_fire");
    public static ResourceKey<DamageType> MAGIC_DAMAGE_BYPASS_COOLDOWN = createType("magic_damage_bypass_cooldown");
    public static ResourceKey<DamageType> SILVER_BULLET_BYPASS_COOLDOWN = createType("silver_bullet_bypass_cooldown");

    public static DamageSource create(Level world, ResourceKey<DamageType> key) {
        return new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolder(key).get());
    }

    public static DamageSource create(Level world, ResourceKey<DamageType> key, Entity attacker) {
        return new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolder(key).get(), attacker);
    }

    public static DamageSource create(Level world, ResourceKey<DamageType> key, Entity source, Entity attacker) {
        return new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolder(key).get(), source, attacker);
    }

    public static ResourceKey<DamageType> createType(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, name));
    }

    public static void bootstrap(BootstrapContext<DamageType> registerable) {
        registerable.register(BLEED, new DamageType("bleed", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F));
        registerable.register(OBLITERATED, new DamageType("obliterated", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F));
        registerable.register(OBLIVION, new DamageType("oblivion", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F));
        registerable.register(FREYR_SWORD, new DamageType("freyr_sword", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F));
        registerable.register(SHADOW_ORB, new DamageType("shadow_orb", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F));
        registerable.register(BEAM, new DamageType("beam", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F));
        registerable.register(DRAGON_MIST, new DamageType("dragon_mist", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F));
        registerable.register(PLAYER_LIGHTNING, new DamageType("player_lightning", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F));
        registerable.register(PLAYER_FIRE, new DamageType("player_fire", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F));
        registerable.register(MAGIC_DAMAGE_BYPASS_COOLDOWN, new DamageType("magic_damage_bypass_cooldown", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F));
        registerable.register(SILVER_BULLET_BYPASS_COOLDOWN, new DamageType("silver_bullet_bypass_cooldown", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F));
    }

    public static void init() {}
}

package net.soulsweaponry.datagen.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageType;
import net.soulsweaponry.registry.DamageSourceRegistry;

import java.util.concurrent.CompletableFuture;

public class DamageTypeTagsProvider extends FabricTagsProvider<DamageType> {

    public DamageTypeTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, Registries.DAMAGE_TYPE, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        this.tag(DamageTypeTags.BYPASSES_ARMOR)
                .addOptional(DamageSourceRegistry.BLEED)
                .addOptional(DamageSourceRegistry.DRAGON_MIST);

        this.tag(DamageTypeTags.IS_LIGHTNING)
                .addOptional(DamageSourceRegistry.PLAYER_LIGHTNING);

        this.tag(DamageTypeTags.IS_FIRE)
                .addOptional(DamageSourceRegistry.PLAYER_FIRE);

        this.tag(DamageTypeTags.BYPASSES_COOLDOWN)
                .addOptional(DamageSourceRegistry.MAGIC_DAMAGE_BYPASS_COOLDOWN)
                .addOptional(DamageSourceRegistry.SILVER_BULLET_BYPASS_COOLDOWN);

        this.tag(DamageTypeTags.IS_PROJECTILE).addOptional(DamageSourceRegistry.SILVER_BULLET_BYPASS_COOLDOWN);
        this.tag(DamageTypeTags.BYPASSES_ARMOR).addOptional(DamageSourceRegistry.MAGIC_DAMAGE_BYPASS_COOLDOWN);
        this.tag(DamageTypeTags.NO_KNOCKBACK).addOptional(DamageSourceRegistry.MAGIC_DAMAGE_BYPASS_COOLDOWN);
        this.tag(DamageTypeTags.AVOIDS_GUARDIAN_THORNS).addOptional(DamageSourceRegistry.MAGIC_DAMAGE_BYPASS_COOLDOWN);
        this.tag(DamageTypeTags.WITCH_RESISTANT_TO).addOptional(DamageSourceRegistry.MAGIC_DAMAGE_BYPASS_COOLDOWN);
    }
}

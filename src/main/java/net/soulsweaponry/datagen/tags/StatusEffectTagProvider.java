package net.soulsweaponry.datagen.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.ModTags;

import java.util.concurrent.CompletableFuture;

public class StatusEffectTagProvider extends FabricTagsProvider<MobEffect> {

    public StatusEffectTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, Registries.MOB_EFFECT, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        this.tag(ModTags.Effects.DAMAGE_OVER_TIME)
                .add(MobEffects.POISON.value())
                .add(MobEffects.WITHER.value());
        this.tag(ModTags.Effects.NIGHTLORD_ATTACK_BOOST_GAINED_FROM)
                .add(EffectRegistry.BLEED.value())
                .add(EffectRegistry.FREEZING.value())
                .add(EffectRegistry.DECAY.value())
                .add(EffectRegistry.BLIGHT.value())
                .add(MobEffects.WITHER.value())
                .add(MobEffects.MOVEMENT_SLOWDOWN.value())
                .add(MobEffects.DIG_SLOWDOWN.value())
                .add(MobEffects.WEAKNESS.value())
                .add(MobEffects.POISON.value());
    }
}

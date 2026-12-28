package net.soulsweaponry.datagen.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantments;
import net.soulsweaponry.registry.EnchantRegistry;
import net.soulsweaponry.util.ModTags;

import java.util.concurrent.CompletableFuture;

public class EnchantmentTagsProvider extends FabricTagsProvider<Enchantment> {

    public EnchantmentTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
        super(output, Registries.ENCHANTMENT, completableFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        this.tag(EnchantmentTags.IN_ENCHANTING_TABLE)
                .addOptional(EnchantRegistry.FAST_HANDS)
                .addOptional(EnchantRegistry.STAGGER)
                .addOptional(EnchantRegistry.VISCERAL)
                .addOptional(EnchantRegistry.TETHER)
                .addOptional(EnchantRegistry.RICOCHET)
                .addOptional(EnchantRegistry.PHANTOM_TRACE)
                .addOptional(EnchantRegistry.FROSTSILVER)
                .addOptional(EnchantRegistry.BLIGHT_CARRIER)
                .addOptional(EnchantRegistry.CHAIN_LIGHTNING)
                .addOptional(EnchantRegistry.EXPLOSIVE_ROUNDS)
                .addOptional(EnchantRegistry.ETHEREAL);

        this.tag(EnchantmentTags.CURSE)
                .addOptional(EnchantRegistry.MISFIRE_CURSE);

        this.tag(EnchantmentTags.TREASURE)
                .addOptional(EnchantRegistry.MISFIRE_CURSE);

        this.tag(EnchantmentTags.TRADEABLE)
                .addOptional(EnchantRegistry.FAST_HANDS)
                .addOptional(EnchantRegistry.STAGGER)
                .addOptional(EnchantRegistry.VISCERAL)
                .addOptional(EnchantRegistry.RICOCHET)
                .addOptional(EnchantRegistry.PHANTOM_TRACE)
                .addOptional(EnchantRegistry.FROSTSILVER)
                .addOptional(EnchantRegistry.MISFIRE_CURSE)
                .addOptional(EnchantRegistry.CHAIN_LIGHTNING)
                .addOptional(EnchantRegistry.EXPLOSIVE_ROUNDS)
                .addOptional(EnchantRegistry.ETHEREAL);

        this.tag(ModTags.Enchantments.BULLET_COLLISION_EXCLUSIVE_SET)
                .addOptional(EnchantRegistry.ETHEREAL)
                .addOptional(EnchantRegistry.RICOCHET);

        this.tag(ModTags.Enchantments.APPLY_FIRE)
                .addOptional(Enchantments.FLAME)
                .addOptional(Enchantments.FIRE_ASPECT);

        this.tag(ModTags.Enchantments.PREVENTS_AMMO_CONSUME)
                .addOptional(Enchantments.INFINITY);
    }
}

package net.soulsweaponry.registry;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.effect.*;

import java.awt.*;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

// NOTE: Never remove effects whenever iterating through the effect list, especially inside the onRemoved method in StatusEffect classes
public class EffectRegistry {

    public static final Holder<MobEffect> HALLOWED_DRAGON_MIST = registerEffect(new HallowedDragonMist(), "hallowed_dragon_mist");
    public static final Holder<MobEffect> BLOODTHIRSTY = registerEffect(new Bloodthirsty(), "bloodthirsty");
    public static final Holder<MobEffect> POSTURE_BREAK = registerEffect(new PostureBreak(), "posture_break");
    public static final Holder<MobEffect> LIFE_LEACH = registerEffect(new LifeLeach(), "life_leach");
    public static final Holder<MobEffect> RETRIBUTION = registerEffect(new DefaultStatusEffect(MobEffectCategory.HARMFUL, 0xc76700), "retribution");
    public static final Holder<MobEffect> FEAR = registerEffect(new Fear(), "fear");
    public static final Holder<MobEffect> DECAY = registerEffect(new Decay(), "decay");
    public static final Holder<MobEffect> MAGIC_RESISTANCE = registerEffect(new DefaultStatusEffect(MobEffectCategory.BENEFICIAL, 0x80ffff), "magic_resistance");
    public static final Holder<MobEffect> MOON_HERALD = registerEffect(new DefaultStatusEffect(MobEffectCategory.BENEFICIAL, 0x03e8fc), "moon_herald");
    public static final Holder<MobEffect> FREEZING = registerEffect(new Freezing(), "freezing");
    public static final Holder<MobEffect> DISABLE_HEAL = registerEffect(new DefaultStatusEffect(MobEffectCategory.HARMFUL, 0xfc9d9d), "disable_heal");
    public static final Holder<MobEffect> BLEED = registerEffect(new Bleed(), "bleed");
    public static final Holder<MobEffect> CALCULATED_FALL = registerEffect(new DefaultStatusEffect(MobEffectCategory.BENEFICIAL, 0xffffff), "calculated_fall");
    public static final Holder<MobEffect> VEIL_OF_FIRE = registerEffect(new VeilOfFire(), "veil_of_fire");
    public static final Holder<MobEffect> BLIGHT = registerEffect(new DefaultStatusEffect(MobEffectCategory.HARMFUL, 0x73013c), "blight");
    public static final Holder<MobEffect> SHADOW_STEP = registerEffect(
            new DefaultStatusEffect(MobEffectCategory.BENEFICIAL, 0x020e78)
                    .addAttributeModifier(
                            Attributes.MOVEMENT_SPEED,
                            ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "effect.shadow_step"), 0.30000000298023224,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    ), "shadow_step"
    );
    public static final Holder<MobEffect> COOLDOWN = registerEffect(new DefaultStatusEffect(MobEffectCategory.HARMFUL, 0x525252), "cooldown");
    public static final Holder<MobEffect> GHOSTLY = registerEffect(new DefaultStatusEffect(MobEffectCategory.BENEFICIAL, 0x5e9191), "ghostly");
    public static final Holder<MobEffect> CHUNGUS_TONIC_EFFECT = registerEffect(new ChungusTonic(), "chungus_tonic_effect");
    public static final Holder<MobEffect> FROST_MOON = registerEffect(new FrostMoon(), "frost_moon");
    public static final Holder<MobEffect> BLADE_DANCE = registerEffect(new BladeDanceEffect(), "blade_dance");
    public static final Holder<MobEffect> STORMVEIL = registerEffect(new Stormveil(), "stormveil");
    public static final Holder<MobEffect> POTENCY = registerEffect(new DefaultStatusEffect(MobEffectCategory.BENEFICIAL, 0x200094), "potency");
    public static final Holder<MobEffect> SOUL_OF_CINDER = registerEffect(
            new DefaultStatusEffect(MobEffectCategory.BENEFICIAL, 0xcc3300)
                    .addAttributeModifier(
                            Attributes.ATTACK_DAMAGE,
                            ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "effect.soul_of_cinder"), 2.0,
                            AttributeModifier.Operation.ADD_VALUE
                    ), "soul_of_cinder"
    );
    public static final Holder<MobEffect> EXALTED = registerEffect(
            new DefaultStatusEffect(MobEffectCategory.BENEFICIAL, 0xff0000)
                    .addAttributeModifier(
                            Attributes.ATTACK_DAMAGE,
                            ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "effect.exalted.strength"), 1.5f,
                            AttributeModifier.Operation.ADD_VALUE
                    ).addAttributeModifier(
                            Attributes.ATTACK_SPEED,
                            ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "effect.exalted.haste"), 0.1F,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    )
            , "exalted"
    );
    public static final Holder<MobEffect> ECHO = registerEffect(new Echo(), "echo");

    public static final Holder<Potion> WARDING = registerPotion(new Potion(new MobEffectInstance(EffectRegistry.MAGIC_RESISTANCE, 4000)), "warding");
    public static final Holder<Potion> STRONG_WARDING = registerPotion(new Potion("warding", new MobEffectInstance(EffectRegistry.MAGIC_RESISTANCE, 2000, 1)), "strong_warding");
    public static final Holder<Potion> LONG_WARDING = registerPotion(new Potion("warding", new MobEffectInstance(EffectRegistry.MAGIC_RESISTANCE, 8000)), "long_warding");
    public static final Holder<Potion> TAINTED_AMBROSIA = registerPotion(new Potion(new MobEffectInstance(EffectRegistry.DISABLE_HEAL, 600, 0)), "tainted_ambrosia");
    public static final Holder<Potion> CHUNGUS_TONIC_POTION = registerPotion(
            new Potion(
                        new MobEffectInstance(EffectRegistry.CHUNGUS_TONIC_EFFECT, 1000, 0),
                        new MobEffectInstance(MobEffects.DIG_SPEED, 1000, 2),
                        new MobEffectInstance(MobEffects.SATURATION, 400, 1)
                ),
            "chungus_tonic"
        );

    public static void init() {
        FabricBrewingRecipeRegistryBuilder.BUILD.register(builder -> {
            builder.addMix(Potions.AWKWARD, BlockRegistry.HYDRANGEA.asItem(), WARDING);
            builder.addMix(Potions.AWKWARD, BlockRegistry.OLEANDER.asItem(), TAINTED_AMBROSIA);
            builder.addMix(WARDING, Items.GLOWSTONE_DUST, STRONG_WARDING);
            builder.addMix(WARDING, Items.REDSTONE, LONG_WARDING);
            builder.addMix(Potions.AWKWARD, ItemRegistry.CHUNGUS_EMERALD, CHUNGUS_TONIC_POTION);
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.is(Items.POTION) && !stack.is(Items.SPLASH_POTION) && !stack.is(Items.LINGERING_POTION) && !stack.is(Items.TIPPED_ARROW)) {
                return InteractionResultHolder.pass(stack);
            }
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            if (contents == null || !contents.is(EffectRegistry.CHUNGUS_TONIC_POTION)) {
                return InteractionResultHolder.pass(stack);
            }
            if (!world.isClientSide) {
                ItemStack updated = stack.copy();
                updated.set(
                        DataComponents.POTION_CONTENTS,
                        new PotionContents(contents.potion(), Optional.of(randomVibrantRGBA()), contents.customEffects())
                );
                player.setItemInHand(hand, updated);
            }

            return InteractionResultHolder.pass(stack);
        });
    }

    public static Holder<MobEffect> registerEffect(MobEffect effect, String name) {
		return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, name), effect);
	}

    private static Holder<Potion> registerPotion(Potion potion, String name) {
        return Registry.registerForHolder(BuiltInRegistries.POTION, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, name), potion);
    }

    static class DefaultStatusEffect extends MobEffect {

        public DefaultStatusEffect(MobEffectCategory statusEffectCategory, int color) {
            super(statusEffectCategory, color);
        }
    }

    public static int randomVibrantRGBA() {
        float h = ThreadLocalRandom.current().nextFloat();
        float s = 0.65f + ThreadLocalRandom.current().nextFloat() * 0.35f; // 0.65–1.0
        float v = 0.75f + ThreadLocalRandom.current().nextFloat() * 0.25f; // 0.75–1.0
        int rgb = Color.HSBtoRGB(h, s, v); // to hex
        return 0xFF000000 | rgb; // full alpha
    }
}

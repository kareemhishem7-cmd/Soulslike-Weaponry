package net.soulsweaponry.items.armor;

import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.client.renderer.armor.EChaosArmorRenderer;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.items.abilities.inventorytick.HalfHealthResistances;
import net.soulsweaponry.items.abilities.predicate.Equipped;
import net.soulsweaponry.items.abilities.userdamaged.Aftershock;
import net.soulsweaponry.items.abilities.userdamaged.Mirror;
import org.jetbrains.annotations.Nullable;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Consumer;

public class EnhancedArkenplate extends ModdedArmor implements GeoItem {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private static final HalfHealthResistances UNBREAKABLE = new HalfHealthResistances(
            ConfigConstructor.enhanced_arkenplate_unbreakable_activate_percent_threshold,
            ConfigConstructor.enhanced_arkenplate_unbreakable_activate_bonus_percent_threshold_per_level,
            (int) ConfigConstructor.enhanced_arkenplate_unbreakable_resistance_amp,
            ConfigConstructor.enhanced_arkenplate_unbreakable_resistance_bonus_amp_per_level,
            (int) ConfigConstructor.enhanced_arkenplate_unbreakable_magic_resistance_amp,
            ConfigConstructor.enhanced_arkenplate_unbreakable_magic_resistance_bonus_amp_per_level
    );
    private static final Aftershock AFTERSHOCK = new Aftershock(
            ConfigConstructor.enhanced_arkenplate_aftershock_activate_percent_health_threshold,
            ConfigConstructor.enhanced_arkenplate_aftershock_activate_bonus_percent_health_threshold_per_level,
            ConfigConstructor.enhanced_arkenplate_aftershock_knockback,
            ConfigConstructor.enhanced_arkenplate_aftershock_bonus_knockback_per_level,
            ConfigConstructor.enhanced_arkenplate_aftershock_damage,
            ConfigConstructor.enhanced_arkenplate_aftershock_bonus_damage_per_level,
            0, // Armor items can't have sharpness or something like that
            ConfigConstructor.enhanced_arkenplate_aftershock_expansion_radius,
            (int) ConfigConstructor.enhanced_arkenplate_aftershock_min_cooldown,
            (int) ConfigConstructor.enhanced_arkenplate_aftershock_cooldown,
            (int) ConfigConstructor.enhanced_arkenplate_aftershock_reduced_cooldown_per_level,
            List.of(
                    new MobEffectInstance(MobEffects.WEAKNESS,
                    (int) ConfigConstructor.enhanced_arkenplate_aftershock_weakness_duration,
                    (int) ConfigConstructor.enhanced_arkenplate_aftershock_weakness_amp)
            )
    );
    private static final Mirror MIRROR = new Mirror(
            ConfigConstructor.enhanced_arkenplate_mirror_trigger_percent,
            ConfigConstructor.enhanced_arkenplate_mirror_bonus_trigger_percent_per_level
    );

    public EnhancedArkenplate(ArmorMaterial material, ArmorType type, Properties settings) {
        super(material, type, settings);
        this.addAbility(Equipped.CHEST_SLOT, UNBREAKABLE, AFTERSHOCK, MIRROR);
    }

    @Override
    public List<Component> getItemLore() {
        return List.of(
                Component.translatable("tooltip.soulsweapons.arkenplate_lore_1").withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.arkenplate_lore_2").withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.arkenplate_lore_3").withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.arkenplate_lore_4").withStyle(ChatFormatting.DARK_GRAY)
        );
    }

    @Override
    public boolean isDisabled(ItemStack stack) {
        return ConfigConstructor.disable_use_enhanced_arkenplate;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private GeoArmorRenderer<?> renderer;

            @Override
            public <T extends LivingEntity> HumanoidModel<?> getGeoArmorRenderer(@Nullable T livingEntity, ItemStack itemStack, @Nullable EquipmentSlot equipmentSlot, @Nullable HumanoidModel<T> original) {
                if (this.renderer == null) {
                    this.renderer = new EChaosArmorRenderer<EnhancedArkenplate>();
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>("controller", 0, this::predicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.factory;
    }

    public PlayState predicate(AnimationTest<?> event) {
        event.controller().setAnimation(RawAnimation.begin().thenPlay("soul_spin"));
        return PlayState.CONTINUE;
    }

    @Override
    public float[] getBasePostureIncrease() {
        return ConfigConstructor.enhanced_chaos_armor_base_posture_increase;
    }

    @Override
    public float[] getPostureBuildupResistances() {
        return ConfigConstructor.enhanced_chaos_armor_posture_buildup_resistances;
    }

    @Override
    public float[] getBleedBuildupResistances() {
        return ConfigConstructor.enhanced_chaos_armor_bleed_buildup_resistances;
    }

    @Override
    public float[] getBleedDamageResistances() {
        return ConfigConstructor.enhanced_chaos_armor_bleed_damage_resistances;
    }
}

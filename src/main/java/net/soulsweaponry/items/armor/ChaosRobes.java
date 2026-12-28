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
import net.soulsweaponry.client.renderer.armor.ChaosSetRenderer;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.items.abilities.immunity.EffectImmunity;
import net.soulsweaponry.items.abilities.inventorytick.CorruptGround;
import net.soulsweaponry.items.abilities.predicate.Equipped;
import net.soulsweaponry.registry.EffectRegistry;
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
import java.util.Set;
import java.util.function.Consumer;

public class ChaosRobes extends ModdedArmor implements GeoItem {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private static final EffectImmunity DECAY_IMMUNITY = new EffectImmunity(Set.of(EffectRegistry.DECAY));
    public static final CorruptGround CORRUPT_GROUND = new CorruptGround(
            (int) ConfigConstructor.chaos_cape_corrupt_ground_range,
            ConfigConstructor.chaos_cape_corrupt_ground_range_per_level,
            ConfigConstructor.chaos_cape_corrupt_ground_status_effect_range,
            ConfigConstructor.chaos_cape_corrupt_ground_status_effect_range_per_level,
            List.of(
                    new MobEffectInstance(MobEffects.WITHER,
                            (int) ConfigConstructor.chaos_cape_corrupt_ground_status_effect_wither_duration,
                            (int) ConfigConstructor.chaos_cape_corrupt_ground_status_effect_wither_amp
                    )
            )
    );

    public ChaosRobes(ArmorMaterial material, ArmorType type, Properties settings) {
        super(material, type, settings);
        this.addAbility(Equipped.CHEST_SLOT, DECAY_IMMUNITY, CORRUPT_GROUND);
    }

    @Override
    public List<Component> getItemLore() {
        return List.of(
                Component.translatable("tooltip.soulsweapons.chaos_robes_lore_1").withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.chaos_robes_lore_2").withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.chaos_robes_lore_3").withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.chaos_robes_lore_4").withStyle(ChatFormatting.DARK_GRAY)
        );
    }

    private PlayState predicate(AnimationTest<?> event) {
        event.controller().setAnimation(RawAnimation.begin().then("idle", Animation.LoopType.LOOP));
        return PlayState.CONTINUE;
    }

    @Override
    public boolean isDisabled(ItemStack stack) {
        return ConfigConstructor.disable_use_chaos_robes;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private GeoArmorRenderer<?> renderer;

            @Override
            public <T extends LivingEntity> HumanoidModel<?> getGeoArmorRenderer(@Nullable T livingEntity, ItemStack itemStack, @Nullable EquipmentSlot equipmentSlot, @Nullable HumanoidModel<T> original) {
                if (this.renderer == null) {
                    this.renderer = new ChaosSetRenderer<ChaosRobes>();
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

    @Override
    public float[] getBleedBuildupResistances() {
        return ConfigConstructor.chaos_set_bleed_buildup_resistances;
    }

    @Override
    public float[] getBleedDamageResistances() {
        return ConfigConstructor.chaos_set_bleed_damage_resistances;
    }

    @Override
    public float[] getPostureBuildupResistances() {
        return ConfigConstructor.chaos_set_posture_buildup_resistances;
    }

    @Override
    public float[] getBasePostureIncrease() {
        return ConfigConstructor.chaos_set_base_posture_increase;
    }
}

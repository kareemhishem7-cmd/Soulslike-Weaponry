package net.soulsweaponry.items.armor;

import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.client.renderer.armor.ChaosArmorRenderer;
import net.soulsweaponry.config.ConfigConstructor;
import org.jetbrains.annotations.Nullable;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.renderer.GeoArmorRenderer;

import java.util.List;
import java.util.function.Consumer;

public class ChaosHelmet extends ChaosCrown {

    public ChaosHelmet(ArmorMaterial material, ArmorType type, Properties settings) {
        super(material, type, settings);
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private GeoArmorRenderer<?> renderer;

            @Override
            public <T extends LivingEntity> HumanoidModel<?> getGeoArmorRenderer(@Nullable T livingEntity, ItemStack itemStack, @Nullable EquipmentSlot equipmentSlot, @Nullable HumanoidModel<T> original) {
                if (this.renderer == null) {
                    this.renderer = new ChaosArmorRenderer<ChaosHelmet>();
                }
                return this.renderer;
            }
        });
    }

    @Override
    public List<Component> getItemLore() {
        return List.of(
                Component.translatable("tooltip.soulsweapons.chaos_helm_lore_1").withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.chaos_helm_lore_2").withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.chaos_helm_lore_3").withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.chaos_helm_lore_4").withStyle(ChatFormatting.DARK_GRAY)
        );
    }

    @Override
    public float[] getBasePostureIncrease() {
        return ConfigConstructor.chaos_armor_base_posture_increase;
    }

    @Override
    public float[] getPostureBuildupResistances() {
        return ConfigConstructor.chaos_armor_posture_buildup_resistances;
    }

    @Override
    public float[] getBleedBuildupResistances() {
        return ConfigConstructor.chaos_armor_bleed_buildup_resistances;
    }

    @Override
    public float[] getBleedDamageResistances() {
        return ConfigConstructor.chaos_armor_bleed_damage_resistances;
    }
}

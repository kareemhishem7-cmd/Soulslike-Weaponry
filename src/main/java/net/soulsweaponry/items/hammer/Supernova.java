package net.soulsweaponry.items.hammer;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entity.projectile.noclip.DamagingWarmupEntityEvents;
import net.soulsweaponry.entity.projectile.noclip.FlamePillar;
import net.soulsweaponry.items.UltraHeavyWeapon;
import net.soulsweaponry.items.abilities.posthit.ArmorBreaker;
import net.soulsweaponry.items.abilities.userdamaged.FireThorns;
import net.soulsweaponry.items.abilities.stoppedusing.Flameburst;
import net.soulsweaponry.items.abilities.posthit.MoltenEdge;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.items.abilities.detonateground.DetonateGroundAttributes;
import net.soulsweaponry.util.WeaponUtil;

import java.util.Map;

public class Supernova extends UltraHeavyWeapon {

    private static final FireThorns FIRETHORNS = new FireThorns(ConfigConstructor.supernova_firethorns_chance, ConfigConstructor.supernova_firethorns_damage, (int) ConfigConstructor.supernova_firethorns_fire_seconds);
    private static final MoltenEdge MOLTEN_EDGE = new MoltenEdge(ConfigConstructor.supernova_firehit_chance, Mth.floor(ConfigConstructor.supernova_firehit_duration_seconds));
    private static final ArmorBreaker ARMOR_BREAKER = new ArmorBreaker((int) ConfigConstructor.supernova_armor_breaker_bonus_stack_damage);
    private static final Flameburst FLAMEBURST = new Flameburst(
            ConfigConstructor.supernova_molten_metal_base_radius, ConfigConstructor.supernova_molten_metal_radius_per_level,
            ConfigConstructor.supernova_molten_metal_base_damage, ConfigConstructor.supernova_molten_metal_damage_per_level,
            (int) ConfigConstructor.supernova_ability_flame_pillar_amount, 1.75f,
            ConfigConstructor.supernova_ability_flame_pillar_radius, ConfigConstructor.supernova_ability_flame_pillar_bonus_radius_per_level,
            ConfigConstructor.supernova_flame_pillar_base_damage, ConfigConstructor.supernova_flame_pillar_damage_per_level,
            (int) ConfigConstructor.supernova_ability_min_cooldown, (int) ConfigConstructor.supernova_ability_cooldown, (int) ConfigConstructor.supernova_ability_reduced_cooldown_per_level
    );

    private static final DetonateGroundAttributes ATTRIBUTES = new DetonateGroundAttributes(
            ConfigConstructor.supernova_calculated_fall_base_radius,
            ConfigConstructor.supernova_calculated_fall_height_increase_radius_modifier,
            ConfigConstructor.supernova_calculated_fall_target_launch_modifier,
            ConfigConstructor.supernova_calculated_fall_target_max_launch_power,
            ConfigConstructor.supernova_calculated_fall_max_radius,
            ConfigConstructor.supernova_calculated_fall_max_damage,
            ConfigConstructor.supernova_calculated_fall_height_increase_damage_modifier,
            ConfigConstructor.supernova_calculated_fall_heal_from_damage_modifier,
            Map.of(ParticleRegistry.SUN_PARTICLE, new Vec3(1, 6, 1)),
            (target, user, fallDistance) -> {},
            (user, fallDistance, stack) -> {
                int ripples = (int) Math.min(fallDistance * ConfigConstructor.supernova_calculated_fall_height_increase_ripples_modifier, ConfigConstructor.supernova_calculated_fall_max_flame_pillar_ripples);
                WeaponUtil.doConsumerOnCircle(user.level(), user.getYRot(), user.position(), 10, ripples, new Vec2(1.5f, 1.75f), ((vec3d, warmup, yaw) -> {
                    FlamePillar pillar = new FlamePillar(user.level(), user, 2f, warmup - 6, DamagingWarmupEntityEvents.SPAWN_FIRE);
                    pillar.setYRot(yaw);
                    pillar.setBaseDamage(ConfigConstructor.supernova_flame_pillar_base_damage + ConfigConstructor.supernova_flame_pillar_damage_per_level * WeaponUtil.getUpgradeLevel(stack));
                    pillar.setPosRaw(vec3d.x(), vec3d.y(), vec3d.z());
                    pillar.setParticleAmountMod(1.5f);
                    user.level().addFreshEntity(pillar);
                    user.level().playSound(null, BlockPos.containing(vec3d), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1f, 1f);
                }));
            }
    );

    public Supernova(ToolMaterial toolMaterial, Properties settings) {
        super(toolMaterial, (int) ConfigConstructor.supernova_damage, ConfigConstructor.supernova_attack_speed, settings, (int) ConfigConstructor.supernova_posture_loss, ATTRIBUTES);
        this.addAbility(FIRETHORNS, MOLTEN_EDGE, ARMOR_BREAKER, FLAMEBURST);
    }

    @Override
    public boolean isDisabled(ItemStack stack) {
        return ConfigConstructor.disable_use_supernova;
    }
}

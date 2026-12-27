package net.soulsweaponry.items.abilities.abilitykeybind;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.ComponentRegistry;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spawns an explosion around the player and detonates all the entities saved to the item, spawning
 * a regular TNT explosion with power based on the item's level.
 * Entities to explode and be removed come from the {@link ComponentRegistry#SAVED_ENTITY_UUID_LIST} component.
 */
public record ExplodeSavedEntities(double userExplosionRadius, float baseDamage, float bonusDamagePerLvl,
                                   float bonusEnchantDmgMod, float knockup,
                                   float spearBaseExplosionPower, float spearBonusExplosionPowerPerLvl,
                                   float powerNeededToApplyWeakness, int weaknessDuration,
                                   int weaknessBaseAmp, float bonusWeaknessAmpPerPower,
                                   int minCooldown, int cooldown, int reducedCooldownPerLvl
) implements IKeybindAbility {

    @Override
    public void useKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        if (this.isCoolingDown(player, stack)) {
            return;
        }
        AABB box = player.getBoundingBox().inflate(this.userExplosionRadius);
        List<Entity> entities = world.getEntities(player, box);
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        float damage = this.baseDamage + this.bonusDamagePerLvl * lvl;
        for (Entity entity : entities) {
            if (entity instanceof LivingEntity living) {
                entity.hurt(world.damageSources().mobAttack(player),
                        damage + this.bonusEnchantDmgMod * EnchantmentHelper.modifyDamage(world, stack, living, world.damageSources().playerAttack(player), 0));
                entity.push(0, this.knockup, 0);
            }
        }
        ParticleHandler.particleOutburstMap(world, 250, player.getX(), player.getY(), player.getZ(), ParticleEvents.DEFAULT_GRAND_SKYFALL_MAP, 0.5f);
        world.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1f, 1f);
        this.applyItemCooldown(stack.getItem(), player, this.getScaledCooldownExplode(stack));
        this.explodeSavedEntities(world, stack, player);
    }

    private void explodeSavedEntities(ServerLevel world, ItemStack stack, Player player) {
        List<UUID> uuids = stack.get(ComponentRegistry.SAVED_ENTITY_UUID_LIST);
        if (uuids != null) {
            for (UUID uuid : uuids) {
                Entity entity = world.getEntity(uuid);
                if (entity == null) {
                    continue;
                }
                float power = this.spearBaseExplosionPower + this.spearBonusExplosionPowerPerLvl * WeaponUtil.getUpgradeLevel(stack);
                world.explode(player, entity.getX(), entity.getY(), entity.getZ(), power, false, Level.ExplosionInteraction.TRIGGER);
                if (power >= this.powerNeededToApplyWeakness) {
                    for (Entity entity2 : world.getEntities(player, entity.getBoundingBox().inflate(power))) {
                        if (entity2 instanceof LivingEntity living) {
                            living.addEffect(new MobEffectInstance(
                                    MobEffects.WEAKNESS, this.weaknessDuration,
                                    (int) (this.weaknessBaseAmp + this.bonusWeaknessAmpPerPower * power)));
                        }
                    }
                }
                entity.remove(Entity.RemovalReason.DISCARDED);
            }
            stack.set(ComponentRegistry.SAVED_ENTITY_UUID_LIST, List.of());
        }
    }

    private int getScaledCooldownExplode(ItemStack stack) {
        return Math.max(this.minCooldown, this.cooldown - WeaponUtil.getUpgradeLevel(stack) * this.reducedCooldownPerLvl);
    }

    public static void saveEntityOnItem(ItemStack stack, Entity entity) {
        List<UUID> ids = Optional.ofNullable(stack.get(ComponentRegistry.SAVED_ENTITY_UUID_LIST)).orElse(new ArrayList<>());
        List<UUID> newList = new ArrayList<>(ids);
        newList.add(entity.getUUID());
        stack.set(ComponentRegistry.SAVED_ENTITY_UUID_LIST, newList);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        float power = this.spearBaseExplosionPower + this.spearBonusExplosionPowerPerLvl * WeaponUtil.getUpgradeLevel(stack);
        return List.of(
                Component.translatable("tooltip.soulsweapons.draupnirs_wail").withStyle(ChatFormatting.RED),
                Component.translatable("tooltip.soulsweapons.draupnirs_wail.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.draupnirs_wail.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.draupnirs_wail.3", String.format("%.1f", power)).withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.draupnirs_wail.4").withStyle(ChatFormatting.GRAY)
        );
    }
}

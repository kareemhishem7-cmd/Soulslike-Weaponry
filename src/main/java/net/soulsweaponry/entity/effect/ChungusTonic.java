package net.soulsweaponry.entity.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.soulsweaponry.config.ChungusTonicWhitelist;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entitydata.DespawnTimerData;
import net.soulsweaponry.entitydata.IEntityDataSaver;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public class ChungusTonic extends MobEffect {

    public ChungusTonic() {
        super(MobEffectCategory.BENEFICIAL, 0x29ff90 /*, ParticleTypes.LARGE_SMOKE */);//TODO custom "rainbow" particle that has randomly adjusting colors
    }

    @Override
    public void onEffectStarted(LivingEntity entity, int amplifier) {
        super.onEffectStarted(entity, amplifier);
        if (!ConfigConstructor.chungus_tonic_can_change_entities) {
            return;
        }
        List<EntityType<?>> whitelist = WeaponUtil.getEntityListOffArray(ChungusTonicWhitelist.chungus_tonic_whitelist);
        if (!(entity instanceof Player) && DespawnTimerData.getDespawnTicks(entity) == 0 && !entity.level().isClientSide()) {
            EntityType<?> type = whitelist.get(entity.getRandom().nextInt(whitelist.size()));
            Entity randomEntity = type.create(entity.level());
            if (randomEntity != null) {
                randomEntity.setPos(entity.position());
                DespawnTimerData.setDespawnTicks((IEntityDataSaver) randomEntity, 1);
                if (randomEntity instanceof LivingEntity living) {
                    living.addEffect(new MobEffectInstance(EffectRegistry.CHUNGUS_TONIC_EFFECT, 1000, 0));
                }
                if (randomEntity instanceof AbstractArrow projectile) {
                    projectile.pickup = AbstractArrow.Pickup.DISALLOWED;
                }
                entity.level().addFreshEntity(randomEntity);
            }
            entity.remove(Entity.RemovalReason.DISCARDED);
        }
    }
}

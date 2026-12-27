package net.soulsweaponry.enchantments;

import com.mojang.serialization.MapCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entitydata.PostureData;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.items.abilities.posthit.UltraHeavy;

public record StaggerEnchantmentEffect() implements EnchantmentEntityEffect {

    public static final MapCodec<StaggerEnchantmentEffect> CODEC = MapCodec.unit(StaggerEnchantmentEffect::new);

    @Override
    public void apply(ServerLevel world, int level, EnchantedItemInUse context, Entity target, Vec3 pos) {
        if (ConfigConstructor.disable_enchantment_stagger) {
            return;
        }
        if (target instanceof LivingEntity living && !living.isDeadOrDying()) {
            int postureLoss = Mth.floor(ConfigConstructor.stagger_enchant_posture_loss_on_player_modifier * ConfigConstructor.stagger_enchant_posture_loss_applied_per_level);
            if (context.owner() != null) {
                ItemStack stack = context.owner().getItemInHand(InteractionHand.MAIN_HAND);
                if (IHasAbilities.getAbility(stack, UltraHeavy.class).isPresent()) {
                    postureLoss = Mth.floor(postureLoss * ConfigConstructor.ultra_heavy_posture_loss_modifier_when_stagger_enchant);
                }
            }
            postureLoss *= level;
            PostureData.addPostureLoss(living, postureLoss);
        }
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}
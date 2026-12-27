package net.soulsweaponry.items.abilities.abilitykeybind;

import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.soulsweaponry.entitydata.BleedData;
import net.soulsweaponry.registry.DamageSourceRegistry;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public record BloodlustAbility(float selfDamage, int selfBleed, int bloodthirstyDuration, int bloodthirstyAmp, int strengthDuration, int strengthAmp) implements IKeybindAbility {

    @Override
    public void useKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        player.hurt(DamageSourceRegistry.create(world, DamageSourceRegistry.BLEED), this.selfDamage);
        BleedData.addBleed(player, this.selfBleed);
        stack.hurtAndBreak(1, player, WeaponUtil.getActiveHandSlot(player));
        player.addEffect(new MobEffectInstance(EffectRegistry.BLOODTHIRSTY, this.bloodthirstyDuration, this.bloodthirstyAmp));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, this.strengthDuration, this.strengthAmp));
        world.playSound(null, player.blockPosition(), SoundEvents.PLAYER_HURT_SWEET_BERRY_BUSH, SoundSource.PLAYERS, .75f, 1f);
    }

    @Override
    public void useKeybindAbilityClient(ClientLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        for (int i = 0; i < 30; i++) {
            world.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()),
                    player.getRandomX(1), player.getY(0.5) + player.getRandom().nextDouble() * 2 - 1D, player.getRandomZ(1), 0, 0, 0);
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.bloodlust").withStyle(ChatFormatting.DARK_RED),
                Component.translatable("tooltip.soulsweapons.bloodlust.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.bloodlust.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.bloodlust.3").withStyle(ChatFormatting.GRAY)
        );
    }
}

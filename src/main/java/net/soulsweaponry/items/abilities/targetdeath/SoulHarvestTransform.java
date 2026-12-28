package net.soulsweaponry.items.abilities.targetdeath;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalEntityTypeTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.ComponentRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.ModTags;
import net.soulsweaponry.util.WeaponUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class SoulHarvestTransform extends SoulHarvest {

    private final int maxSouls;
    private final Supplier<? extends Item> blueWeapon;
    private final Supplier<? extends Item> redWeapon;
    private final float maxBonusDamage;

    /**
     * Item that harvests souls when a mob dies post hit. Upon reaching {@link #maxSouls}, the item
     * transforms into either the {@link #blueWeapon} or {@link #redWeapon} based on whether most
     * killed mobs were ranged/passive (blue) or melee (red).
     * Each kill grants the weapon increased base damage up to {@link #maxBonusDamage}.
     * @param maxSouls max souls before reaching max bonus damage and transforming into another weapon
     * @param blueWeapon transforms to this item when most killed mobs were passive or ranged, is supplier in case the input is static (null initially)
     * @param redWeapon transforms to this item when most killed mobs were melee, is supplier in case the input is static (null initially)
     * @param maxBonusDamage max bonus damage based on collected souls
     */
    public SoulHarvestTransform(int maxSouls, Supplier<? extends Item> blueWeapon, Supplier<? extends Item> redWeapon, float maxBonusDamage) {
        this.maxSouls = maxSouls;
        this.blueWeapon = blueWeapon;
        this.redWeapon = redWeapon;
        this.maxBonusDamage = maxBonusDamage;
    }

    @Override
    public void handleKill(LivingEntity target, ItemStack stack) {
        int amount = target.getType().is(ConventionalEntityTypeTags.BOSSES) ? 20 : 1;
        if (target.getType().is(ModTags.Entities.RANGED_MOBS) || target.getMainHandItem().getItem() instanceof ProjectileWeaponItem || target instanceof AgeableMob) {
            this.addAmount(stack, amount, ComponentRegistry.BLUE_SOULS);
        } else {
            this.addAmount(stack, amount, ComponentRegistry.RED_SOULS);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        if (!world.isClientSide() && entity instanceof Player player && entity.tickCount % 20 == 0) {
            if (this.getSouls(stack) >= this.maxSouls && slot == player.getInventory().selected) {
                ParticleHandler.particleSphere(world, 1000, entity.getX(), entity.getY() + .1f, entity.getZ(), ParticleTypes.FLAME, 1f);
                ParticleHandler.particleOutburstMap(world, 200, entity.getX(), entity.getY() + .1f, entity.getZ(), ParticleEvents.DAWNBREAKER_MAP, 1f);
                world.playSound(null, entity.blockPosition(), SoundRegistry.DAWNBREAKER_EVENT, SoundSource.HOSTILE, 0.8f, 1f);
                Item item = this.redWeapon.get();
                if (this.getDominantType(stack).equals(SoulType.BLUE)) {
                    item = this.blueWeapon.get();
                }
                ItemStack newStack = new ItemStack(item);
                WeaponUtil.copyOverItemComponents(world, stack, newStack);
                player.getInventory().setItem(slot, newStack);
                player.inventoryMenu.broadcastChanges();
            }
            float damage = WeaponUtil.getBaseAttackDamage(stack);
            float attackSpeed = WeaponUtil.getBaseAttackSpeed(stack);
            WeaponUtil.modifyStackAttributes(stack, damage + this.getBonusDamage(stack), attackSpeed);
        }
    }

    public void addAmount(ItemStack stack, int amount, DataComponentType<Integer> soulType) {
        amount += Optional.ofNullable(stack.get(soulType)).orElse(0);
        stack.set(soulType, amount);
    }

    public SoulType getDominantType(ItemStack stack) {
        int blue = Optional.ofNullable(stack.get(ComponentRegistry.BLUE_SOULS)).orElse(0);
        int red = Optional.ofNullable(stack.get(ComponentRegistry.RED_SOULS)).orElse(0);
        if (blue > red) {
            return SoulType.BLUE;
        } else {
            return SoulType.RED;
        }
    }

    public float getBonusDamage(ItemStack stack) {
        float soulPercent = (float) this.getSouls(stack) / (float) this.maxSouls;
        return this.maxBonusDamage * soulPercent;
    }

    public int getSouls(ItemStack stack) {
        int amount = 0;
        amount += Optional.ofNullable(stack.get(ComponentRegistry.BLUE_SOULS)).orElse(0);
        amount += Optional.ofNullable(stack.get(ComponentRegistry.RED_SOULS)).orElse(0);
        return amount;
    }

    @Override
    public boolean canCollectSouls() {
        return false;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(Component.translatable("tooltip.soulsweapons.transformation").withStyle(ChatFormatting.LIGHT_PURPLE));
        for (int i = 1; i <= 7; i++) {
            tooltip.add(Component.translatable("tooltip.soulsweapons.transformation." + i).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("tooltip.soulsweapons.transformation.8").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(Mth.floor(((float)this.getSouls(stack)/ this.maxSouls) * 100) + "%")
                        .withStyle(this.getDominantType(stack).equals(SoulType.BLUE) ? ChatFormatting.AQUA : ChatFormatting.RED)));
        return tooltip;
    }

    public enum SoulType {
        BLUE, RED
    }
}

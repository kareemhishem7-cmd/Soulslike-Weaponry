package net.soulsweaponry.items.gun;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.items.abilities.IHasAbilities;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public abstract class GunItem extends ProjectileWeaponItem implements IHasAbilities {

    protected final List<IAbility> abilities = new ArrayList<>();

    public GunItem(Properties settings) {
        super(settings);
    }

    @Override
    public List<IAbility> getAbilities() {
        return this.abilities;
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return IHasAbilities.super.getProjectiles();
    }

    @Override
    public int getEnchantmentValue() {
        return 7;
    }

    @Override
    public int getDefaultProjectileRange() {
        return 15;
    }

    @Override
    protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float speed, float divergence, float yaw, @Nullable LivingEntity target) {}
}
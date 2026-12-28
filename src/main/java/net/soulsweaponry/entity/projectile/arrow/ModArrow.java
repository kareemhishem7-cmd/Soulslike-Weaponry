package net.soulsweaponry.entity.projectile.arrow;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.soulsweaponry.mixin.PersistentProjectileEntityAccessor;
import net.soulsweaponry.mixin.PersistentProjectileEntityInvoker;
import org.jetbrains.annotations.Nullable;

public abstract class ModArrow extends Arrow {

    public ModArrow(EntityType<? extends Arrow> entityType, Level world) {
        super(entityType, world);
    }

    public ModArrow(EntityType<? extends Arrow> type, double x, double y, double z, Level world, ItemStack arrowStack, ItemStack weapon) {
        this(type, world);
        this.setPos(x, y, z);
        this.setPickupItemStack(arrowStack.copy());
        this.setCustomName(arrowStack.get(DataComponents.CUSTOM_NAME));
        Unit unit = arrowStack.remove(DataComponents.INTANGIBLE_PROJECTILE);
        if (unit != null) {
            this.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        }
        if (weapon != null && world instanceof ServerLevel serverWorld) {
            if (weapon.isEmpty()) {
                throw new IllegalArgumentException("Invalid weapon firing an arrow");
            }
            ((PersistentProjectileEntityAccessor)this).setWeaponStack(weapon.copy());
            int i = EnchantmentHelper.getPiercingCount(serverWorld, weapon, this.getPickupItemStackOrigin());
            if (i > 0) {
                ((PersistentProjectileEntityInvoker)this).invokeSetPierceLevel((byte) i);
            }
            EnchantmentHelper.onProjectileSpawned(serverWorld, weapon, this, item -> ((PersistentProjectileEntityAccessor) this).setWeaponStack(null));
        }
        if (!this.canHaveArrowEffects()) {
            this.setPickupItemStack(Items.ARROW.getDefaultInstance());
        }
    }

    public ModArrow(EntityType<? extends Arrow> type, LivingEntity owner, Level world, ItemStack stack, @Nullable ItemStack shotFrom) {
        this(type, owner.getX(), owner.getEyeY() - 0.1F, owner.getZ(), world, stack, shotFrom);
        this.setOwner(owner);
    }

    /**
     * @return whether the arrow should apply custom status effects based on the effect-arrow-item used
     */
    public abstract boolean canHaveArrowEffects();
}

package net.soulsweaponry.entity.projectile.noclip;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.HitResult;
import net.soulsweaponry.entity.projectile.ModPersistentProjectile;

public abstract class NoClipEntity extends ModPersistentProjectile {

    public NoClipEntity(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
        this.noPhysics = true;
        this.setBaseDamage(2D);
        this.pickup = Pickup.DISALLOWED;
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return Items.COAL.getDefaultInstance();
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }

    @Override
    public boolean isNoPhysics() {
        return true;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    protected void onHit(HitResult hitResult) {
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return false;
    }

    @Override
    protected ItemStack getPickupItem() {
        return Blocks.AIR.asItem().getDefaultInstance();
    }

    @Override
    protected boolean tryPickup(Player player) {
        return false;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    public boolean shouldAllowArrowSticking() {
        return false;
    }
}

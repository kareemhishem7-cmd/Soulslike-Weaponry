package net.soulsweaponry.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.ItemRegistry;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;

public class Cannonball extends SilverBulletEntity implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);

    public Cannonball(EntityType<? extends Cannonball> entityType, Level world) {
        super(entityType, world);
    }

    public Cannonball(Level world, LivingEntity owner, ItemStack bullet) {
        super(EntityRegistry.CANNONBALL, world, owner, bullet);
    }

    public Cannonball(Level world, LivingEntity owner) {
        super(EntityRegistry.CANNONBALL, world, owner, ItemRegistry.SILVER_BULLET.getDefaultInstance());
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.factory;
    }
}

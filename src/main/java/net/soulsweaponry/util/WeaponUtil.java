package net.soulsweaponry.util;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.entity.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.math.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.recipe.ItemUpgradeRecipe;
import net.soulsweaponry.registry.ComponentRegistry;
import net.soulsweaponry.registry.EnchantRegistry;
import org.apache.logging.log4j.util.TriConsumer;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

import static net.minecraft.world.item.Item.BASE_ATTACK_DAMAGE_ID;
import static net.minecraft.world.item.Item.BASE_ATTACK_SPEED_ID;

public class WeaponUtil {

    public static final ExplosionDamageCalculator DEFAULT_EXPLOSION_BEHAVIOR = new ExplosionDamageCalculator();

    /**
     * Returns the upgrade level of the item. One can upgrade it by mixing the item with
     * a Twinkling Titanite in the Smithing Table with a Netherite Upgrade Template.
     */
    public static int getUpgradeLevel(ItemStack stack) {
        return stack.getOrDefault(ComponentRegistry.ITEM_UPGRADE_LEVEL, 0);
    }

    /**
     * Copy over default item stack components such as enchants, damage or stack size.
     * Also copies over {@link ComponentRegistry#ITEM_UPGRADE_LEVEL} and bonus damage/speed
     * attributes gotten from it.
     * Mainly used in {@link net.soulsweaponry.api.trickweapon.TrickWeaponUtil} and
     * {@link net.soulsweaponry.items.abilities.targetdeath.SoulHarvestTransform}.
     * @param prevStack previous stack to copy from
     * @param newStack new stack to copy to from the prev stack
     */
    public static void copyOverItemComponents(Level world, ItemStack prevStack, ItemStack newStack) {
        int lvl = WeaponUtil.getUpgradeLevel(prevStack);
        float nextDamage = WeaponUtil.getBaseAttackDamage(newStack);
        float nextAttackSpeed = WeaponUtil.getBaseAttackSpeed(newStack);
        newStack.applyComponents(prevStack.getComponents());
        WeaponUtil.modifyStackAttributes(newStack, nextDamage, nextAttackSpeed);
        newStack.set(ComponentRegistry.ITEM_UPGRADE_LEVEL, lvl);
        newStack.setCount(prevStack.getCount());

        // Rebuild the upgrade level bonuses based on the new item type (so ranged bonuses for bows instead of melee, etc.)
        // Ignore if no upgrade recipe is found and keep old attributes
        ItemUpgradeRecipe recipe = UpgradeUtil.findItemUpgradeRecipeForBase(world, newStack);
        if (recipe != null) {
            float primaryPerLevel = recipe.primaryBonus();
            float secondaryPerLevel = recipe.secondaryBonus();
            UpgradeUtil.rebuildUpgradeAttributesForCurrentForm(newStack, lvl, primaryPerLevel, secondaryPerLevel);
        }
    }

    /**
     * Returns level of the damage enchant, for example {@code 5} for Sharpness V or {@code 4} for Smite IV
     */
    public static int getEnchantDamageBonus(ItemStack stack) {
        return getHighestEnchantInTag(stack, EnchantmentTags.DAMAGE_EXCLUSIVE);
    }

    /**
     * Get the highest level out of the enchants the stack has that are within the given tag.
     * For example: searching for enchants within {@code EnchantmentTags.DAMAGE_EXCLUSIVE_SET}
     * will return the highest level of sharpness, smite or whatever damage enchant the item
     * has.
     */
    public static int getHighestEnchantInTag(ItemStack stack, TagKey<Enchantment> tag) {
        return EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet().stream()
                .filter(e -> e.getKey().is(tag))
                .mapToInt(Map.Entry::getValue)
                .max()
                .orElse(0);
    }

    /**
     * Gets the level of a specific enchant based on the RegistryKey for simplicity.
     */
    public static int getLevel(ItemStack stack, ResourceKey<Enchantment> enchantKey) {
        Boolean disable = EnchantRegistry.DISABLED_ENCHANTMENTS.get(enchantKey);
        if (ConfigConstructor.disable_all_enchantments || (disable != null && disable)) {
            return 0;
        }
        for (Map.Entry<Holder<Enchantment>, Integer> e : EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet()) {
            if (e.getKey().unwrapKey().filter(key -> key.equals(enchantKey)).isPresent()) {
                return e.getValue();
            }
        }
        return 0;
    }

    public static void applyEnchantment(Level world, ItemStack stack, ResourceKey<Enchantment> enchantKey, int level) {
        var lookup = world.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        lookup.getHolder(enchantKey).ifPresentOrElse(
                entry -> stack.enchant(lookup.wrapAsHolder(entry.value()), level),
                () -> SoulsWeaponry.LOGGER.warn("Enchantment {} not found when trying to apply to {}", enchantKey, stack)
        );
    }

    public static float getBaseAttackDamage(ItemStack stack) {
        ItemAttributeModifiers src = stack.getItem().components()
                .getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);

        for (var e : src.modifiers()) {
            if (e.slot() == EquipmentSlotGroup.MAINHAND
                    && e.attribute().equals(Attributes.ATTACK_DAMAGE)
                    && e.modifier().operation() == AttributeModifier.Operation.ADD_VALUE
                    && BASE_ATTACK_DAMAGE_ID.equals(e.modifier().id())) {
                return (float) e.modifier().amount();
            }
        }
        return 0f;
    }


    public static float getBaseAttackSpeed(ItemStack stack) {
        ItemAttributeModifiers src = stack.getItem().components()
                .getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);

        for (var e : src.modifiers()) {
            if (e.slot() == EquipmentSlotGroup.MAINHAND
                    && e.attribute().equals(Attributes.ATTACK_SPEED)
                    && e.modifier().operation() == AttributeModifier.Operation.ADD_VALUE
                    && BASE_ATTACK_SPEED_ID.equals(e.modifier().id())) {
                return (float) e.modifier().amount();
            }
        }
        return 0f;
    }

    /**
     * Override the damage and attack speed inside the {@code DataComponentTypes.ATTRIBUTE_MODIFIERS} component
     * while keeping all other attributes as is. Call this in a tick method to update dynamically.
     * @param stack item stack
     * @param damage damage
     * @param attackSpeed attack speed, this is not pre-calculated so you need to enter {@code - (4f - 1.6f)}
     *                    if you want 1.6 in attack speed as a result
     */
    public static void modifyStackAttributes(ItemStack stack, float damage, float attackSpeed) {
        ItemAttributeModifiers source = stack.has(DataComponents.ATTRIBUTE_MODIFIERS)
                ? stack.get(DataComponents.ATTRIBUTE_MODIFIERS)
                : stack.getItem().components().getOrDefault(
                DataComponents.ATTRIBUTE_MODIFIERS,
                ItemAttributeModifiers.EMPTY
        );

        ItemAttributeModifiers.Builder b = ItemAttributeModifiers.builder();

        // copy everything EXCEPT the two base MAINHAND rows we want to replace
        for (ItemAttributeModifiers.Entry e : source.modifiers()) {
            ResourceLocation id = e.modifier().id();
            boolean isMainhand = e.slot() == EquipmentSlotGroup.MAINHAND;

            boolean isBaseDamage = isMainhand
                    && e.attribute().equals(Attributes.ATTACK_DAMAGE)
                    && BASE_ATTACK_DAMAGE_ID.equals(id);

            boolean isBaseSpeed = isMainhand
                    && e.attribute().equals(Attributes.ATTACK_SPEED)
                    && BASE_ATTACK_SPEED_ID.equals(id);

            if (isBaseDamage || isBaseSpeed) continue; // drop those, replace later instead

            b.add(e.attribute(), e.modifier(), e.slot());
        }

        // re-add the base rows with the dynamic values
        b.add(
                Attributes.ATTACK_DAMAGE,
                new AttributeModifier(BASE_ATTACK_DAMAGE_ID, damage, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND
        );
        b.add(
                Attributes.ATTACK_SPEED,
                new AttributeModifier(BASE_ATTACK_SPEED_ID, attackSpeed, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND
        );

        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, b.build());
    }

    public static EquipmentSlot getActiveHandSlot(Player player) {
        return LivingEntity.getSlotForHand(player.getUsedItemHand());
    }

    public static boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    public static boolean isFightModLoaded() {
        return isModLoaded("bettercombat") || isModLoaded("epicfight");
    }

    public static List<Integer> arrayToList(int[] array) {
        List<Integer> list = new ArrayList<>();
        for (int t : array) {
            list.add(t);
        }
        return list;
    }

    public static int getChargeTime(ItemStack stack, LivingEntity user, int remainingUseTicks) {
        int i;
        if (WeaponUtil.isModLoaded("epicfight")) {
            i = Integer.MAX_VALUE - remainingUseTicks;
        } else {
            i = stack.getItem().getUseDuration(stack, user) - remainingUseTicks;
        }
        return i;
    }

    public static Holder<MobEffect> parseStatusEffectId(String statusEffectId) {
        Holder<MobEffect> defaultEntry = MobEffects.DIG_SPEED;
        if (statusEffectId == null || statusEffectId.isBlank()) {
            return defaultEntry;
        }
        ResourceLocation directId = ResourceLocation.tryParse(statusEffectId.toLowerCase(Locale.ROOT));
        if (directId != null) {
            MobEffect eff = BuiltInRegistries.MOB_EFFECT.get(directId);
            if (eff != null) {
                return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(eff);
            }
        }
        return defaultEntry;
    }

    /**
     * Spawn/run something in a series of concentric circles around the start point,
     * rippling outwards. Ground‐detection is done using your doConsumerOnPoint logic.
     * @param world        world
     * @param yaw          players yaw in degrees
     * @param startPos     center point
     * @param maxYOffset   max vertical search offset, we look from startPos.y - maxYOffset to startPos.y + maxYOffset
     * @param ripples      how many rings to spawn
     * @param radiusAndMod vec2f: .x = base radius, .y = per‐ripples increment
     * @param consumer     tri‐consumer taking (position, warmupDelay, spawnYaw (degrees))
     */
    public static void doConsumerOnCircle(Level world, float yaw, Vec3 startPos, double maxYOffset, int ripples, Vec2 radiusAndMod, TriConsumer<Vec3, Integer, Float> consumer) {
        double minY = startPos.y() - maxYOffset;
        double maxY = startPos.y() + maxYOffset;
        float yawRad = (float) Math.toRadians(yaw);
        for (int wave = 0; wave < ripples; wave++) {
            double radius = radiusAndMod.x + wave * radiusAndMod.y;
            int step = Mth.floor(80f / (wave + 1f));
            for (int angleDeg = 0; angleDeg < 360; angleDeg += step) {
                float totalRad = yawRad + (angleDeg * (float)Math.PI / 180f);
                double x = startPos.x() + radius * Math.cos(totalRad);
                double z = startPos.z() + radius * Math.sin(totalRad);
                int warmup = 3 * (wave + 1);
                float spawnYaw = yaw + angleDeg;
                doConsumerOnPoint(world, x, z, minY, maxY, warmup, spawnYaw, consumer);
            }
        }
    }

    /**
     * Use this method when doing something in a line, for example spawn multiple {@code HolyMoonlightPillar} with delayed warmup
     * in a straight line from the user.
     * @param world world
     * @param yaw yaw of the user (often times needs to be plussed by 90)
     * @param startPos start position (for example the position of the user)
     * @param maxYOffset max y offset from the original y point the points can go through to find valid spot
     * @param amount amount of positions to generate/range outwards => amount of entities in the line
     * @param spacingModifier spacing modifier between each point, normally 1.75 or 1.25
     * @param consumer consumer accepting {@code Vec3d, Integer and Float}, where the vec3d is the position, integer is the delayed warmup and float is the yaw output for rotating the entity
     */
    public static void doConsumerOnLine(Level world, float yaw, Vec3 startPos, double maxYOffset, int amount, float spacingModifier, TriConsumer<Vec3, Integer, Float> consumer) {
        double minY = startPos.y() - maxYOffset;
        double maxY = startPos.y() + maxYOffset;
        float f = (float) Math.toRadians(yaw);
        for (int i = 0; i < amount; i++) {
            double h = spacingModifier * (double)(i + 1);
            doConsumerOnPoint(world, startPos.x() + (double)Mth.cos(f) * h, startPos.z() + (double)Mth.sin(f) * h, minY, maxY, -6 + i * 2, yaw, consumer);
        }
    }

    /**
     * Used in {@code doConsumerOnLine} method, do something on the position if valid (at right height, not inside solids blocks, etc.)
     * @param world world
     * @param x x position
     * @param z z position
     * @param minY min y with offset
     * @param maxY max y with offset
     * @param warmup warmup/delay for the entity, meant for entities such as {@code HolyMoonlightPillar} that should explode after a delay
     * @param yaw yaw of the entity for rotating the entity in the consumer
     * @param consumer consumer accepting {@code Vec3d, Integer and Float}, where the vec3d is the position, integer is the delayed warmup and float is the yaw output for rotating the entity
     */
    public static void doConsumerOnPoint(Level world, double x, double z, double minY, double maxY, int warmup, float yaw, TriConsumer<Vec3, Integer, Float> consumer) {
        BlockPos blockPos = BlockPos.containing(x, maxY, z);
        boolean valid = false;
        double shapeOffset = 0.0;
        do {
            BlockPos blockPos2 = blockPos.below();
            BlockState blockState = world.getBlockState(blockPos2);
            if (blockState.isFaceSturdy(world, blockPos2, Direction.UP)) {
                if (!world.isEmptyBlock(blockPos)) {
                    BlockState blockState2 = world.getBlockState(blockPos);
                    VoxelShape voxelShape = blockState2.getCollisionShape(world, blockPos);
                    if (!voxelShape.isEmpty()) {
                        shapeOffset = voxelShape.max(Direction.Axis.Y);
                    }
                }
                valid = true;
                break;
            }
            blockPos = blockPos.below();
        } while (blockPos.getY() >= Mth.floor(minY) - 1);
        if (valid) {
            consumer.accept(new Vec3(x, (double)blockPos.getY() + shapeOffset, z), warmup, yaw);
        }
    }

    /**
     * Get the luck attribute of the entity.
     * Luck = 1 * effect_amplifier, is normally at 0 without other effects or interactions.
     */
    public static int getLuckFactor(LivingEntity entity) {
        return Mth.floor(entity.getAttributeValue(Attributes.LUCK) * 2 + 2);
    }

    /**
     *
     * @param user user (checks this entity for luck attribute)
     * @param list list of LuckChosenObjects that should be picked at random based on LuckType
     * @return the chosen object, such as a random entity type or random enum
     * @param <T> the object type stored in LuckChosenObject
     */
    @Nullable
    public static <T> T getRandomlyChosenObject(LivingEntity user, List<LuckChosenObject<T>> list, boolean flipLuckTypes) {
        List<LuckChosenObject<T>> projectileList = new ArrayList<>();
        int modifier = flipLuckTypes ? -1 : 1;
        for (LuckChosenObject<T> luckChosen : list) {
            switch (luckChosen.getLuckType()) {
                case BAD -> luckChosen.setLuckFactor(luckChosen.getLuckFactor() + (modifier * - WeaponUtil.getLuckFactor(user)));
                case GOOD -> luckChosen.setLuckFactor(luckChosen.getLuckFactor() + (modifier * WeaponUtil.getLuckFactor(user)));
            }
            if (luckChosen.getLuckFactor() > 0) {
                projectileList.add(luckChosen);
            }
        }
        int totalChance = 0;
        for (LuckChosenObject<T> object : projectileList) {
            totalChance += object.getLuckFactor();
        }
        int random = user.getRandom().nextInt(totalChance);
        int cumulativeFactor = 0;
        for (LuckChosenObject<T> luckChosen : projectileList) {
            cumulativeFactor += luckChosen.getLuckFactor();
            if (random < cumulativeFactor) {
                return luckChosen.getObject();
            }
        }
        return null;
    }

    public enum LuckType {
        GOOD, NEUTRAL, BAD
    }

    /**
     * Helper method to launch a target the way it is facing, used mostly
     * by items using Riptide effect such as Comet Spear or Mjölnir.
     * Keep in mind that the world must be client side to apply movement!
     * @param target target to launch
     */
    public static void launchTarget(LivingEntity target, float launchPower, boolean reverse) {
        float f = target.getYRot();
        float g = target.getXRot();
        float rad = 0.017453292F; // pi / 180
        float h = -Mth.sin(f * rad) * Mth.cos(g * rad);
        float k = -Mth.sin(g * rad);
        float l = Mth.cos(f * rad) * Mth.cos(g * rad);
        float m = Mth.sqrt(h * h + k * k + l * l);
        float n = 3.0F * (launchPower / 4.0F);
        h *= n / m;
        k *= n / m;
        l *= n / m;
        if (reverse) {
            h = -h;
            k = -k;
            l = -l;
        }
        target.push(h, k, l);
    }

    /**
     * Helper method to make attributes with the identifier being a combination of the mod id, attribute id and equipment slot.
     * Add an Operation parameter to replace ADDITION later if you feel like it.
     */
    @Nullable
    public static AttributeModifier makeAttribute(Holder<Attribute> attr, EquipmentSlot slot, float amount) {
        return makeAttribute(attr, slot.getName().toLowerCase(), amount);
    }

    /**
     * Helper method to make attributes with the identifier being a combination of the mod id, attribute id and custom name.
     * Add an Operation parameter to replace ADDITION later if you feel like it.
     */
    @Nullable
    public static AttributeModifier makeAttribute(Holder<Attribute> attr, String name, float amount) {
        // Don't display attributes with 0
        if (amount == 0) {
            return null;
        }
        // e.g. "soulsweapons:bleed_buildup:chungus"
        // Any non [a-z0-9/._-] character will be replaced with "-" to satisfy Identifier class (Looking at you, Mjölnir)
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, String.format("%s.%s", attr.value().getDescriptionId(), name));
        return new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE);
    }

    /**
     * Helper method to make attributes with the identifier being a combination of the mod id, attribute id and equipment slot.
     * This takes in an array of doubles that is used to map the values to the armor equipment slot (head to feet).
     * No values beyond the 4th (3) index will be used.
     * Add an Operation parameter to replace ADDITION later if you feel like it.
     */
    @Nullable
    public static AttributeModifier makeAttribute(Holder<Attribute> attr, EquipmentSlot slot, float[] perSlotValues) {
        // Minecraft has feet at index 0 so just follow that pattern
        int idx = switch (slot) {
            case HEAD -> 3;
            case CHEST -> 2;
            case LEGS -> 1;
            case FEET -> 0;
            default -> throw new IllegalArgumentException("Unexpected slot " + slot);
        };
        double amount = perSlotValues[idx];
        return makeAttribute(attr, slot, (float) amount);
    }

    /**
     * Returns a list of all the entity types within an array of identifiers as strings, i.e. "minecraft:chicken".
     * Defaults to minecraft:entity if only the entity name/id was written, so if only "chicken" was
     * mentioned, it would return "minecraft:chicken".
     */
    public static List<EntityType<?>> getEntityListOffArray(String[] array) {
        Set<String> stringSet = Set.of(array);
        return stringSet.stream().map((str) -> {
            ResourceLocation entityId = ResourceLocation.parse(str.contains(":") ? str : "minecraft:" + str);
            return BuiltInRegistries.ENTITY_TYPE.get(entityId);
        }).collect(Collectors.toList());
    }

    /**
     * Create a new builder with all the attributes from the previous component {@code toCopyFrom}.
     * Should usually take in {@code super.getAttributeModifiers()} from {@link ArmorItem#getDefaultAttributeModifiers}
     * when it comes to armor items.
     */
    public static ItemAttributeModifiers.Builder createAndCopyAttributes(ItemAttributeModifiers toCopyFrom) {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        for (ItemAttributeModifiers.Entry e : toCopyFrom.modifiers()) {
            builder.add(e.attribute(), e.modifier(), e.slot());
        }
        return builder;
    }

    /**
     * Simulate an explosion without breaking blocks or killing item entities. The range, damage and knockback
     * should match as if it was a legit explosion.
     * @param world world
     * @param explosionCauser entity that caused the explosion and will NOT take damage from it
     * @param power power of the explosion
     * @param x x
     * @param y y
     * @param z z
     */
    public static void simulateExplosion(ServerLevel world, Entity explosionCauser, float power, double x, double y, double z) {
        if (power <= 0.0F) {
            return;
        }
        float radius = power * 2f;
        Vec3 explosionPos = new Vec3(x, y, z);
        AABB affectedBox = new AABB(
                Mth.floor(x - radius - 1.0),
                Mth.floor(y - radius - 1.0),
                Mth.floor(z - radius - 1.0),
                Mth.floor(x + radius + 1.0),
                Mth.floor(y + radius + 1.0),
                Mth.floor(z + radius + 1.0)
        );
        DamageSource damageSource = Explosion.getDefaultDamageSource(world, explosionCauser);
        Explosion explosion = new Explosion(
                world,
                explosionCauser,
                damageSource,
                DEFAULT_EXPLOSION_BEHAVIOR,
                x, y, z,
                power,
                false,
                Explosion.BlockInteraction.KEEP,
                ParticleTypes.EXPLOSION,
                ParticleTypes.EXPLOSION_EMITTER,
                SoundEvents.GENERIC_EXPLODE
        );
        for (Entity target : world.getEntities(explosionCauser, affectedBox)) {
            if (target instanceof ItemEntity || target.ignoreExplosion(explosion)) {
                continue;
            }
            double distanceRatio = Math.sqrt(target.distanceToSqr(explosionPos)) / radius;
            if (distanceRatio > 1.0) {
                continue;
            }
            double knockbackX = target.getX() - x;
            double knockbackY = (target instanceof PrimedTnt ? target.getY() : target.getEyeY()) - y;
            double knockbackZ = target.getZ() - z;
            double distance = Math.sqrt(knockbackX * knockbackX + knockbackY * knockbackY + knockbackZ * knockbackZ);

            if (distance == 0.0) {
                continue;
            }
            knockbackX /= distance;
            knockbackY /= distance;
            knockbackZ /= distance;
            if (DEFAULT_EXPLOSION_BEHAVIOR.shouldDamageEntity(explosion, target)) {
                target.hurt(damageSource, DEFAULT_EXPLOSION_BEHAVIOR.getEntityDamageAmount(explosion, target));
            }

            double exposure = Explosion.getSeenPercent(explosionPos, target);
            double knockbackStrength = (1.0 - distanceRatio) * exposure * DEFAULT_EXPLOSION_BEHAVIOR.getKnockbackMultiplier(target);
            if (target instanceof LivingEntity livingTarget) {
                knockbackStrength *= 1.0 - livingTarget.getAttributeValue(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE);
            }

            Vec3 knockback = new Vec3(knockbackX * knockbackStrength, knockbackY * knockbackStrength, knockbackZ * knockbackStrength);
            target.setDeltaMovement(target.getDeltaMovement().add(knockback));
            target.hurtMarked = true;
            target.onExplosionHit(explosionCauser);
        }

        float pitch = (1.0F + (world.random.nextFloat() - world.random.nextFloat()) * 0.2F) * 0.7F;
        world.playSound(null, BlockPos.containing(x, y, z), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 4.0F, pitch);
        world.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
    }
}

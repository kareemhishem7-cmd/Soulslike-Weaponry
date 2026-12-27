package net.soulsweaponry.entity.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.networking.PacketHelper;
import net.soulsweaponry.networking.S2C.packets.StopBossMusicS2C;
import net.soulsweaponry.util.IAnimatedDeath;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class BossEntity extends Monster implements IAnimatedDeath {
    
    protected final ServerBossEvent bossBar;
    private boolean hasUpdatedHealth = false;
    private boolean playingMusic = false;
    private int blockBreakingCooldown;

    protected BossEntity(EntityType<? extends Monster> entityType, Level world, BossBarColor barColor) {
        super(entityType, world);
        this.bossBar = (ServerBossEvent)(new ServerBossEvent(this.getDisplayName(), barColor, BossBarOverlay.NOTCHED_10)).setDarkenScreen(true);
        this.xpReward = this.getXp();
    }

    public abstract int getXp();

    @Override
    protected void customServerAiStep() {
        if (!this.hasUpdatedHealth) {
            this.setHealth(this.getMaxHealth());
            this.hasUpdatedHealth = true;
        }
        this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
    }
    //TODO stop music if players are far enough away & stop minecraft music if playing
    public void tryToPlayBossMusic() {
        if (this.hasBossMusic() && !this.level().isClientSide && !playingMusic) {
            this.level().playSound(null, this.blockPosition(), this.getBossMusic(), SoundSource.MUSIC, 1f, 1f);
            this.playingMusic = true;
        }
    }

    //TODO always render as long as not in idle? (meaning always render when doing attack so no desync happens)

    @Override
    public void tick() {
        super.tick();
        if (this.isSpawning()) {
            this.tryToPlayBossMusic();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.getHealth() - amount > 0f) {
            this.tryToPlayBossMusic();
        }
        if (this.blockBreakingCooldown <= 0) {
            this.blockBreakingCooldown = 20;
        }
        return super.hurt(source, amount);
    }

    public abstract boolean isSpawning();

    public abstract SoundEvent getBossMusic();
    public abstract boolean hasBossMusic();

    public boolean isPlayingMusic() {
        return playingMusic;
    }

    public void setPlayingMusic(boolean playingMusic) {
        this.playingMusic = playingMusic;
    }

    /**
     * Gets the reduced cooldown in ticks for the boss' next attack based on number of attackers,
     * increased if the attackers are players. Will make huge raids more interesting.
     * <p> Returns {@code 5} for each player, and {@code 2} for other entities, such as
     * summons.
     */
    public int getReducedCooldownAttackers() {
        List<LivingEntity> attackers = this.getAttackers();
        int reduced = 0;
        for (LivingEntity entity : attackers) {
            reduced += entity instanceof Player ? 5 : 2;
        }
        return reduced;
    }

    /**
     * Get all the attacking entities within 10 blocks radius from the bounding box of the boss.
     */
    public List<LivingEntity> getAttackers() {
        AABB box = this.getBoundingBox().inflate(10);
        List<Entity> entities = this.level().getEntities(this, box);
        ArrayList<LivingEntity> attackers = new ArrayList<>();
        for (Entity entity : entities) {
            if (entity instanceof LivingEntity && ((LivingEntity)entity).getLastHurtMob() == this) {
                attackers.add((LivingEntity) entity);
            }
        }
        return attackers;
    }

    /**
     * Returns a list of all attacking {@code players} only within 10 blocks radius of the boss' bounding box.
     */
    public List<Player> getAttackingPlayers() {
        List<LivingEntity> entities = this.getAttackers();
        ArrayList<Player> players = new ArrayList<>();
        for (LivingEntity entity : entities) {
            if (entity instanceof Player) {
                players.add((Player) entity);
            }
        }
        return players;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putBoolean("HasUpdatedHealth", this.hasUpdatedHealth);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (this.hasCustomName()) {
           this.bossBar.setName(this.getDisplayName());
        }
        if (nbt.contains("HasUpdatedHealth")) {
            this.hasUpdatedHealth = nbt.getBoolean("HasUpdatedHealth");
        }
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossBar.setName(this.getDisplayName());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.setDeath();
        if (this.getBossMusic() != null && this.hasBossMusic() && this.level() instanceof ServerLevel serverWorld) {
            PacketHelper.sendToAllPlayersS2C(serverWorld, this.blockPosition(), new StopBossMusicS2C(this.getBossMusic().getLocation()));
        }
    }

    @Override
    protected boolean isAlwaysExperienceDropper() {
        return true;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected boolean canRide(Entity entity) {
        return false;
    }

    @Override
    public abstract void tickDeath();

    @Override
    public abstract int getTicksUntilDeath();

    @Override
    public abstract int getDeathTicks();

    @Override
    public abstract void setDeath();

    @Override
    public abstract boolean fireImmune();

    @Override
    public abstract boolean isInvertedHealAndHarm();

    @Override
    public abstract boolean canDisableShield();

    /**
     * Should be called during damage method for bosses that are projectile immune to check whether the entity
     * should damage the boss or not.
     */
    public boolean isProjectileWhitelisted(DamageSource source) {
        if (source.getDirectEntity() != null) {
            return this.isProjectileWhitelisted(source.getDirectEntity());
        }
        return false;
    }

    /**
     * Should be called during damage method for bosses that are projectile immune to check whether the entity
     * should damage the boss or not.
     */
    public boolean isProjectileWhitelisted(Entity entity) {
        ResourceLocation projectileId = EntityType.getKey(entity.getType());
        if (projectileId == null) {
            return false;
        }

        EntityType<?> type = entity.getType();
        for (String raw : this.getWhitelistedProjectiles()) {
            if (raw == null || raw.isEmpty()) {
                continue;
            }

            String s = raw.trim();
            // Tag form, i.e: "#minecraft:arrows" or "#soulsweapons:something"
            if (s.startsWith("#")) {
                String tagStr = s.substring(1); // drop '#'
                ResourceLocation tagId = tagStr.contains(":")
                        ? ResourceLocation.parse(tagStr)
                        : ResourceLocation.fromNamespaceAndPath(projectileId.getNamespace(), tagStr);
                TagKey<EntityType<?>> tagKey = TagKey.create(Registries.ENTITY_TYPE, tagId);
                if (type.builtInRegistryHolder().is(tagKey)) {
                    return true;
                }
                continue;
            }

            // Normal ID form, i.e: "arrow", "minecraft:arrow", "big_moonlight_projectile", "soulsweapons:big_moonlight_projectile"
            ResourceLocation whitelistId = s.contains(":")
                    ? ResourceLocation.parse(s) // full ID given
                    : ResourceLocation.fromNamespaceAndPath(projectileId.getNamespace(), s); // use projectile's namespace by default

            if (whitelistId.equals(projectileId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Should be overwritten to get a list of projectiles that should damage the boss regardless of abilities the boss
     * has, such as projectile immunity.
     */
    public String[] getWhitelistedProjectiles() {
        return new String[0];
    }

    /**
     * @return Array of status effect identifiers that the boss is immune to
     */
    public abstract String[] getBlacklistedStatusEffects();

    @Override
    public boolean addEffect(MobEffectInstance effect, @Nullable Entity source) {
        String effectId = Objects.requireNonNull(BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect().value())).toString();
        for (String blacklisted : this.getBlacklistedStatusEffects()) {
            if (blacklisted.equals(effectId)) {
                return false;
            }
        }
        return super.addEffect(effect, source);
    }

    /**
     * Call during mobTick() to break blocks around the boss when taking damage to make way.
     */
    public void breakSurroundingBlocks() {
        if (ConfigConstructor.can_bosses_break_blocks) {
            if (this.blockBreakingCooldown > 0) {
                this.blockBreakingCooldown--;
                if (this.blockBreakingCooldown == 0 && this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                    boolean blockBroken = false;
                    int j = Mth.floor(this.getBbWidth() / 2.0F + 1.0F);
                    int k = Mth.floor(this.getBbHeight());
                    for (BlockPos blockPos : BlockPos.betweenClosed(this.getBlockX() - j, this.getBlockY(), this.getBlockZ() - j, this.getBlockX() + j, this.getBlockY() + k, this.getBlockZ() + j)) {
                        BlockState blockState = this.level().getBlockState(blockPos);
                        if (canDestroy(blockState, blockPos)) {
                            blockBroken = this.level().destroyBlock(blockPos, true, this) || blockBroken;
                        }
                    }
                    if (blockBroken) {
                        this.level().levelEvent(null, LevelEvent.SOUND_WITHER_BLOCK_BREAK, this.blockPosition(), 0);
                    }
                }
            }
        }
    }

    public boolean canDestroy(BlockState block, BlockPos pos) {
        return !block.isAir() && !(block.getBlock() instanceof BaseEntityBlock) && block.getDestroySpeed(this.level(), pos) >= 0.0F && !block.is(BlockTags.WITHER_IMMUNE);
    }
}

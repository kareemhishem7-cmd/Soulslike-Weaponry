package net.soulsweaponry.api.entitystats;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.soulsweaponry.SoulsWeaponry;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class EntityStatsUtil implements IdentifiableResourceReloadListener {

    private static final String FOLDER = "entitystats";
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "entity_attributes");
    private static final Gson GSON = new Gson();
    private static final Map<ResourceLocation, EntityStats> statsMap = new HashMap<>();

    public static Optional<EntityStats> getStats(ResourceLocation entityId) {
        return Optional.ofNullable(statsMap.get(entityId));
    }

    public static ResourceLocation getEntityIdentifier(Entity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
    }

    public static Optional<EntityStats> getStats(Entity entity) {
        return getStats(getEntityIdentifier(entity));
    }

    @Override
    public ResourceLocation getFabricId() {
        return ID;
    }

    @Override
    public CompletableFuture<Void> reload(PreparationBarrier synchronizer,
                                          ResourceManager manager,
                                          ProfilerFiller prepareProfiler,
                                          ProfilerFiller applyProfiler,
                                          Executor prepareExecutor,
                                          Executor applyExecutor) {
        CompletableFuture<Map<ResourceLocation, EntityStats>> loadFuture = CompletableFuture.supplyAsync(() -> {
            Map<ResourceLocation, EntityStats> newStats = new HashMap<>();
            manager.listResources(FOLDER, id -> id.getPath().endsWith(".json")).forEach((resId, resource) -> {
                String path = resId.getPath(); // i.e "entitystats/returning_knight.json"
                String fileName = path.substring(FOLDER.length() + 1);
                String entityName = fileName.substring(0, fileName.length() - 5);
                ResourceLocation entityId = ResourceLocation.fromNamespaceAndPath(resId.getNamespace(), entityName);
                try (var stream = manager.getResource(resId).get().open(); var reader = new InputStreamReader(stream)) {
                    EntityStats stats = GSON.fromJson(JsonParser.parseReader(reader), EntityStats.class);
                    newStats.put(entityId, stats);
                } catch (IOException | JsonSyntaxException e) {
                    System.err.println("Error loading entitystats JSON '" + resId + "': " + e.getMessage());
                }
            });
            return newStats;
        }, prepareExecutor);

        // Wait for synchronizer then apply on the executor
        return loadFuture.thenComposeAsync(loaded ->
                        synchronizer.wait(getFabricId())
                                .thenRunAsync(() -> {
                                    statsMap.clear();
                                    statsMap.putAll(loaded);
                                }, applyExecutor)
                , applyExecutor);
    }

    public static void register() {
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new EntityStatsUtil());
    }

    /**
     * Calculates a reduced amount based on the resistance provided, likely coming from an entity.
     * <p> {@code result = amount * 2^(-resistance * 0.01)} </p>
     * Some results for clarity:
     * <p> resistance = -100 => 200% of amount </p>
     * <p> resistance = 0 => 100% </p>
     * <p> resistance = 10 => 93% </p>
     * <p> resistance = 25 => 84% </p>
     * <p> resistance = 50 => 71% </p>
     * <p> resistance = 75 => 59% </p>
     * <p> resistance = 100 => 50% </p>
     * <p> resistance = 150 => 35% </p>
     * <p> resistance = 300 => 12.5% </p>
     */
    public static float calculateResistance(float resistance, float amountToReduce) {
        return Math.round(amountToReduce * Math.pow(2, -resistance * 0.01));
    }
}

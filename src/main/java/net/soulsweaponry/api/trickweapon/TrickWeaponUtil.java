package net.soulsweaponry.api.trickweapon;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.registry.ComponentRegistry;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TrickWeaponUtil {

    public static Map<ResourceLocation, ResourceLocation> itemMappings = new HashMap<>();

    public static void loadMappings(ResourceManager manager) {
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<Map<String, Object>>() {}.getType();
            Map<ResourceLocation, ResourceLocation> newMappings = new HashMap<>();
            // Get all resources with the same path
            List<Resource> resources = manager.getResourceStack(ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "trickweapons/item_mappings.json"));
            boolean shouldReplace = false;
            for (Resource resource : resources) {
                try (var stream = resource.open(); InputStreamReader reader = new InputStreamReader(stream)) {
                    Map<String, Object> rawJson = gson.fromJson(reader, type);
                    // Check if "replace" is specified and clear mappings if replace is true
                    Object replaceValue = rawJson.get("replace");
                    if (replaceValue instanceof Boolean && (Boolean) replaceValue) {
                        shouldReplace = true;
                        newMappings.clear();
                    }
                    for (Map.Entry<String, Object> entry : rawJson.entrySet()) {
                        if ("replace".equals(entry.getKey())) continue;
                        String key = entry.getKey();
                        String value = entry.getValue().toString();
                        ResourceLocation keyId = ResourceLocation.tryParse(key);
                        ResourceLocation valueId = ResourceLocation.tryParse(value);
                        if (keyId != null && valueId != null) {
                            newMappings.put(keyId, valueId);
                        } else {
                            SoulsWeaponry.LOGGER.warn("Invalid identifier in item mappings: {}", entry);
                        }
                    }
                }
            }
            if (shouldReplace) {
                itemMappings.clear();
            }
            itemMappings.putAll(newMappings);
        } catch (Exception e) {
            SoulsWeaponry.LOGGER.error("Failed to load trick weapon item mappings.", e);
        }
    }

    public static void loadMappings(MinecraftServer server) {
        loadMappings(server.getResourceManager());
    }

    @Nullable
    public static Item getMappedItem(Item heldItem) {
        ResourceLocation heldItemId = BuiltInRegistries.ITEM.getKey(heldItem);
        ResourceLocation itemId = itemMappings.get(heldItemId);
        if (itemId != null) {
            return BuiltInRegistries.ITEM.get(itemId);
        }
        return null;
    }

    @Nullable
    public static Item getMappedItem(ItemStack heldStack) {
        String mapped = heldStack.get(ComponentRegistry.MAPPED_TRICK_WEAPON);
        if (mapped != null) {
            return BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(mapped));
        } else {
            return getMappedItem(heldStack.getItem());
        }
    }

    @Nullable
    public static Component getMappedItemName(ItemStack heldItem) {
        Item mappedItem = getMappedItem(heldItem);
        if (mappedItem != null) {
            return mappedItem.getDescription();
        }
        return null;
    }

    @Nullable
    public static ItemStack getMappedStack(Level world, ItemStack heldStack) {
        Item item = getMappedItem(heldStack);
        if (item == null) {
            return null;
        }
        ItemStack outStack = item.getDefaultInstance();
        WeaponUtil.copyOverItemComponents(world, heldStack, outStack);
        outStack.set(ComponentRegistry.MAPPED_TRICK_WEAPON, BuiltInRegistries.ITEM.getKey(heldStack.getItem()).toString());
        return outStack;
    }
}

package net.soulsweaponry.util;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;

public class NbtHelper {

    public static CompoundTag serializeUUIDArray(UUID[] uuids) {
        CompoundTag tag = new CompoundTag();
        for (int i = 0; i < uuids.length; i++) {
            tag.putUUID("UUID" + i, uuids[i]);
        }
        return tag;
    }

    public static UUID[] deserializeUUIDArray(CompoundTag tag) {
        UUID[] uuids = new UUID[tag.size()];
        for (int i = 0; i < tag.size(); i++) {
            uuids[i] = tag.getUUID("UUID" + i);
        }
        return uuids;
    }

    public static void saveUUIDArr(CompoundTag tag, UUID[] uuids, String arrayId) {
        tag.put(arrayId, serializeUUIDArray(uuids));
    }

    /**
     * Get the saved UUID array in the given compound tag.
     * @param tag compound
     * @param arrayId id of the UUID array in the compound
     * @return the UUID array
     */
    public static UUID[] getUUIDArr(CompoundTag tag, String arrayId) {
        return deserializeUUIDArray(tag.getCompound(arrayId));
    }

    /**
     * Add a specified UUID from the uuid list in the nbt
     * @param tag Compound
     * @param uuid UUID to remove
     * @param arrayId id of the UUID array in the compound
     */
    public static void addUUIDToArr(CompoundTag tag, UUID uuid, String arrayId) {
        UUID[] existingUUIDs = getUUIDArr(tag, arrayId);
        UUID[] newUUIDs = new UUID[existingUUIDs.length + 1];
        System.arraycopy(existingUUIDs, 0, newUUIDs, 0, existingUUIDs.length);
        newUUIDs[existingUUIDs.length] = uuid;
        saveUUIDArr(tag, newUUIDs, arrayId);
    }

    /**
     * Remove a specified UUID from the uuid list in the nbt
     * @param tag Compound
     * @param uuidToRemove UUID to remove
     * @param arrayId id of the UUID array in the compound
     */
    public static void removeUUIDFromArr(CompoundTag tag, UUID uuidToRemove, String arrayId) {
        UUID[] existingUUIDs = getUUIDArr(tag, arrayId);
        int newSize = existingUUIDs.length - 1;
        UUID[] newUUIDs = new UUID[newSize];
        int newIndex = 0;
        for (UUID uuid : existingUUIDs) {
            if (!uuid.equals(uuidToRemove)) {
                newUUIDs[newIndex] = uuid;
                newIndex++;
            }
        }
        saveUUIDArr(tag, newUUIDs, arrayId);
    }
}
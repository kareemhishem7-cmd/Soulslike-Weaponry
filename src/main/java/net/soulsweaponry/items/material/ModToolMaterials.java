package net.soulsweaponry.items.material;

import net.minecraft.world.item.ToolMaterial;
import net.soulsweaponry.util.ModTags;

public class ModToolMaterials {

    public static final ToolMaterial IRON_BLOCK = new ToolMaterial(
            ModTags.Blocks.INCORRECT_FOR_IRON_BLOCK_TOOL, 1537, 8.0f, -1.0f, 16, ModTags.Items.IRON_BLOCK_REPAIR);
    public static final ToolMaterial LOST_SOUL = new ToolMaterial(
            ModTags.Blocks.INCORRECT_FOR_LOST_SOUL_TOOL, 328, 7.0f, -1.0f, 20, ModTags.Items.LOST_SOUL_REPAIR);
    public static final ToolMaterial LOST_SOUL_DURABLE = new ToolMaterial(
            ModTags.Blocks.INCORRECT_FOR_LOST_SOUL_DURABLE_TOOL, 1537, 7.0f, -1.0f, 14, ModTags.Items.LOST_SOUL_REPAIR);
    public static final ToolMaterial MOONSTONE_OR_VERGLAS = new ToolMaterial(
            ModTags.Blocks.INCORRECT_FOR_MOONSTONE_OR_VERGLAS_TOOL, 1756, 10.0f, -1.0f, 10, ModTags.Items.MOONSTONE_OR_VERGLAS_REPAIR);
    public static final ToolMaterial CRIMSON_INGOT = new ToolMaterial(
            ModTags.Blocks.INCORRECT_CRIMSON_INGOT_TOOL, 1984, 10.0f, -1.0f, 8, ModTags.Items.CRIMSON_INGOT_REPAIR);
    public static final ToolMaterial MOONSTONE_TOOL = new ToolMaterial(
            ModTags.Blocks.INCORRECT_FOR_MOONSTONE_TOOL, 1721, 8.5f, 3.0f, 12, ModTags.Items.MOONSTONE_OR_VERGLAS_REPAIR);
    public static final ToolMaterial ECHO_SHARD = new ToolMaterial(
            ModTags.Blocks.INCORRECT_FOR_ECHO_SHARD_TOOL, 2548, 10.0f, -1.0f, 10, ModTags.Items.ECHO_SHARD_REPAIR);
}

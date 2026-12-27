package net.soulsweaponry.registry;

import net.minecraft.block.*;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.MagmaBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.blocks.*;
import net.soulsweaponry.blocks.entity.CrimsonObsidianBlockEntity;

import java.util.function.ToIntFunction;

public class BlockRegistry {

    public static final Block CRIMSON_OBSIDIAN = new CrimsonObsidian(BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN)
        .strength(50.0F, 1200.0F) //hardness and resistance, check wiki
        .sound(SoundType.STONE)
        .lightLevel(state -> 10)
        .requiresCorrectToolForDrops().noOcclusion());
    public static final Block INFUSED_BLACKSTONE = new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BLACKSTONE).strength(1.8F, 7.0F).sound(SoundType.STONE).requiresCorrectToolForDrops());
    public static final Block CRACKED_INFUSED_BLACKSTONE = new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BLACKSTONE).strength(1.8F, 7.0F) .sound(SoundType.STONE).requiresCorrectToolForDrops());
    public static final Block MOONSTONE_ORE = new DropExperienceBlock(UniformInt.of(4, 8), BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_ORE).strength(3.0F, 3.0F).sound(SoundType.STONE).lightLevel(state -> 9).requiresCorrectToolForDrops());
    public static final Block MOONSTONE_ORE_DEEPSLATE = new DropExperienceBlock(UniformInt.of(4, 8), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_DIAMOND_ORE).strength(4.5F, 3.0F).sound(SoundType.DEEPSLATE).lightLevel(state -> 9).requiresCorrectToolForDrops());
    public static final Block MOONSTONE_BLOCK = new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).strength(5.0F, 6.0F).sound(SoundType.AMETHYST).requiresCorrectToolForDrops());
    public static final AltarBlock ALTAR_BLOCK = new AltarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).strength(30F, 800.0F).sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops());
    public static final WitheredBlock WITHERED_DIRT = new WitheredBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GRAVEL).strength(0.3F).sound(SoundType.GRAVEL), Blocks.DIRT);
    public static final WitheredBlock WITHERED_GRASS_BLOCK = new WitheredBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GRASS_BLOCK).strength(0.5F).sound(SoundType.GRAVEL), Blocks.GRASS_BLOCK);
    public static final WitheredGrass WITHERED_GRASS = new WitheredGrass(BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS).noCollission().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XYZ), Blocks.SHORT_GRASS);
    public static final WitheredGrass WITHERED_FERN = new WitheredGrass(BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS).noCollission().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XYZ), Blocks.FERN);
    public static final WitheredGrass WITHERED_BERRY_BUSH = new WitheredGrass(BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS).noCollission().instabreak().sound(SoundType.GRASS), Blocks.SWEET_BERRY_BUSH);
    public static final WitheredFlower HYDRANGEA = new WitheredFlower(EffectRegistry.DECAY, BlockBehaviour.Properties.ofFullCopy(Blocks.POPPY).noCollission().instabreak().sound(SoundType.GRASS));
    public static final WitheredTallGrass WITHERED_TALL_GRASS = new WitheredTallGrass(BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS).noCollission().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ), Blocks.TALL_GRASS);
    public static final WitheredTallGrass WITHERED_LARGE_FERN = new WitheredTallGrass(BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS).noCollission().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ), Blocks.LARGE_FERN);
    public static final WitheredTallFlower OLEANDER = new WitheredTallFlower(BlockBehaviour.Properties.ofFullCopy(Blocks.ROSE_BUSH).noCollission().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ), Blocks.LARGE_FERN, EffectRegistry.DECAY);
    public static final BlackstonePedestal BLACKSTONE_PEDESTAL = new BlackstonePedestal(BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).strength(20.0f, 400.0f).sound(SoundType.STONE).requiresCorrectToolForDrops());
    public static final Block VERGLAS_ORE = new DropExperienceBlock(UniformInt.of(4, 8), BlockBehaviour.Properties.ofFullCopy(Blocks.EMERALD_ORE).strength(3.0F, 3.0F).sound(SoundType.STONE).requiresCorrectToolForDrops());
    public static final Block VERGLAS_ORE_DEEPSLATE = new DropExperienceBlock(UniformInt.of(4, 8), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_EMERALD_ORE).strength(4.5F, 3.0F).sound(SoundType.DEEPSLATE).requiresCorrectToolForDrops());
    public static final Block VERGLAS_BLOCK = new TransparentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).mapColor(MapColor.WARPED_STEM).strength(5.0F, 6.0F).sound(SoundType.AMETHYST).noOcclusion().requiresCorrectToolForDrops());
    public static final Block SOULFIRE_STAIN = new MagmaBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.MAGMA_BLOCK).mapColor(MapColor.WARPED_STEM).requiresCorrectToolForDrops().lightLevel(state -> 3).randomTicks().strength(0.5f).isValidSpawn((state, world, pos, entityType) -> entityType.fireImmune()).hasPostProcess((state, world, pos) -> true).emissiveRendering((state, world, pos) -> true));
    public static final Block SOUL_LAMP = new SoulLampBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_LAMP).lightLevel(BlockRegistry.createLightLevelFromLitBlockState(15)).strength(0.3f).sound(SoundType.GLASS).isValidSpawn((state, world, pos, type) -> true));
    public static final Block CHUNGUS_MONOLITH = new ChungusMonolith(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_TILES).strength(3f, 3f).sound(SoundType.STONE).noOcclusion().requiresCorrectToolForDrops());
    public static final Block CHUNGUS_EMERALD_BLOCK = new Block(BlockBehaviour.Properties.of().mapColor(MapColor.EMERALD).instrument(NoteBlockInstrument.BIT).requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.METAL));

    public static BlockEntityType<CrimsonObsidianBlockEntity> CRIMSON_OBSIDIAN_BLOCK_ENTITY;

    public static void init() {
        registerBlock(CRIMSON_OBSIDIAN, "crimson_obsidian");
        registerBlock(INFUSED_BLACKSTONE, "infused_blackstone");
        registerBlock(CRACKED_INFUSED_BLACKSTONE, "cracked_infused_blackstone");
        registerBlock(MOONSTONE_ORE, "moonstone_ore");
        registerBlock(MOONSTONE_ORE_DEEPSLATE, "moonstone_ore_deepslate");
        registerBlock(MOONSTONE_BLOCK, "moonstone_block");
        registerBlock(ALTAR_BLOCK, "altar_block");
        registerBlock(WITHERED_DIRT, "withered_dirt");
        registerBlock(WITHERED_GRASS_BLOCK, "withered_grass_block");
        registerBlock(WITHERED_GRASS, "withered_grass");
        registerBlock(WITHERED_BERRY_BUSH, "withered_berry_bush");
        registerBlock(WITHERED_FERN, "withered_fern");
        registerBlock(HYDRANGEA, "hydrangea");
        registerBlock(WITHERED_TALL_GRASS, "withered_tall_grass");
        registerBlock(WITHERED_LARGE_FERN, "withered_large_fern");
        registerBlock(OLEANDER, "oleander");
        registerBlock(BLACKSTONE_PEDESTAL, "blackstone_pedestal");
        registerBlock(VERGLAS_ORE, "verglas_ore");
        registerBlock(VERGLAS_ORE_DEEPSLATE, "verglas_ore_deepslate");
        registerBlock(VERGLAS_BLOCK, "verglas_block");
        registerBlock(SOULFIRE_STAIN, "soulfire_stain");
        registerBlock(SOUL_LAMP, "soul_lamp");
        registerBlock(CHUNGUS_MONOLITH, "chungus_monolith");
        registerBlock(CHUNGUS_EMERALD_BLOCK, "chungus_emerald_block");

        CRIMSON_OBSIDIAN_BLOCK_ENTITY = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "crimson_obsidian_block_entity"),
                BlockEntityType.Builder.of(CrimsonObsidianBlockEntity::new, BlockRegistry.CRIMSON_OBSIDIAN).build(null)
        );
    }

    private static ToIntFunction<BlockState> createLightLevelFromLitBlockState(int litLevel) {
        return state -> state.getValue(BlockStateProperties.LIT) ? litLevel : 0;
    }

    public static <I extends Block> I registerBlockAlone(I block, String name) {
		return Registry.register(BuiltInRegistries.BLOCK, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, name), block);
	}

    public static <I extends Block> I registerBlock(I block, String name) {
        registerBlockItem(block, name);
        return Registry.register(BuiltInRegistries.BLOCK, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, name), block);
    }

    public static Item registerBlockItem(Block block, String name) {
        Item item = new BlockItem(block, new Item.Properties());
        SoulsWeaponry.ITEM_GROUP_LIST.add(item);
        return Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, name), item);
    }
}

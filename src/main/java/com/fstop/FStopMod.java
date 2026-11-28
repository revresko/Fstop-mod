package com.fstop;

import com.fstop.block.ApertureButtonBlock;
import com.fstop.block.ApertureConveyorBlock;
import com.fstop.block.ApertureDoorBlock;
import com.fstop.block.ApertureElevatorPanelBlock;
import com.fstop.block.ApertureElevatorRailingBlock;
import net.minecraft.core.BlockPos;
import java.util.function.Consumer;
import com.fstop.block.ApertureFieldBlock;
import com.fstop.block.AperturePuzzleBlock;
import com.fstop.block.LinkedPortalDoorBlock;
import com.fstop.entity.NpcAndroidEntity;
import com.fstop.entity.PropBuildingEntity;
import com.fstop.item.SimpleEntitySpawnItem;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import com.fstop.block.ApertureGateBlock;
import com.fstop.block.ApertureFloorButtonBlock;
import com.fstop.block.entity.ApertureLogicBlockEntity;
import com.fstop.block.AperturePedestalBlock;
import com.fstop.network.FStopNetworking;
import com.fstop.block.AperturePortalBlock;
import com.fstop.block.ApertureLeverBlock;
import com.fstop.block.ApertureMiniBulbBlock;
import com.fstop.block.AperturePropBlock;
import com.fstop.block.ApertureWallBlock;
import com.fstop.block.ApertureWireAnchorBlock;
import com.fstop.entity.ApertureMannequinEntity;
import com.fstop.item.ApertureMannequinItem;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import com.fstop.block.entity.AperturePedestalBlockEntity;
import com.fstop.block.entity.AperturePortalBlockEntity;
import com.fstop.config.FStopConfig;
import com.fstop.entity.ApertureCubeEntity;
import com.fstop.item.ApertureWrenchItem;
import com.fstop.item.CapturedPhotoItem;
import com.fstop.item.FStopCameraItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.fstop.item.ApertureCubeItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class FStopMod implements ModInitializer {
    public static final String MOD_ID = "fstop";

    public static final Block APERTURE_WHITE_PANEL = registerBlock("aperture_white_panel",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.METAL)));
    public static final Block APERTURE_YELLOW_WALL = registerBlock("aperture_yellow_wall",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD)));
    public static final Block APERTURE_DARK_WALL = registerBlock("aperture_dark_wall",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.METAL)));
    public static final Block APERTURE_MOSAIC_FLOOR = registerBlock("aperture_mosaic_floor",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.STONE)));
    public static final Block APERTURE_CEILING_LIGHT = registerBlock("aperture_ceiling_light",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(1.0f).lightLevel(s -> 15).sound(SoundType.GLASS)));
    public static final Block APERTURE_VENT = registerBlock("aperture_vent",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.METAL)));
    public static final Block APERTURE_ORANGE_WALL = registerBlock("aperture_orange_wall",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD)));
    public static Consumer<BlockPos> CLIENT_ELEVATOR_OPENER = pos -> {};
    public static void openElevatorGui(BlockPos pos) { CLIENT_ELEVATOR_OPENER.accept(pos); }

    public static final Block APERTURE_ELEVATOR_WALL = registerBlock("aperture_elevator_wall",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.METAL)));
    public static final Block APERTURE_ELEVATOR_PANEL = registerBlock("aperture_elevator_panel",
        new ApertureElevatorPanelBlock(BlockBehaviour.Properties.of().strength(2.0f).noOcclusion().sound(SoundType.METAL)));
    public static final Block APERTURE_ELEVATOR_RAILING = registerBlock("aperture_elevator_railing",
        new ApertureElevatorRailingBlock(BlockBehaviour.Properties.of().strength(1.5f).noOcclusion().sound(SoundType.METAL)));
    public static final Block APERTURE_ELEVATOR_GLASS = registerBlock("aperture_elevator_glass",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(1.5f).noOcclusion().sound(SoundType.GLASS)));
    public static final Block APERTURE_ELEVATOR_LIGHT = registerBlock("aperture_elevator_light",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(1.5f).lightLevel(s -> 15).sound(SoundType.GLASS)));
    public static final Block APERTURE_ELEVATOR_FLOOR = registerBlock("aperture_elevator_floor",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.METAL)));
    public static final Block APERTURE_HALL_PANEL = registerBlock("aperture_hall_panel",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.METAL)));
    public static final Block APERTURE_CHAMBER_TILE = registerBlock("aperture_chamber_tile",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.STONE)));
    public static final Block APERTURE_CATWALK_BLOCK = registerBlock("aperture_catwalk_block",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.METAL)));
    public static final Block APERTURE_OFFICE_CARPET = registerBlock("aperture_office_carpet",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(1.0f).sound(SoundType.WOOL)));

    public static final Block APERTURE_ORANGE_FIELD = registerBlock("aperture_orange_field",
        new ApertureFieldBlock(BlockBehaviour.Properties.of().strength(2.0f).lightLevel(s -> s.getValue(ApertureFieldBlock.ACTIVE) ? 10 : 0).noOcclusion().sound(SoundType.AMETHYST), 1));
    public static final Block APERTURE_RED_FIELD = registerBlock("aperture_red_field",
        new ApertureFieldBlock(BlockBehaviour.Properties.of().strength(2.0f).lightLevel(s -> s.getValue(ApertureFieldBlock.ACTIVE) ? 11 : 0).noOcclusion().sound(SoundType.AMETHYST), 2));
    public static final Block APERTURE_PURPLE_FIELD = registerBlock("aperture_purple_field",
        new ApertureFieldBlock(BlockBehaviour.Properties.of().strength(2.0f).lightLevel(s -> s.getValue(ApertureFieldBlock.ACTIVE) ? 10 : 0).noOcclusion().sound(SoundType.AMETHYST), 3));

    public static final Block PROP_AIR_VENT = registerBlock("prop_air_vent",
        new AperturePuzzleBlock(BlockBehaviour.Properties.of().strength(1.5f).noOcclusion().sound(SoundType.METAL), 0));
    public static final Block PROP_GEYSER = registerBlock("prop_geyser",
        new AperturePuzzleBlock(BlockBehaviour.Properties.of().strength(1.5f).noOcclusion().sound(SoundType.STONE), 1));
    public static final Block PROP_MOUSETRAP = registerBlock("prop_mousetrap",
        new AperturePuzzleBlock(BlockBehaviour.Properties.of().strength(1.5f).noOcclusion().sound(SoundType.METAL), 2));
    public static final Block PROP_MONOPOLE = registerBlock("prop_monopole",
        new AperturePuzzleBlock(BlockBehaviour.Properties.of().strength(2.0f).noOcclusion().sound(SoundType.METAL), 3));
    public static final Block PROP_SWAP = registerBlock("prop_swap",
        new AperturePuzzleBlock(BlockBehaviour.Properties.of().strength(1.5f).lightLevel(s -> 8).noOcclusion().sound(SoundType.AMETHYST), 4));
    public static final Block PROP_REFLECT = registerBlock("prop_reflect",
        new AperturePuzzleBlock(BlockBehaviour.Properties.of().strength(1.5f).lightLevel(s -> 8).noOcclusion().sound(SoundType.AMETHYST), 5));
    public static final Block PROP_LINKED_PORTAL_DOOR = registerBlock("prop_linked_portal_door",
        new LinkedPortalDoorBlock(BlockBehaviour.Properties.of().strength(2.0f).lightLevel(s -> 8).noOcclusion().sound(SoundType.METAL)));
    public static final Block APERTURE_CONVEYOR = registerBlock("aperture_conveyor",
        new ApertureConveyorBlock(BlockBehaviour.Properties.of().strength(2.0f).noOcclusion().sound(SoundType.METAL), false));
    public static final Block APERTURE_CONVEYOR_RAMP = registerBlock("aperture_conveyor_ramp",
        new ApertureConveyorBlock(BlockBehaviour.Properties.of().strength(2.0f).noOcclusion().sound(SoundType.METAL), true));
    public static final Block APERTURE_WHITE_TABLE = registerBlock("aperture_white_table",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(1.5f).noOcclusion().sound(SoundType.METAL)));
    public static final Block APERTURE_RETRO_TABLE = registerBlock("aperture_retro_table",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(1.5f).noOcclusion().sound(SoundType.WOOD)));
    public static final Block APERTURE_WHITE_SLAB = registerBlock("aperture_white_slab", new SlabBlock(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.STONE)));
    public static final Block APERTURE_YELLOW_SLAB = registerBlock("aperture_yellow_slab", new SlabBlock(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD)));
    public static final Block APERTURE_DARK_SLAB = registerBlock("aperture_dark_slab", new SlabBlock(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.METAL)));
    public static final Block APERTURE_ORANGE_SLAB = registerBlock("aperture_orange_slab", new SlabBlock(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD)));
    public static final Block APERTURE_WHITE_STAIRS = registerBlock("aperture_white_stairs", new StairBlock(APERTURE_YELLOW_WALL.defaultBlockState(), BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.STONE)));
    public static final Block APERTURE_YELLOW_STAIRS = registerBlock("aperture_yellow_stairs", new StairBlock(APERTURE_YELLOW_WALL.defaultBlockState(), BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD)));
    public static final Block APERTURE_DARK_STAIRS = registerBlock("aperture_dark_stairs", new StairBlock(APERTURE_DARK_WALL.defaultBlockState(), BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.METAL)));
    public static final Block APERTURE_ORANGE_STAIRS = registerBlock("aperture_orange_stairs", new StairBlock(APERTURE_ORANGE_WALL.defaultBlockState(), BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD)));

    public static final Block APERTURE_WIRE_ANCHOR = registerBlock("aperture_wire_anchor",
        new ApertureWireAnchorBlock(BlockBehaviour.Properties.of().strength(1.0f).noOcclusion().sound(SoundType.METAL)));
    public static final Block APERTURE_MINI_BULB = registerBlock("aperture_mini_bulb",
        new ApertureMiniBulbBlock(BlockBehaviour.Properties.of().strength(0.5f).lightLevel(s -> 12).noOcclusion().sound(SoundType.GLASS)));
    public static final Block APERTURE_LEVER = registerBlock("aperture_lever",
        new ApertureLeverBlock(BlockBehaviour.Properties.of().strength(1.5f).noOcclusion().sound(SoundType.METAL)));

    public static final Block APERTURE_COMPUTER = registerBlock("aperture_computer",
        new AperturePropBlock(BlockBehaviour.Properties.of().strength(1.0f).lightLevel(s -> s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED) ? 7 : 0).noOcclusion().sound(SoundType.METAL), Block.box(2, 0, 2, 14, 10.5, 14), 0));
    public static final Block APERTURE_MUG = registerBlock("aperture_mug",
        new AperturePropBlock(BlockBehaviour.Properties.of().strength(0.5f).noOcclusion().sound(SoundType.GLASS), Block.box(6, 0, 6, 11, 4.5, 10), 1));
    public static final Block APERTURE_NOTEPAD = registerBlock("aperture_notepad",
        new AperturePropBlock(BlockBehaviour.Properties.of().strength(0.3f).noOcclusion().sound(SoundType.WOOD), Block.box(4, 0, 3, 13, 1.0, 13), 2));
    public static final Block APERTURE_BUTTON = registerBlock("aperture_button",
        new ApertureButtonBlock(BlockBehaviour.Properties.of().strength(1.5f).noOcclusion().sound(SoundType.METAL)));
    public static final Block APERTURE_FLOOR_BUTTON = registerBlock("aperture_floor_button",
        new ApertureFloorButtonBlock(BlockBehaviour.Properties.of().strength(1.5f).noOcclusion().sound(SoundType.METAL)));
    public static final Block APERTURE_AUTO_DOOR = registerBlock("aperture_auto_door",
        new ApertureGateBlock(BlockBehaviour.Properties.of().strength(2.5f).noOcclusion().sound(SoundType.METAL)));
    public static final Block APERTURE_MANUAL_DOOR = registerBlock("aperture_manual_door",
        new ApertureDoorBlock(BlockBehaviour.Properties.of().strength(2.0f).noOcclusion().sound(SoundType.WOOD), false));

    public static final Block APERTURE_PEDESTAL = registerBlock("aperture_pedestal",
        new AperturePedestalBlock(BlockBehaviour.Properties.of().strength(2.5f).lightLevel(s -> 11).noOcclusion().sound(SoundType.METAL)));

    public static final Block BLUE_PORTAL = Registry.register(
        BuiltInRegistries.BLOCK,
        new ResourceLocation(MOD_ID, "blue_portal"),
        new AperturePortalBlock(BlockBehaviour.Properties.of().strength(0.5f).lightLevel(s -> 13).noCollission().noOcclusion().sound(SoundType.AMETHYST), true)
    );
    public static final Block ORANGE_PORTAL = Registry.register(
        BuiltInRegistries.BLOCK,
        new ResourceLocation(MOD_ID, "orange_portal"),
        new AperturePortalBlock(BlockBehaviour.Properties.of().strength(0.5f).lightLevel(s -> 13).noCollission().noOcclusion().sound(SoundType.AMETHYST), false)
    );

    public static final EntityType<ApertureCubeEntity> APERTURE_CUBE_ENTITY = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        new ResourceLocation(MOD_ID, "aperture_cube"),
        FabricEntityTypeBuilder.create(MobCategory.MISC, ApertureCubeEntity::new)
            .dimensions(EntityDimensions.scalable(0.95f, 0.95f))
            .trackRangeBlocks(64)
            .build()
    );

    public static final BlockEntityType<AperturePortalBlockEntity> PORTAL_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        new ResourceLocation(MOD_ID, "portal_be"),
        FabricBlockEntityTypeBuilder.create(AperturePortalBlockEntity::new, BLUE_PORTAL, ORANGE_PORTAL).build()
    );

    public static final BlockEntityType<ApertureLogicBlockEntity> LOGIC_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        new ResourceLocation(MOD_ID, "logic_be"),
        FabricBlockEntityTypeBuilder.create(ApertureLogicBlockEntity::new, APERTURE_BUTTON, APERTURE_FLOOR_BUTTON, APERTURE_AUTO_DOOR, APERTURE_MANUAL_DOOR, APERTURE_LEVER, APERTURE_WIRE_ANCHOR, APERTURE_ELEVATOR_PANEL, APERTURE_ORANGE_FIELD, APERTURE_RED_FIELD, APERTURE_PURPLE_FIELD).build()
    );

    public static final BlockEntityType<AperturePedestalBlockEntity> PEDESTAL_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        new ResourceLocation(MOD_ID, "pedestal_be"),
        FabricBlockEntityTypeBuilder.create(AperturePedestalBlockEntity::new, APERTURE_PEDESTAL).build()
    );

    public static final Item BLUE_PORTAL_ITEM = Registry.register(
        BuiltInRegistries.ITEM,
        new ResourceLocation(MOD_ID, "blue_portal"),
        new BlockItem(BLUE_PORTAL, new FabricItemSettings().stacksTo(1))
    );
    public static final Item ORANGE_PORTAL_ITEM = Registry.register(
        BuiltInRegistries.ITEM,
        new ResourceLocation(MOD_ID, "orange_portal"),
        new BlockItem(ORANGE_PORTAL, new FabricItemSettings().stacksTo(1))
    );

    public static final Item FSTOP_CAMERA = Registry.register(
        BuiltInRegistries.ITEM,
        new ResourceLocation(MOD_ID, "fstop_camera"),
        new FStopCameraItem(new FabricItemSettings().stacksTo(1))
    );
    public static final Item APERTURE_FILM = Registry.register(
        BuiltInRegistries.ITEM,
        new ResourceLocation(MOD_ID, "aperture_film"),
        new Item(new FabricItemSettings().stacksTo(16))
    );
    public static final Item CAPTURED_PHOTO = Registry.register(
        BuiltInRegistries.ITEM,
        new ResourceLocation(MOD_ID, "captured_photo"),
        new CapturedPhotoItem(new FabricItemSettings().stacksTo(1))
    );
    public static final Item APERTURE_WRENCH = Registry.register(
        BuiltInRegistries.ITEM,
        new ResourceLocation(MOD_ID, "aperture_wrench"),
        new ApertureWrenchItem(new FabricItemSettings().stacksTo(1))
    );
    public static final EntityType<ApertureMannequinEntity> APERTURE_MANNEQUIN_ENTITY = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        new ResourceLocation(MOD_ID, "aperture_mannequin"),
        FabricEntityTypeBuilder.create(MobCategory.MISC, ApertureMannequinEntity::new)
            .dimensions(EntityDimensions.scalable(0.6f, 1.95f))
            .trackRangeBlocks(64)
            .build()
    );

    public static final Item APERTURE_MANNEQUIN_ITEM = Registry.register(
        BuiltInRegistries.ITEM,
        new ResourceLocation(MOD_ID, "aperture_mannequin"),
        new ApertureMannequinItem(new FabricItemSettings().stacksTo(16))
    );

    public static final EntityType<PropBuildingEntity> PROP_BUILDING_ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation(MOD_ID, "prop_building"), FabricEntityTypeBuilder.create(MobCategory.MISC, PropBuildingEntity::new).dimensions(EntityDimensions.scalable(1.35f, 1.85f)).trackRangeBlocks(64).build());
    public static final EntityType<NpcAndroidEntity> NPC_ANDROID_ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation(MOD_ID, "npc_android"), FabricEntityTypeBuilder.create(MobCategory.CREATURE, NpcAndroidEntity::new).dimensions(EntityDimensions.scalable(0.6f, 1.95f)).trackRangeBlocks(64).build());
    public static final Item PROP_BUILDING_ITEM = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "prop_building"), new SimpleEntitySpawnItem(new FabricItemSettings().stacksTo(16), () -> PROP_BUILDING_ENTITY));
    public static final Item NPC_ANDROID_ITEM = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "npc_android"), new SimpleEntitySpawnItem(new FabricItemSettings().stacksTo(16), () -> NPC_ANDROID_ENTITY));
    public static final Item APERTURE_COMPANION_CUBE_ITEM = Registry.register(
        BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "aperture_companion_cube"),
        new ApertureCubeItem(new FabricItemSettings().stacksTo(16), 1)
    );
    public static final Item APERTURE_RETRO_CUBE_ITEM = Registry.register(
        BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "aperture_retro_cube"),
        new ApertureCubeItem(new FabricItemSettings().stacksTo(16), 2)
    );
    public static final Item APERTURE_CUBE_ITEM = Registry.register(
        BuiltInRegistries.ITEM,
        new ResourceLocation(MOD_ID, "aperture_cube"),
        new ApertureCubeItem(new FabricItemSettings().stacksTo(16))
    );

    // Модули улучшений камеры
    public static final Item UPGRADE_SCALE = Registry.register(
        BuiltInRegistries.ITEM,
        new ResourceLocation(MOD_ID, "upgrade_scale"),
        new Item(new FabricItemSettings().stacksTo(1))
    );
    public static final Item UPGRADE_RANGE_1 = Registry.register(
        BuiltInRegistries.ITEM,
        new ResourceLocation(MOD_ID, "upgrade_range_1"),
        new Item(new FabricItemSettings().stacksTo(1))
    );
    public static final Item UPGRADE_RANGE_2 = Registry.register(
        BuiltInRegistries.ITEM,
        new ResourceLocation(MOD_ID, "upgrade_range_2"),
        new Item(new FabricItemSettings().stacksTo(1))
    );
    public static final Item UPGRADE_RANGE_3 = Registry.register(
        BuiltInRegistries.ITEM,
        new ResourceLocation(MOD_ID, "upgrade_range_3"),
        new Item(new FabricItemSettings().stacksTo(1))
    );
    public static final Item UPGRADE_WIDE = Registry.register(
        BuiltInRegistries.ITEM,
        new ResourceLocation(MOD_ID, "upgrade_wide"),
        new Item(new FabricItemSettings().stacksTo(1))
    );

    private static Block registerBlock(String name, Block block) {
        ResourceLocation id = new ResourceLocation(MOD_ID, name);
        Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new FabricItemSettings()));
        return Registry.register(BuiltInRegistries.BLOCK, id, block);
    }

    public static final CreativeModeTab FSTOP_STORY_TAB = Registry.register(
        BuiltInRegistries.CREATIVE_MODE_TAB,
        new ResourceLocation(MOD_ID, "fstop_story"),
        FabricItemGroup.builder()
            .icon(() -> new ItemStack(FSTOP_CAMERA))
            .title(Component.translatable("itemGroup.fstop.fstop_story"))
            .displayItems((p, e) -> {
                e.accept(FSTOP_CAMERA); e.accept(APERTURE_FILM); e.accept(APERTURE_WRENCH); e.accept(CAPTURED_PHOTO); e.accept(APERTURE_PEDESTAL);
                e.accept(UPGRADE_SCALE); e.accept(UPGRADE_RANGE_1); e.accept(UPGRADE_RANGE_2); e.accept(UPGRADE_RANGE_3); e.accept(UPGRADE_WIDE);
                e.accept(APERTURE_CUBE_ITEM); e.accept(APERTURE_COMPANION_CUBE_ITEM); e.accept(APERTURE_RETRO_CUBE_ITEM); e.accept(APERTURE_MANNEQUIN_ITEM);
                e.accept(APERTURE_COMPUTER); e.accept(APERTURE_MUG); e.accept(APERTURE_NOTEPAD); e.accept(APERTURE_MINI_BULB);
            })
            .build()
    );

    public static final CreativeModeTab FSTOP_PUZZLE_TAB = Registry.register(
        BuiltInRegistries.CREATIVE_MODE_TAB,
        new ResourceLocation(MOD_ID, "fstop_puzzles"),
        FabricItemGroup.builder()
            .icon(() -> new ItemStack(APERTURE_FLOOR_BUTTON))
            .title(Component.translatable("itemGroup.fstop.fstop_puzzles"))
            .displayItems((p, e) -> {
                e.accept(APERTURE_FLOOR_BUTTON); e.accept(APERTURE_BUTTON); e.accept(APERTURE_LEVER); e.accept(APERTURE_WIRE_ANCHOR);
                e.accept(APERTURE_AUTO_DOOR); e.accept(APERTURE_MANUAL_DOOR); e.accept(APERTURE_ELEVATOR_PANEL);
                e.accept(APERTURE_ORANGE_FIELD); e.accept(APERTURE_RED_FIELD); e.accept(APERTURE_PURPLE_FIELD);
                e.accept(BLUE_PORTAL_ITEM); e.accept(ORANGE_PORTAL_ITEM);
                e.accept(PROP_AIR_VENT); e.accept(PROP_GEYSER); e.accept(PROP_MOUSETRAP); e.accept(PROP_MONOPOLE);
                e.accept(PROP_SWAP); e.accept(PROP_REFLECT); e.accept(PROP_BUILDING_ITEM); e.accept(NPC_ANDROID_ITEM); e.accept(PROP_LINKED_PORTAL_DOOR); e.accept(APERTURE_CONVEYOR); e.accept(APERTURE_CONVEYOR_RAMP);
            })
            .build()
    );

    public static final CreativeModeTab FSTOP_BLOCKS_TAB = Registry.register(
        BuiltInRegistries.CREATIVE_MODE_TAB,
        new ResourceLocation(MOD_ID, "fstop_blocks"),
        FabricItemGroup.builder()
            .icon(() -> new ItemStack(APERTURE_WHITE_PANEL))
            .title(Component.translatable("itemGroup.fstop.fstop_blocks"))
            .displayItems((p, e) -> {
                e.accept(APERTURE_WHITE_PANEL); e.accept(APERTURE_YELLOW_WALL); e.accept(APERTURE_DARK_WALL); e.accept(APERTURE_ORANGE_WALL);
                e.accept(APERTURE_MOSAIC_FLOOR); e.accept(APERTURE_CEILING_LIGHT); e.accept(APERTURE_VENT); e.accept(APERTURE_HALL_PANEL);
                e.accept(APERTURE_CHAMBER_TILE); e.accept(APERTURE_CATWALK_BLOCK); e.accept(APERTURE_OFFICE_CARPET);
                e.accept(APERTURE_ELEVATOR_WALL); e.accept(APERTURE_ELEVATOR_FLOOR); e.accept(APERTURE_ELEVATOR_GLASS); e.accept(APERTURE_ELEVATOR_LIGHT); e.accept(APERTURE_ELEVATOR_RAILING);
                e.accept(APERTURE_WHITE_TABLE); e.accept(APERTURE_RETRO_TABLE);
                e.accept(APERTURE_WHITE_SLAB); e.accept(APERTURE_YELLOW_SLAB); e.accept(APERTURE_DARK_SLAB); e.accept(APERTURE_ORANGE_SLAB);
                e.accept(APERTURE_WHITE_STAIRS); e.accept(APERTURE_YELLOW_STAIRS); e.accept(APERTURE_DARK_STAIRS); e.accept(APERTURE_ORANGE_STAIRS);
            })
            .build()
    );

    public void onInitialize() {
        FStopConfig.load();
        FabricDefaultAttributeRegistry.register(APERTURE_MANNEQUIN_ENTITY, ApertureMannequinEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(NPC_ANDROID_ENTITY, NpcAndroidEntity.createAttributes());
        FStopNetworking.registerServer();
    }
}

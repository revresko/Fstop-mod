package com.fstop;

import com.fstop.block.ApertureButtonBlock;
import com.fstop.block.ApertureDoorBlock;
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
    public static final Block APERTURE_ELEVATOR_WALL = registerBlock("aperture_elevator_wall",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.METAL)));
    public static final Block APERTURE_HALL_PANEL = registerBlock("aperture_hall_panel",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.METAL)));
    public static final Block APERTURE_CHAMBER_TILE = registerBlock("aperture_chamber_tile",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.STONE)));
    public static final Block APERTURE_CATWALK_BLOCK = registerBlock("aperture_catwalk_block",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.METAL)));
    public static final Block APERTURE_OFFICE_CARPET = registerBlock("aperture_office_carpet",
        new ApertureWallBlock(BlockBehaviour.Properties.of().strength(1.0f).sound(SoundType.WOOL)));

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
        FabricBlockEntityTypeBuilder.create(ApertureLogicBlockEntity::new, APERTURE_BUTTON, APERTURE_FLOOR_BUTTON, APERTURE_AUTO_DOOR, APERTURE_MANUAL_DOOR, APERTURE_LEVER, APERTURE_WIRE_ANCHOR).build()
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

    public static final CreativeModeTab FSTOP_TAB = Registry.register(
        BuiltInRegistries.CREATIVE_MODE_TAB,
        new ResourceLocation(MOD_ID, "fstop_tab"),
        FabricItemGroup.builder()
            .title(Component.literal("F-Stop: Aperture Science"))
            .icon(() -> new ItemStack(FSTOP_CAMERA))
            .displayItems((params, entries) -> {
                entries.accept(FSTOP_CAMERA);
                entries.accept(APERTURE_FILM);
                entries.accept(CAPTURED_PHOTO);
                entries.accept(APERTURE_WRENCH);
                entries.accept(APERTURE_PEDESTAL);
                entries.accept(APERTURE_BUTTON);
                entries.accept(APERTURE_FLOOR_BUTTON);
                entries.accept(APERTURE_AUTO_DOOR);
                entries.accept(APERTURE_MANUAL_DOOR);
                entries.accept(UPGRADE_SCALE);
                entries.accept(UPGRADE_RANGE_1);
                entries.accept(UPGRADE_RANGE_2);
                entries.accept(UPGRADE_RANGE_3);
                entries.accept(UPGRADE_WIDE);
                entries.accept(APERTURE_CUBE_ITEM);
                entries.accept(APERTURE_MANNEQUIN_ITEM);
                entries.accept(APERTURE_WIRE_ANCHOR);
                entries.accept(APERTURE_LEVER);
                entries.accept(APERTURE_MINI_BULB);
                entries.accept(APERTURE_COMPUTER);
                entries.accept(APERTURE_MUG);
                entries.accept(APERTURE_NOTEPAD);
                entries.accept(BLUE_PORTAL_ITEM);
                entries.accept(ORANGE_PORTAL_ITEM);
                entries.accept(APERTURE_WHITE_PANEL);
                entries.accept(APERTURE_YELLOW_WALL);
                entries.accept(APERTURE_DARK_WALL);
                entries.accept(APERTURE_MOSAIC_FLOOR);
                entries.accept(APERTURE_CEILING_LIGHT);
                entries.accept(APERTURE_VENT);
                entries.accept(APERTURE_ORANGE_WALL);
                entries.accept(APERTURE_ELEVATOR_WALL);
                entries.accept(APERTURE_HALL_PANEL);
                entries.accept(APERTURE_CHAMBER_TILE);
                entries.accept(APERTURE_CATWALK_BLOCK);
                entries.accept(APERTURE_OFFICE_CARPET);
            })
            .build()
    );

    public void onInitialize() {
        FStopConfig.load();
        FabricDefaultAttributeRegistry.register(APERTURE_MANNEQUIN_ENTITY, ApertureMannequinEntity.createAttributes());
        FStopNetworking.registerServer();
    }
}

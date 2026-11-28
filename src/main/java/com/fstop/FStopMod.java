package com.fstop;
import com.fstop.block.AperturePortalBlock;
import com.fstop.block.entity.AperturePortalBlockEntity;
import com.fstop.item.ApertureWrenchItem;
import com.fstop.item.CapturedPhotoItem;
import com.fstop.item.FStopCameraItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
public class FStopMod implements ModInitializer {
public static final String MOD_ID = "fstop";
public static final Block APERTURE_WHITE_PANEL = Registry.register(
BuiltInRegistries.BLOCK,
new ResourceLocation(MOD_ID, "aperture_white_panel"),
new Block(BlockBehaviour.Properties.of().strength(1.5f).sound(SoundType.METAL))
);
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
public static final BlockEntityType PORTAL_BLOCK_ENTITY = Registry.register(
BuiltInRegistries.BLOCK_ENTITY_TYPE,
new ResourceLocation(MOD_ID, "portal_be"),
FabricBlockEntityTypeBuilder.create(AperturePortalBlockEntity::new, BLUE_PORTAL, ORANGE_PORTAL).build()
);
public static final Item APERTURE_WHITE_PANEL_ITEM = Registry.register(
BuiltInRegistries.ITEM,
new ResourceLocation(MOD_ID, "aperture_white_panel"),
new BlockItem(APERTURE_WHITE_PANEL, new FabricItemSettings())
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
public void onInitialize() {
ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
entries.accept(FSTOP_CAMERA);
entries.accept(APERTURE_FILM);
entries.accept(CAPTURED_PHOTO);
entries.accept(APERTURE_WRENCH);
entries.accept(APERTURE_WHITE_PANEL_ITEM);
entries.accept(BLUE_PORTAL_ITEM);
entries.accept(ORANGE_PORTAL_ITEM);
});
}
}

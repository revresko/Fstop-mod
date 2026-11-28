package com.fstop.item;
import com.fstop.FStopMod;
import com.fstop.block.AperturePortalBlock;
import com.fstop.config.FStopConfig;
import com.fstop.entity.ApertureCubeEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;
public class CapturedPhotoItem extends Item {
public CapturedPhotoItem(Properties properties) {
super(properties);
}
public static Block getCapturedBlock(ItemStack stack) {
CompoundTag nbt = stack.getTag();
if (nbt != null && nbt.contains("CapturedBlock")) {
ResourceLocation id = new ResourceLocation(nbt.getString("CapturedBlock"));
return BuiltInRegistries.BLOCK.get(id);
}
return Blocks.AIR;
}
public static EntityType getCapturedEntityType(ItemStack stack) {
CompoundTag nbt = stack.getTag();
if (nbt != null && nbt.contains("CapturedEntity")) {
ResourceLocation id = new ResourceLocation(nbt.getString("CapturedEntity"));
if (BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
return BuiltInRegistries.ENTITY_TYPE.get(id);
}
}
return null;
}
public static boolean isMultiBlock(ItemStack stack) {
CompoundTag nbt = stack.getTag();
return nbt != null && nbt.contains("MultiBlocks");
}
public static float getPreviewScale(ItemStack stack) {
CompoundTag nbt = stack.getTag();
if (nbt != null) {
float base = 1.0f;
if (nbt.contains("EntityData") && nbt.getCompound("EntityData").contains("CubeScale")) {
base = nbt.getCompound("EntityData").getFloat("CubeScale");
}
float factor = nbt.contains("FStopScaleFactor") ? nbt.getFloat("FStopScaleFactor") : 1.0f;
return Math.max(0.5f, Math.min(2.5f, base * factor));
}
return 1.0f;
}
public InteractionResult useOn(UseOnContext context) {
Level level = context.getLevel();
Player player = context.getPlayer();
if (player == null) return InteractionResult.PASS;
ItemStack stack = context.getItemInHand();
Direction clickedFace = context.getClickedFace();
BlockPos clickedPos = context.getClickedPos();
BlockPos placePos = clickedPos.relative(clickedFace);
if (!level.getBlockState(placePos).canBeReplaced()) {
return InteractionResult.FAIL;
}
EntityType entityType = getCapturedEntityType(stack);
if (entityType != null) {
if (!level.isClientSide) {
Entity entity = entityType.create(level);
if (entity != null) {
CompoundTag nbt = stack.getTag();
if (nbt != null && nbt.contains("EntityData")) {
entity.load(nbt.getCompound("EntityData"));
}
if (entity instanceof ApertureCubeEntity cube && nbt != null && nbt.contains("FStopScaleFactor")) {
cube.setCubeScale(cube.getCubeScale() * nbt.getFloat("FStopScaleFactor"));
}
entity.moveTo(placePos.getX() + 0.5, placePos.getY(), placePos.getZ() + 0.5, player.getYRot(), 0);
level.addFreshEntity(entity);
if (!player.getAbilities().instabuild) {
stack.shrink(1);
}
level.playSound(null, placePos, SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 0.8f, 1.4f);
player.displayClientMessage(Component.literal("§b[F-Stop] Объект проявлен: ").append(entity.getDisplayName()), true);
}
}
return InteractionResult.SUCCESS;
}
Block block = getCapturedBlock(stack);
if (block == Blocks.AIR) {
if (!level.isClientSide) {
player.displayClientMessage(Component.literal("§7[F-Stop] Снимок засвечен (пустой)"), true);
}
return InteractionResult.FAIL;
}
if (block instanceof AperturePortalBlock) {
if (clickedFace.getAxis().isVertical()) {
if (!level.isClientSide) {
player.displayClientMessage(Component.literal("§c[F-Stop] Портал можно ставить только на боковую грань стены!"), true);
level.playSound(null, clickedPos, SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.8f, 1.2f);
}
return InteractionResult.FAIL;
}
if (!AperturePortalBlock.canPlacePortal(level, placePos, clickedFace)) {
if (!level.isClientSide) {
String msg = FStopConfig.INSTANCE.portalsRequireWhitePanels
? "§c[F-Stop] Нужна сплошная стена 2x3 из Белых портальных панелей!"
: "§c[F-Stop] Недостаточно места 2x3 для портала!";
player.displayClientMessage(Component.literal(msg), true);
level.playSound(null, clickedPos, SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.8f, 1.2f);
}
return InteractionResult.FAIL;
}
if (!level.isClientSide) {
int savedLink = 0;
CompoundTag nbt = stack.getTag();
if (nbt != null && nbt.contains("PortalLinkId")) {
savedLink = nbt.getInt("PortalLinkId");
}
AperturePortalBlock.placePortalStructure(level, placePos, clickedFace, block, savedLink);
if (!player.getAbilities().instabuild) {
stack.shrink(1);
}
level.playSound(null, placePos, SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 0.8f, 1.4f);
player.displayClientMessage(Component.literal("§b[F-Stop] Портал 2x3 проявлен!"), true);
}
return InteractionResult.SUCCESS;
}
if (!level.isClientSide) {
CompoundTag nbt = stack.getTag();
if (nbt != null && nbt.contains("MultiBlocks")) {
ListTag list = nbt.getList("MultiBlocks", Tag.TAG_COMPOUND);
for (int i = 0; i != list.size(); i = i + 1) {
CompoundTag entry = list.getCompound(i);
BlockPos targetPos = placePos.offset(entry.getInt("dx"), entry.getInt("dy") + 1, entry.getInt("dz"));
if (level.getBlockState(targetPos).canBeReplaced()) {
BlockState st = NbtUtils.readBlockState(level.holderLookup(Registries.BLOCK), entry.getCompound("State"));
level.setBlockAndUpdate(targetPos, st);
}
}
} else {
BlockState stateToPlace = block.defaultBlockState();
if (nbt != null && nbt.contains("CapturedState")) {
stateToPlace = NbtUtils.readBlockState(level.holderLookup(Registries.BLOCK), nbt.getCompound("CapturedState"));
}
level.setBlockAndUpdate(placePos, stateToPlace);
}
if (!player.getAbilities().instabuild) {
stack.shrink(1);
}
level.playSound(null, placePos, SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 0.8f, 1.4f);
player.displayClientMessage(Component.literal("§b[F-Stop] Проявлено в мир: ").append(block.getName()), true);
}
return InteractionResult.SUCCESS;
}
public Component getName(ItemStack stack) {
EntityType entityType = getCapturedEntityType(stack);
if (entityType != null) {
return Component.translatable("item.fstop.captured_photo")
.append(Component.literal(" [").withStyle(ChatFormatting.GRAY))
.append(entityType.getDescription().copy().withStyle(ChatFormatting.LIGHT_PURPLE))
.append(Component.literal("]").withStyle(ChatFormatting.GRAY));
}
Block block = getCapturedBlock(stack);
if (block != Blocks.AIR) {
String suffix = isMultiBlock(stack) ? " 3x3x3]" : "]";
return Component.translatable("item.fstop.captured_photo")
.append(Component.literal(" [").withStyle(ChatFormatting.GRAY))
.append(block.getName().copy().withStyle(ChatFormatting.AQUA))
.append(Component.literal(suffix).withStyle(ChatFormatting.GRAY));
}
return super.getName(stack);
}
public void appendHoverText(ItemStack stack, Level level, List tooltip, TooltipFlag flag) {
EntityType entityType = getCapturedEntityType(stack);
if (entityType != null) {
tooltip.add(Component.literal("Объект на кадре: ").withStyle(ChatFormatting.GRAY)
.append(entityType.getDescription().copy().withStyle(ChatFormatting.LIGHT_PURPLE)));
CompoundTag nbt = stack.getTag();
if (nbt != null && nbt.getBoolean("CanScale")) {
float factor = nbt.contains("FStopScaleFactor") ? nbt.getFloat("FStopScaleFactor") : 1.0f;
tooltip.add(Component.literal("Масштаб: x" + factor + " (Shift + Колёсико мыши)").withStyle(ChatFormatting.GREEN));
}
return;
}
Block block = getCapturedBlock(stack);
if (block != Blocks.AIR) {
tooltip.add(Component.literal("Объект на кадре: ").withStyle(ChatFormatting.GRAY)
.append(block.getName().copy().withStyle(ChatFormatting.GOLD)));
if (isMultiBlock(stack)) {
tooltip.add(Component.literal("Широкий кадр 3x3x3").withStyle(ChatFormatting.AQUA));
}
}
}
}

package com.fstop.entity;

import com.fstop.FStopMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.Arrays;
public class ApertureMannequinEntity extends LivingEntity {
private static final EntityDataAccessor POSE_ID = SynchedEntityData.defineId(ApertureMannequinEntity.class, EntityDataSerializers.INT);
private final ItemStack[] armor = new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
private final ItemStack[] hands = new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY};
public ApertureMannequinEntity(EntityType type, Level level) {
super(type, level);
}
public static AttributeSupplier.Builder createAttributes() {
return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0);
}
protected void defineSynchedData() {
super.defineSynchedData();
this.entityData.define(POSE_ID, 0);
}
public int getMannequinPose() {
return (Integer) this.entityData.get(POSE_ID);
}
public void cyclePose(Player player) {
int next = (getMannequinPose() + 1) % 8;
this.entityData.set(POSE_ID, next);
String[] names = {"Смирно", "Приветствие", "Указатель вперёд", "Тестовый бег", "Мыслитель", "Победа", "Защита", "Осмотр пола"};
player.displayClientMessage(Component.literal("§b[Манекен] Поза изменена: §f" + names[next]), true);
}
public Iterable getArmorSlots() {
return Arrays.asList(armor);
}
public ItemStack getItemBySlot(EquipmentSlot slot) {
if (slot.getType() == EquipmentSlot.Type.ARMOR) return armor[slot.getIndex()];
if (slot.getType() == EquipmentSlot.Type.HAND) return hands[slot.getIndex()];
return ItemStack.EMPTY;
}
public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
if (slot.getType() == EquipmentSlot.Type.ARMOR) armor[slot.getIndex()] = stack;
if (slot.getType() == EquipmentSlot.Type.HAND) hands[slot.getIndex()] = stack;
}
public HumanoidArm getMainArm() {
return HumanoidArm.RIGHT;
}
public boolean isPushable() {
return false;
}
public InteractionResult interact(Player player, InteractionHand hand) {
if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
ItemStack held = player.getItemInHand(hand);
if (held.is(FStopMod.FSTOP_CAMERA)) return InteractionResult.PASS;
// Мультитул: смена позы манекена
if (held.is(FStopMod.APERTURE_WRENCH)) {
if (!this.level().isClientSide) {
cyclePose(player);
this.playSound(SoundEvents.WOOD_HIT, 0.8f, 1.2f);
}
return InteractionResult.SUCCESS;
}
// Надеваем броню или блок-шлем на манекен
if (!held.isEmpty()) {
EquipmentSlot targetSlot = null;
if (held.getItem() instanceof ArmorItem armorItem) {
targetSlot = armorItem.getEquipmentSlot();
} else if (held.getItem() instanceof BlockItem) {
targetSlot = EquipmentSlot.HEAD;
}
if (targetSlot != null) {
if (!this.level().isClientSide) {
ItemStack prev = getItemBySlot(targetSlot);
ItemStack toEquip = held.copy();
toEquip.setCount(1);
setItemSlot(targetSlot, toEquip);
if (!player.getAbilities().instabuild) {
held.shrink(1);
}
if (!prev.isEmpty()) {
if (!player.getInventory().add(prev)) player.drop(prev, false);
}
this.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 0.8f, 1.1f);
}
return InteractionResult.SUCCESS;
}
} else {
// Пустая рука — снимаем надетое снаряжение
if (!this.level().isClientSide) {
for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
ItemStack eq = getItemBySlot(slot);
if (!eq.isEmpty()) {
setItemSlot(slot, ItemStack.EMPTY);
if (!player.getInventory().add(eq)) player.drop(eq, false);
this.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 0.8f, 0.9f);
return InteractionResult.SUCCESS;
}
}
}
}
return InteractionResult.PASS;
}
public boolean hurt(DamageSource source, float amount) {
if (!this.level().isClientSide && source.getEntity() instanceof Player p) {
for (ItemStack s : armor) {
if (!s.isEmpty()) this.spawnAtLocation(s);
}
if (!p.isCreative()) {
this.spawnAtLocation(new ItemStack(FStopMod.APERTURE_MANNEQUIN_ITEM));
}
this.playSound(SoundEvents.WOOD_BREAK, 0.8f, 1.0f);
this.discard();
return true;
}
return false;
}
public void addAdditionalSaveData(CompoundTag tag) {
super.addAdditionalSaveData(tag);
tag.putInt("PoseId", getMannequinPose());
for (int i = 0; i != 4; i = i + 1) {
if (!armor[i].isEmpty()) tag.put("Armor" + i, armor[i].save(new CompoundTag()));
}
}
public void readAdditionalSaveData(CompoundTag tag) {
super.readAdditionalSaveData(tag);
if (tag.contains("PoseId")) this.entityData.set(POSE_ID, tag.getInt("PoseId"));
for (int i = 0; i != 4; i = i + 1) {
if (tag.contains("Armor" + i)) armor[i] = ItemStack.of(tag.getCompound("Armor" + i));
}
}
}

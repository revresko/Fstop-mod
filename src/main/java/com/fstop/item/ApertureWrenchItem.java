package com.fstop.item;

import com.fstop.block.ApertureButtonBlock;
import com.fstop.block.ApertureDoorBlock;
import com.fstop.block.ApertureElevatorPanelBlock;
import com.fstop.block.ApertureFieldBlock;
import com.fstop.block.ApertureGateBlock;
import com.fstop.block.LinkedPortalDoorBlock;
import com.fstop.block.ApertureLeverBlock;
import com.fstop.block.ApertureWireAnchorBlock;
import com.fstop.block.ApertureFloorButtonBlock;
import com.fstop.block.AperturePortalBlock;
import com.fstop.block.entity.ApertureLogicBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.List;

public class ApertureWrenchItem extends Item {
    public ApertureWrenchItem(Properties properties) {
        super(properties);
    }

    private boolean isButton(Block b) {
        return b instanceof ApertureButtonBlock || b instanceof ApertureFloorButtonBlock || b instanceof ApertureLeverBlock;
    }

    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof LinkedPortalDoorBlock lpd) {
            BlockPos base = lpd.getBasePos(level, pos);
            if (!level.isClientSide) {
                CompoundTag tag = context.getItemInHand().getOrCreateTag();
                if (!tag.contains("SelPos")) {
                    tag.put("SelPos", NbtUtils.writeBlockPos(base));
                    level.playSound(null, base, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.8f, 1.2f);
                    player.displayClientMessage(Component.literal("§e[Мультитул] Выбрана первая дверная рама. Нажмите ПКМ по второй раме!"), true);
                } else {
                    BlockPos first = NbtUtils.readBlockPos(tag.getCompound("SelPos"));
                    tag.remove("SelPos");
                    if (!first.equals(base) && level.getBlockState(first).getBlock() instanceof LinkedPortalDoorBlock) {
                        if (level.getBlockEntity(first) instanceof ApertureLogicBlockEntity b1 && level.getBlockEntity(base) instanceof ApertureLogicBlockEntity b2) {
                            b1.addLink(base);
                            b2.addLink(first);
                            level.playSound(null, base, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.9f, 1.35f);
                            player.displayClientMessage(Component.literal("§a[Мультитул] Связанные дверные рамы успешно соединены!"), true);
                        }
                    } else {
                        player.displayClientMessage(Component.literal("§c[Мультитул] Выберите другую связанную дверную раму!"), true);
                    }
                }
            }
            return InteractionResult.SUCCESS;
        }

        ItemStack stack = context.getItemInHand();
        CompoundTag nbt = stack.getOrCreateTag();

        // Shift + ПКМ: смена начального режима (открыто/закрыто, заперто, вкл/выкл)
        if (player.isShiftKeyDown()) {
            if (block instanceof ApertureGateBlock) {
                if (!level.isClientSide) {
                    BlockPos base = ApertureGateBlock.getBasePos(pos, state);
                    if (level.getBlockEntity(base) instanceof ApertureLogicBlockEntity be) {
                        be.toggleDefaultState();
                        boolean inv = be.isDefaultOpenOrInverted();
                        player.displayClientMessage(Component.literal(inv ? "§e[Мультитул] Шлюз 2x2: начально ОТКРЫТ" : "§b[Мультитул] Шлюз 2x2: начально ЗАКРЫТ"), true);
                        level.playSound(null, base, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.8f, 1.4f);
                    }
                }
                return InteractionResult.SUCCESS;
            }
            if (block instanceof ApertureFieldBlock) {
                if (!level.isClientSide) {
                    BlockPos fBase = ApertureFieldBlock.getBasePos(level, pos, state);
                    if (level.getBlockEntity(fBase) instanceof ApertureLogicBlockEntity be) {
                        be.toggleDefaultState();
                        boolean inv = be.isDefaultOpenOrInverted();
                        player.displayClientMessage(Component.literal(inv ? "§e[Мультитул] Поле: начально ВЫКЛЮЧЕНО" : "§b[Мультитул] Поле: начально ВКЛЮЧЕНО"), true);
                        level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.8f, 1.4f);
                    }
                }
                return InteractionResult.SUCCESS;
            }
            if (block instanceof ApertureDoorBlock door) {
                if (!level.isClientSide) {
                    BlockPos base = door.getBaseDoorPos(level, pos);
                    if (level.getBlockEntity(base) instanceof ApertureLogicBlockEntity be) {
                        if (door.isAutomaticDoor()) {
                            be.toggleDefaultState();
                            boolean inv = be.isDefaultOpenOrInverted();
                            player.displayClientMessage(Component.literal(inv ? "§e[Мультитул] Авто-дверь: начально ОТКРЫТА" : "§b[Мультитул] Авто-дверь: начально ЗАКРЫТА"), true);
                        } else {
                            be.toggleLocked();
                            boolean lock = be.isLocked();
                            if (lock) door.setDoorOpen(level, base, false);
                            player.displayClientMessage(Component.literal(lock ? "§c[Мультитул] Ручная дверь: ЗАПЕРТА" : "§a[Мультитул] Ручная дверь: РАЗБЛОКИРОВАНА"), true);
                        }
                        level.playSound(null, base, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.8f, 1.4f);
                    }
                }
                return InteractionResult.SUCCESS;
            }
            if (isButton(block)) {
                if (!level.isClientSide) {
                    boolean next = !state.getValue(BlockStateProperties.POWERED);
                    level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.POWERED, next));
                    level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.8f, 1.3f);
                    player.displayClientMessage(Component.literal(next ? "§a[Мультитул] Начальное состояние кнопки: ВКЛ" : "§7[Мультитул] Начальное состояние кнопки: ВЫКЛ"), true);
                }
                return InteractionResult.SUCCESS;
            }
            if (block instanceof AperturePortalBlock) {
                if (!level.isClientSide) {
                    AperturePortalBlock.setStructureLinkId(level, pos, state, 0);
                    nbt.remove("SelPos");
                    level.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.4f, 1.8f);
                    player.displayClientMessage(Component.literal("§7[Мультитул] Связь портала сброшена"), true);
                }
                return InteractionResult.SUCCESS;
            }
        }

        // Обычный ПКМ: выбор 1-го объекта и соединение со 2-м
        if (isButton(block) || block instanceof LinkedPortalDoorBlock || block instanceof ApertureElevatorPanelBlock || block instanceof ApertureWireAnchorBlock || block instanceof ApertureFieldBlock || block instanceof ApertureDoorBlock || block instanceof ApertureGateBlock || block instanceof AperturePortalBlock) {
            BlockPos targetPos = pos;
            if (block instanceof AperturePortalBlock) targetPos = AperturePortalBlock.getBasePos(pos, state);
            if (block instanceof ApertureDoorBlock door) targetPos = door.getBaseDoorPos(level, pos);
            if (block instanceof ApertureGateBlock) targetPos = ApertureGateBlock.getBasePos(pos, state);
            if (block instanceof LinkedPortalDoorBlock lpd) targetPos = lpd.getBasePos(level, pos);
            if (block instanceof ApertureFieldBlock) targetPos = ApertureFieldBlock.getBasePos(level, pos, state);

            if (!nbt.contains("SelPos")) {
                if (!level.isClientSide) {
                    nbt.put("SelPos", NbtUtils.writeBlockPos(targetPos));
                    level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.8f, 1.5f);
                    player.displayClientMessage(Component.literal("§6[Мультитул] Объект выбран! Нажмите ПКМ по второму объекту для соединения."), true);
                }
                return InteractionResult.SUCCESS;
            } else {
                BlockPos firstPos = NbtUtils.readBlockPos(nbt.getCompound("SelPos"));
                nbt.remove("SelPos");

                if (firstPos.equals(targetPos)) {
                    if (!level.isClientSide) {
                        player.displayClientMessage(Component.literal("§c[Мультитул] Нельзя соединить объект с самим собой!"), true);
                    }
                    return InteractionResult.FAIL;
                }

                BlockState firstState = level.getBlockState(firstPos);
                Block firstBlock = firstState.getBlock();

                if (firstBlock instanceof ApertureElevatorPanelBlock && block instanceof ApertureElevatorPanelBlock) {
                    if (!level.isClientSide && level.getBlockEntity(firstPos) instanceof ApertureLogicBlockEntity b1 && level.getBlockEntity(targetPos) instanceof ApertureLogicBlockEntity b2) {
                        b1.addLink(targetPos); b2.addLink(firstPos);
                        level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.9f, 1.25f);
                        player.displayClientMessage(Component.literal("§a[Мультитул] Этажи лифта объединены в общую шахту!"), true);
                    }
                    return InteractionResult.SUCCESS;
                }
                // 0. Соединение декоративных проводов (Изолятор <-> Изолятор)
                if (firstBlock instanceof ApertureWireAnchorBlock && block instanceof ApertureWireAnchorBlock) {
                    if (!level.isClientSide) {
                        if (level.getBlockEntity(firstPos) instanceof ApertureLogicBlockEntity b1 && level.getBlockEntity(targetPos) instanceof ApertureLogicBlockEntity b2) {
                            b1.addLink(targetPos);
                            b2.addLink(firstPos);
                            level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8f, 1.4f);
                            player.displayClientMessage(Component.literal("§a[Мультитул] Декоративный кабель протянут!"), true);
                        }
                    }
                    return InteractionResult.SUCCESS;
                }

                // 1. Соединение Портал <-> Портал
                if (firstBlock instanceof AperturePortalBlock p1 && block instanceof AperturePortalBlock p2) {
                    if (p1.isBluePortal() == p2.isBluePortal()) {
                        if (!level.isClientSide) {
                            player.displayClientMessage(Component.literal("§c[Мультитул] Нужно соединить Синий портал с Оранжевым!"), true);
                        }
                        return InteractionResult.FAIL;
                    }
                    if (!level.isClientSide) {
int channel = 1 + Math.abs((firstPos.hashCode() ^ targetPos.hashCode()) % 63);
AperturePortalBlock.setStructureLinkId(level, firstPos, firstState, channel);
AperturePortalBlock.setStructureLinkId(level, targetPos, state, channel);
level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.9f, 1.2f);
player.displayClientMessage(Component.literal("§a[Мультитул] Порталы связаны! Канал #" + channel), true);
}
return InteractionResult.SUCCESS;
}
// 2. Соединение Кнопка <-> Автоматическая дверь
BlockPos btnPos = null;
BlockPos doorPos = null;
if (isButton(firstBlock) && (block instanceof ApertureFieldBlock || block instanceof ApertureGateBlock || (block instanceof ApertureDoorBlock d2 && d2.isAutomaticDoor()))) {
btnPos = firstPos;
doorPos = targetPos;
} else if (isButton(block) && (firstBlock instanceof ApertureFieldBlock || firstBlock instanceof ApertureGateBlock || (firstBlock instanceof ApertureGateBlock || (firstBlock instanceof ApertureDoorBlock d1 && d1.isAutomaticDoor())))) {
btnPos = targetPos;
doorPos = firstPos;
}
if (btnPos != null && doorPos != null) {
if (!level.isClientSide) {
if (level.getBlockEntity(doorPos) instanceof ApertureLogicBlockEntity doorBe && level.getBlockEntity(btnPos) instanceof ApertureLogicBlockEntity btnBe) {
doorBe.addLink(btnPos);
btnBe.addLink(doorPos);
level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.9f, 1.3f);
player.displayClientMessage(Component.literal("§a[Мультитул] Кнопка подключена к автоматической двери!"), true);
}
}
return InteractionResult.SUCCESS;
}
if (!level.isClientSide) {
player.displayClientMessage(Component.literal("§c[Мультитул] Эти объекты нельзя соединить друг с другом!"), true);
}
return InteractionResult.FAIL;
}
}
return InteractionResult.PASS;
}
public void appendHoverText(ItemStack stack, Level level, List tooltip, TooltipFlag flag) {
tooltip.add(Component.literal("ПКМ по 2 объектам — соединить (Порталы / Кнопка+Дверь)").withStyle(ChatFormatting.GOLD));
tooltip.add(Component.literal("Shift + ПКМ — переключить режим (Открыто/Закрыто/Заперто)").withStyle(ChatFormatting.AQUA));
tooltip.add(Component.literal("В руке подсвечивает рыжие линии соединений").withStyle(ChatFormatting.GRAY));
}
}

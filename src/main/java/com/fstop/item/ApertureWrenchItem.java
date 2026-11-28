package com.fstop.item;

import com.fstop.block.AperturePortalBlock;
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
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;

public class ApertureWrenchItem extends Item {
    public ApertureWrenchItem(Properties properties) {
        super(properties);
    }

    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof AperturePortalBlock portal)) {
            return InteractionResult.PASS;
        }

        ItemStack stack = context.getItemInHand();
        CompoundTag nbt = stack.getOrCreateTag();

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                AperturePortalBlock.setStructureLinkId(level, pos, state, 0);
                nbt.remove("FirstPos");
                nbt.remove("FirstIsBlue");
                level.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.4f, 1.8f);
                player.displayClientMessage(Component.literal("§7[Aperture] Связь портала сброшена"), true);
            }
            return InteractionResult.SUCCESS;
}
BlockPos basePos = AperturePortalBlock.getBasePos(pos, state);
if (!nbt.contains("FirstPos")) {
if (!level.isClientSide) {
nbt.put("FirstPos", NbtUtils.writeBlockPos(basePos));
nbt.putBoolean("FirstIsBlue", portal.isBluePortal());
level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.8f, 1.5f);
String colorName = portal.isBluePortal() ? "Синий портал" : "Оранжевый портал";
player.displayClientMessage(Component.literal("§e[Aperture] Выбран " + colorName + ". Нажмите ПКМ по второму порталу!"), true);
}
return InteractionResult.SUCCESS;
} else {
BlockPos firstPos = NbtUtils.readBlockPos(nbt.getCompound("FirstPos"));
boolean firstIsBlue = nbt.getBoolean("FirstIsBlue");
nbt.remove("FirstPos");
nbt.remove("FirstIsBlue");
if (firstPos.equals(basePos)) {
if (!level.isClientSide) {
player.displayClientMessage(Component.literal("§c[Aperture] Нельзя связать портал с самим собой!"), true);
}
return InteractionResult.FAIL;
}
if (firstIsBlue == portal.isBluePortal()) {
if (!level.isClientSide) {
player.displayClientMessage(Component.literal("§c[Aperture] Нужно связать Синий портал с Оранжевым!"), true);
level.playSound(null, pos, SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.8f, 1.2f);
}
return InteractionResult.FAIL;
}
BlockState firstState = level.getBlockState(firstPos);
if (!(firstState.getBlock() instanceof AperturePortalBlock)) {
if (!level.isClientSide) {
player.displayClientMessage(Component.literal("§c[Aperture] Первый портал больше не существует!"), true);
}
return InteractionResult.FAIL;
}
if (!level.isClientSide) {
int channel = 1 + Math.abs((firstPos.hashCode() ^ basePos.hashCode()) % 63);
AperturePortalBlock.setStructureLinkId(level, firstPos, firstState, channel);
AperturePortalBlock.setStructureLinkId(level, basePos, state, channel);
level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.9f, 1.2f);
player.displayClientMessage(Component.literal("§a[Aperture] Порталы 2x3 успешно связаны! Канал #" + channel), true);
}
return InteractionResult.SUCCESS;
}
}
public void appendHoverText(ItemStack stack, Level level, List tooltip, TooltipFlag flag) {
tooltip.add(Component.literal("ПКМ по 1-му порталу, затем по 2-му — связать пару").withStyle(ChatFormatting.GRAY));
tooltip.add(Component.literal("Shift + ПКМ по порталу — сбросить связь").withStyle(ChatFormatting.DARK_GRAY));
}
}

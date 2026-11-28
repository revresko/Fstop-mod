package com.fstop.item;
import com.fstop.FStopMod;
import com.fstop.entity.ApertureMannequinEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
public class ApertureMannequinItem extends Item {
public ApertureMannequinItem(Properties properties) {
super(properties);
}
public InteractionResult useOn(UseOnContext context) {
Level level = context.getLevel();
BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
if (!level.isClientSide) {
ApertureMannequinEntity m = new ApertureMannequinEntity(FStopMod.APERTURE_MANNEQUIN_ENTITY, level);
float yaw = context.getPlayer() != null ? context.getPlayer().getYRot() + 180.0f : 0.0f;
m.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0.0f);
m.setYBodyRot(yaw);
m.setYHeadRot(yaw);
level.addFreshEntity(m);
if (context.getPlayer() != null && !context.getPlayer().getAbilities().instabuild) {
context.getItemInHand().shrink(1);
}
level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.9f, 1.0f);
}
return InteractionResult.SUCCESS;
}
}

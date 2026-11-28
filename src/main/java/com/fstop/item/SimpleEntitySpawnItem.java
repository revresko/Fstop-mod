package com.fstop.item;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import java.util.function.Supplier;

public class SimpleEntitySpawnItem extends Item {
    private final Supplier<EntityType> typeSupplier;

    public SimpleEntitySpawnItem(Properties properties, Supplier<EntityType> typeSupplier) {
        super(properties);
        this.typeSupplier = typeSupplier;
    }

    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        if (!level.isClientSide) {
            Entity e = typeSupplier.get().create(level);
            if (e != null) {
                float yaw = context.getPlayer() != null ? context.getPlayer().getYRot() + 180.0f : 0.0f;
                e.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0.0f);
                level.addFreshEntity(e);
                if (context.getPlayer() != null && !context.getPlayer().getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
                level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.9f, 1.0f);
            }
        }
        return InteractionResult.SUCCESS;
    }
}

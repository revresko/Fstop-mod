package com.fstop.block.entity;

import com.fstop.FStopMod;
import com.fstop.block.AperturePortalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Optional;

public class AperturePortalBlockEntity extends BlockEntity {
    public AperturePortalBlockEntity(BlockPos pos, BlockState state) {
        super(FStopMod.PORTAL_BLOCK_ENTITY, pos, state);
    }

    public BlockPos findLinkedDestination() {
        if (this.level == null) return null;
        BlockState state = this.getBlockState();
        if (!(state.getBlock() instanceof AperturePortalBlock portal)) return null;
        int linkId = state.getValue(AperturePortalBlock.LINK_ID);
        if (linkId == 0) return null;

        Block targetBlock = portal.isBluePortal() ? FStopMod.ORANGE_PORTAL : FStopMod.BLUE_PORTAL;
        Optional<BlockPos> found = BlockPos.betweenClosedStream(worldPosition.offset(-64, -32, -64), worldPosition.offset(64, 32, 64))
            .filter(p -> {
                BlockState s = level.getBlockState(p);
                return s.is(targetBlock) && s.getValue(AperturePortalBlock.LINK_ID) == linkId && s.getValue(AperturePortalBlock.PART) == 0;
            })
            .map(BlockPos::immutable)
            .findFirst();

        return found.orElse(null);
    }
}

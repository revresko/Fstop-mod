package com.fstop.block.entity;

import com.fstop.FStopMod;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.List;

public class ApertureLogicBlockEntity extends BlockEntity {
    private final List<BlockPos> linkedPositions = new ArrayList<>();
    private boolean defaultOpenOrInverted = false;
    private boolean locked = false;
    private String floorName = "Этаж 1 — Тестовый зал";

    public ApertureLogicBlockEntity(BlockPos pos, BlockState state) {
        super(FStopMod.LOGIC_BLOCK_ENTITY, pos, state);
    }

    public List<BlockPos> getLinkedPositions() {
        return linkedPositions;
    }

    public void addLink(BlockPos target) {
        if (!linkedPositions.contains(target)) {
            linkedPositions.add(target.immutable());
            sync();
        }
    }

    public void clearLinks() {
        linkedPositions.clear();
        sync();
    }

    public boolean isDefaultOpenOrInverted() {
        return defaultOpenOrInverted;
    }

    public void toggleDefaultState() {
        this.defaultOpenOrInverted = !this.defaultOpenOrInverted;
        sync();
    }

    public String getFloorName() {
        return floorName;
    }

    public void setFloorName(String name) {
        this.floorName = name;
        sync();
    }

    public boolean isLocked() {
        return locked;
    }

    public void toggleLocked() {
        this.locked = !this.locked;
        sync();
    }

    public void sync() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag list = new ListTag();
        for (BlockPos p : linkedPositions) {
            list.add(NbtUtils.writeBlockPos(p));
        }
        tag.put("Links", list);
        tag.putBoolean("DefaultOpen", defaultOpenOrInverted);
        tag.putBoolean("Locked", locked);
        tag.putString("FloorName", floorName);
    }

    public void load(CompoundTag tag) {
        super.load(tag);
        linkedPositions.clear();
        if (tag.contains("Links")) {
            ListTag list = tag.getList("Links", Tag.TAG_COMPOUND);
            for (int i = 0; i != list.size(); i = i + 1) {
                linkedPositions.add(NbtUtils.readBlockPos(list.getCompound(i)));
            }
        }
        defaultOpenOrInverted = tag.getBoolean("DefaultOpen");
        locked = tag.getBoolean("Locked");
        if (tag.contains("FloorName")) floorName = tag.getString("FloorName");
    }

    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

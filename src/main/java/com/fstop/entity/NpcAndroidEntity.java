package com.fstop.entity;

import com.fstop.FStopMod;
import com.fstop.block.ApertureButtonBlock;
import com.fstop.block.ApertureConveyorBlock;
import com.fstop.block.ApertureFloorButtonBlock;
import com.fstop.block.ApertureLeverBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.List;

public class NpcAndroidEntity extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> ACTIVE = SynchedEntityData.defineId(NpcAndroidEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> MODE = SynchedEntityData.defineId(NpcAndroidEntity.class, EntityDataSerializers.INT);
    private BlockPos linkedControlPos = null;

    public NpcAndroidEntity(EntityType type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 30.0).add(Attributes.MOVEMENT_SPEED, 0.28);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ACTIVE, false);
        this.entityData.define(MODE, 0);
    }

    public boolean isAndroidActive() { return (Boolean) this.entityData.get(ACTIVE); }
    public int getAndroidMode() { return (Integer) this.entityData.get(MODE); }
    public void setAndroidMode(int m) { this.entityData.set(MODE, m); }
    public void setLinkedControlPos(BlockPos pos) { this.linkedControlPos = pos.immutable(); }

    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;

        boolean powered = false;
        if (linkedControlPos != null) {
            BlockState st = this.level().getBlockState(linkedControlPos);
            if (st.hasProperty(BlockStateProperties.POWERED) && st.getValue(BlockStateProperties.POWERED)) powered = true;
        }
        if (isAndroidActive() != powered) {
            this.entityData.set(ACTIVE, powered);
            this.playSound(powered ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, 0.6f, 1.5f);
        }

        if (!isAndroidActive()) {
            this.getNavigation().stop();
            this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
            return;
        }

        int mode = getAndroidMode();
        BlockPos me = this.blockPosition();

        if (mode == 0 || mode == 1) {
            BlockPos targetBtn = null;
            double bestDist = 999.0;
            for (BlockPos scan : BlockPos.betweenClosed(me.offset(-12, -2, -12), me.offset(12, 2, 12))) {
                if (linkedControlPos != null && scan.equals(linkedControlPos)) continue;
                BlockState s = this.level().getBlockState(scan);
                boolean match = (mode == 0)
                    ? (s.getBlock() instanceof ApertureButtonBlock || s.getBlock() instanceof ApertureLeverBlock)
                    : (s.getBlock() instanceof ApertureFloorButtonBlock);
                if (match && scan.distSqr(me) <= bestDist) { bestDist = scan.distSqr(me); targetBtn = scan.immutable(); }
            }
            if (targetBtn != null) {
                this.getNavigation().moveTo(targetBtn.getX() + 0.5, targetBtn.getY(), targetBtn.getZ() + 0.5, 1.0);
                BlockState tSt = this.level().getBlockState(targetBtn);
                if (mode == 0 && bestDist <= 3.2 && tSt.hasProperty(BlockStateProperties.POWERED) && !tSt.getValue(BlockStateProperties.POWERED)) {
                    this.level().setBlockAndUpdate(targetBtn, tSt.setValue(BlockStateProperties.POWERED, true));
                    this.playSound(SoundEvents.STONE_BUTTON_CLICK_ON, 0.8f, 1.2f);
                }
            }
        } else if (mode == 2) {
            List<ApertureCubeEntity> cubes = this.level().getEntitiesOfClass(ApertureCubeEntity.class, new AABB(me).inflate(12.0), c -> !(c instanceof PropBuildingEntity));
            if (!cubes.isEmpty()) {
                ApertureCubeEntity cube = (ApertureCubeEntity) cubes.get(0);
                BlockPos dropTarget = null;
                double bestD = 999.0;
                for (BlockPos scan : BlockPos.betweenClosed(cube.blockPosition().offset(-12, -2, -12), cube.blockPosition().offset(12, 2, 12))) {
                    if (linkedControlPos != null && scan.equals(linkedControlPos)) continue;
                    BlockState s = this.level().getBlockState(scan);
                    if (s.getBlock() instanceof ApertureFloorButtonBlock || s.getBlock() instanceof ApertureConveyorBlock) {
                        double d = scan.distSqr(cube.blockPosition());
                        if (d <= bestD) { bestD = d; dropTarget = scan.immutable(); }
                    }
                }
                this.getNavigation().moveTo(cube.getX(), cube.getY(), cube.getZ(), 1.05);
                if (dropTarget != null && this.distanceToSqr(cube) <= 3.2) {
                    Vec3 dir = new Vec3(dropTarget.getX() + 0.5 - cube.getX(), 0, dropTarget.getZ() + 0.5 - cube.getZ());
                    if (dir.length() >= 0.25) {
                        Vec3 push = dir.normalize().scale(0.18);
                        cube.setDeltaMovement(push.x, cube.getDeltaMovement().y, push.z);
                        cube.hurtMarked = true;
                    }
                }
            }
        }
    }

    public InteractionResult interactAt(Player player, Vec3 vec, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        if (held.is(FStopMod.APERTURE_WRENCH)) {
            if (!this.level().isClientSide && held.hasTag() && held.getTag().contains("SelPos")) {
                BlockPos btnPos = NbtUtils.readBlockPos(held.getTag().getCompound("SelPos"));
                held.getTag().remove("SelPos");
                setLinkedControlPos(btnPos);
                this.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.9f, 1.3f);
                player.displayClientMessage(Component.literal("§a[Мультитул] Андроид привязан к кнопке!"), true);
            } else if (!this.level().isClientSide) {
                player.displayClientMessage(Component.literal("§e[Мультитул] Сначала нажмите ПКМ по кнопке/рубильнику, затем ПКМ по Андроиду!"), true);
            }
            return InteractionResult.SUCCESS;
        }
        if (player.isShiftKeyDown()) {
            if (!this.level().isClientSide) {
                int next = (getAndroidMode() + 1) % 3;
                setAndroidMode(next);
                String[] mNames = {"Нажимать стойки и рубильники", "Встать на напольную кнопку", "Толкать куб на кнопку / конвейер"};
                this.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.8f, 1.3f);
                player.displayClientMessage(Component.literal("§b[Андроид Aperture] Режим: §f" + mNames[next]), true);
            }
            return InteractionResult.SUCCESS;
        }
        return super.interactAt(player, vec, hand);
    }

    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && source.getEntity() instanceof Player p) {
            if (!p.isCreative()) this.spawnAtLocation(new ItemStack(FStopMod.NPC_ANDROID_ITEM));
            this.discard();
            return true;
        }
        return false;
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("AndroidMode", getAndroidMode());
        if (linkedControlPos != null) tag.put("CtrlPos", NbtUtils.writeBlockPos(linkedControlPos));
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("AndroidMode")) setAndroidMode(tag.getInt("AndroidMode"));
        if (tag.contains("CtrlPos")) linkedControlPos = NbtUtils.readBlockPos(tag.getCompound("CtrlPos"));
    }
}

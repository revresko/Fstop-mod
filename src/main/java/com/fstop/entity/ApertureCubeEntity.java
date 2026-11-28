package com.fstop.entity;

import com.fstop.FStopMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ApertureCubeEntity extends Entity {
    private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(ApertureCubeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> CUBE_KIND = SynchedEntityData.defineId(ApertureCubeEntity.class, EntityDataSerializers.INT);

    public ApertureCubeEntity(EntityType type, Level level) {
        super(type, level);
        this.blocksBuilding = true; this.setMaxUpStep(0.65f);
    }

    protected void defineSynchedData() {
        this.entityData.define(SCALE, 1.0f);
        this.entityData.define(CUBE_KIND, 0);
    }

    public int getCubeKind() { return (Integer) this.entityData.get(CUBE_KIND); }
    public void setCubeKind(int k) { this.entityData.set(CUBE_KIND, k); }

    public void playerTouch(Player player) {
        if (!this.level().isClientSide && !(this instanceof PropBuildingEntity)) {
            net.minecraft.world.phys.Vec3 d = this.position().subtract(player.position());
            double len = Math.hypot(d.x, d.z);
            if (len > 0.01) {
                this.setDeltaMovement((d.x / len) * 0.16, this.getDeltaMovement().y, (d.z / len) * 0.16);
                this.hurtMarked = true;
            }
        }
    }

    public float getCubeScale() {
        return this.entityData.get(SCALE);
    }

    public void setCubeScale(float s) {
        float clamped = Math.max(0.5f, Math.min(2.5f, s));
        this.entityData.set(SCALE, clamped);
        this.refreshDimensions();
    }

    public void onSyncedDataUpdated(EntityDataAccessor key) {
        if (SCALE.equals(key)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(key);
    }

    public EntityDimensions getDimensions(Pose pose) {
        float s = getCubeScale();
        return EntityDimensions.scalable(0.95f * s, 0.95f * s);
    }

    public boolean isPickable() {
        return true;
    }

    public boolean canBeCollidedWith() {
        return true;
    }

    public boolean isPushable() {
        return true;
    }

    public void tick() {
        super.tick();
        if (!this.isNoGravity()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.05, 0.0));
        }
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.82, 0.98, 0.82));
    }

    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(FStopMod.FSTOP_CAMERA)) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide) {
            Vec3 push = player.getLookAngle().multiply(0.45, 0.15, 0.45);
            this.setDeltaMovement(this.getDeltaMovement().add(push));
            this.playSound(SoundEvents.METAL_STEP, 0.6f, 1.1f);
        }
        return InteractionResult.SUCCESS;
    }

    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && source.getEntity() instanceof Player p && p.isCreative()) {
            this.discard();
            return true;
        }
        return false;
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("CubeKind")) setCubeKind(tag.getInt("CubeKind"));
        if (tag.contains("CubeScale")) {
            setCubeScale(tag.getFloat("CubeScale"));
        }
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("CubeKind", getCubeKind());
        tag.putFloat("CubeScale", getCubeScale());
    }
}

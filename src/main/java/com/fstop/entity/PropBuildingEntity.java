package com.fstop.entity;

import com.fstop.FStopMod;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.Collections;
import java.util.List;

public class PropBuildingEntity extends ApertureCubeEntity {
    private static final EntityDataAccessor<Integer> PAIR_ID = SynchedEntityData.defineId(PropBuildingEntity.class, EntityDataSerializers.INT);
    private int tpCooldown = 0;

    public PropBuildingEntity(EntityType type, Level level) { super(type, level); }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(PAIR_ID, 0);
    }

    public int getPairId() { return (Integer) this.entityData.get(PAIR_ID); }
    public void setPairId(int id) { this.entityData.set(PAIR_ID, id); }

    public EntityDimensions getDimensions(Pose pose) {
        float s = getCubeScale();
        return EntityDimensions.scalable(1.35f * s, 1.85f * s);
    }

    public void tick() {
        super.tick();
        if (tpCooldown != 0) tpCooldown--;
        if (!this.level().isClientSide && tpCooldown == 0) {
            List<Player> inside = this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(0.15), p -> !p.isSpectator());
            if (!inside.isEmpty()) {
                Player p = inside.get(0);
                List<PropBuildingEntity> all = this.level().getEntitiesOfClass(PropBuildingEntity.class, this.getBoundingBox().inflate(96.0), b -> b != this);
                PropBuildingEntity target = null;
                for (PropBuildingEntity b : all) {
                    if (getPairId() != 0 && b.getPairId() == getPairId()) { target = b; break; }
                }
                if (target == null && !all.isEmpty()) target = all.get(0);
                if (target != null) {
                    this.tpCooldown = 35; target.tpCooldown = 35;
                    double ox = target.getX() + Math.sin(Math.toRadians(-target.getYRot())) * (1.2 * target.getCubeScale());
                    double oz = target.getZ() + Math.cos(Math.toRadians(-target.getYRot())) * (1.2 * target.getCubeScale());
                    p.teleportTo((ServerLevel) this.level(), ox, target.getY(), oz, Collections.emptySet(), target.getYRot(), p.getXRot());
                    this.level().playSound(null, target.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 1.3f);
                    ((ServerLevel) this.level()).sendParticles(ParticleTypes.PORTAL, ox, target.getY() + 0.8, oz, 16, 0.3, 0.4, 0.3, 0.05);
                }
            }
        }
    }

    public InteractionResult interact(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || player.getItemInHand(hand).is(FStopMod.FSTOP_CAMERA)) return InteractionResult.PASS;
        if (!this.level().isClientSide) {
            int next = (getPairId() + 1) % 6;
            setPairId(next);
            player.displayClientMessage(Component.literal("§6[Кукольный дом] Канал связи: #" + next), true);
        }
        return InteractionResult.SUCCESS;
    }

    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && source.getEntity() instanceof Player p) {
            if (!p.isCreative()) this.spawnAtLocation(new ItemStack(FStopMod.PROP_BUILDING_ITEM));
            this.discard();
            return true;
        }
        return false;
    }

    public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putInt("PairId", getPairId()); }
    public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); if (tag.contains("PairId")) setPairId(tag.getInt("PairId")); }
}

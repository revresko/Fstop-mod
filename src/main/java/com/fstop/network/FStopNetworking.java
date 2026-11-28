package com.fstop.network;

import com.fstop.FStopMod;
import com.fstop.item.CapturedPhotoItem;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import com.fstop.block.ApertureElevatorPanelBlock;
import com.fstop.block.entity.ApertureLogicBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class FStopNetworking {
    public static final ResourceLocation SCROLL_SCALE_ID = new ResourceLocation(FStopMod.MOD_ID, "scroll_scale");
    public static final ResourceLocation ELEVATOR_GO_ID = new ResourceLocation(FStopMod.MOD_ID, "elevator_go");
    public static final ResourceLocation ELEVATOR_RENAME_ID = new ResourceLocation(FStopMod.MOD_ID, "elevator_rename");

    private static class RideTask {
        final BlockPos dest;
        int ticksLeft;
        RideTask(BlockPos d, int t) { this.dest = d; this.ticksLeft = t; }
    }
    private static final Map<UUID, RideTask> ACTIVE_RIDES = new HashMap<>();

    public static void registerServer() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Iterator<Map.Entry<UUID, RideTask>> it = ACTIVE_RIDES.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<UUID, RideTask> e = it.next();
                ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
                if (p == null) { it.remove(); continue; }
                RideTask task = e.getValue();
                task.ticksLeft = task.ticksLeft - 1;
                ServerLevel sLevel = p.serverLevel();
                int t = task.ticksLeft;

                // Электрическое гудение и металлический треск шахты
                if (t % 8 == 0) {
                    sLevel.playSound(null, p.blockPosition(), SoundEvents.MINECART_RIDING, SoundSource.PLAYERS, 0.35f, 0.75f);
                }
                // Лёгкая «лифтовая» мелодия Aperture
                float[] notes = {1.0f, 1.25f, 1.5f, 1.25f, 1.33f, 1.5f, 1.87f, 1.5f};
                if (t % 6 == 0) {
                    float pitch = notes[(130 - t) / 6 % notes.length];
                    sLevel.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.45f, pitch);
                }

                // На середине поездки телепортируем на целевой этаж
                if (t == 65) {
                    BlockState st = sLevel.getBlockState(task.dest);
                    if (st.getBlock() instanceof ApertureElevatorPanelBlock) {
                        Direction f = st.getValue(ApertureElevatorPanelBlock.FACING);
                        BlockPos standPos = task.dest.relative(f).below();
                        if (!sLevel.getBlockState(standPos).blocksMotion()) {
                            standPos = task.dest.relative(f);
                        } else {
                            standPos = standPos.above();
                        }
                        p.teleportTo(sLevel, standPos.getX() + 0.5, standPos.getY(), standPos.getZ() + 0.5, p.getYRot(), p.getXRot());
                        sLevel.sendParticles(ParticleTypes.CLOUD, standPos.getX() + 0.5, standPos.getY() + 0.5, standPos.getZ() + 0.5, 18, 0.3, 0.4, 0.3, 0.02);
                    }
                }

                if (t <= 0) {
                    sLevel.playSound(null, p.blockPosition(), SoundEvents.IRON_DOOR_OPEN, SoundSource.PLAYERS, 0.9f, 1.1f);
                    if (sLevel.getBlockEntity(task.dest) instanceof ApertureLogicBlockEntity be) {
                        p.displayClientMessage(Component.literal("§b[Лифт Aperture] Прибытие: §f" + be.getFloorName()), true);
                    }
                    it.remove();
                }
            }
        });
        ServerPlayNetworking.registerGlobalReceiver(SCROLL_SCALE_ID, (server, player, handler, buf, responseSender) -> {
            int dir = buf.readInt();
            server.execute(() -> {
                ItemStack held = player.getMainHandItem();
                if (!held.is(FStopMod.CAPTURED_PHOTO)) {
                    held = player.getOffhandItem();
                }
                if (!held.is(FStopMod.CAPTURED_PHOTO)) return;

                CompoundTag nbt = held.getTag();
                if (nbt != null && nbt.getBoolean("CanScale")) {
                    float cur = nbt.contains("FStopScaleFactor") ? nbt.getFloat("FStopScaleFactor") : 1.0f;
                    float next = Math.max(0.5f, Math.min(2.5f, Math.round((cur + dir * 0.25f) * 100.0f) / 100.0f));
                    nbt.putFloat("FStopScaleFactor", next);
                    player.displayClientMessage(Component.literal("§b[F-Stop] Масштаб куба: §a" + next + "x"), true);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(ELEVATOR_GO_ID, (server, player, handler, buf, responseSender) -> {
            BlockPos destPanel = buf.readBlockPos();
            server.execute(() -> {
                player.level().playSound(null, player.blockPosition(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.PLAYERS, 0.8f, 0.85f);
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 134, 0, false, false));
                player.displayClientMessage(Component.literal("§6[Лифт Aperture] Перемещение между уровнями..."), true);
                ACTIVE_RIDES.put(player.getUUID(), new RideTask(destPanel, 130));
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(ELEVATOR_RENAME_ID, (server, player, handler, buf, responseSender) -> {
            BlockPos panelPos = buf.readBlockPos();
            String newName = buf.readUtf(48);
            server.execute(() -> {
                if (player.level().getBlockEntity(panelPos) instanceof ApertureLogicBlockEntity be) {
                    be.setFloorName(newName);
                    player.displayClientMessage(Component.literal("§a[Лифт Aperture] Название этажа сохранено: §f" + newName), true);
                }
            });
        });
    }
}

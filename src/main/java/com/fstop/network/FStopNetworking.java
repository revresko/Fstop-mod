package com.fstop.network;

import com.fstop.FStopMod;
import com.fstop.item.CapturedPhotoItem;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class FStopNetworking {
    public static final ResourceLocation SCROLL_SCALE_ID = new ResourceLocation(FStopMod.MOD_ID, "scroll_scale");

    public static void registerServer() {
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
    }
}

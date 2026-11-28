package com.fstop.client.gui;

import com.fstop.block.ApertureElevatorPanelBlock;
import com.fstop.block.entity.ApertureLogicBlockEntity;
import com.fstop.network.FStopNetworking;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

public class ApertureElevatorScreen extends Screen {
    private final BlockPos currentPos;
    private EditBox nameBox;

    public ApertureElevatorScreen(BlockPos currentPos) {
        super(Component.literal("Лифтовая шахта Aperture Science"));
        this.currentPos = currentPos;
    }

    protected void init() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        int cx = this.width / 2;
        int top = 36;
        String curName = "Этаж 1";
        List<BlockPos> floors = new ArrayList<>();
        floors.add(currentPos);

        if (mc.level.getBlockEntity(currentPos) instanceof ApertureLogicBlockEntity be) {
            curName = be.getFloorName();
            for (BlockPos linked : be.getLinkedPositions()) {
                if (!floors.contains(linked) && mc.level.getBlockState(linked).getBlock() instanceof ApertureElevatorPanelBlock) {
                    floors.add(linked);
                }
            }
        }

        this.nameBox = new EditBox(this.font, cx - 110, top + 16, 155, 18, Component.literal("Название этажа"));
        this.nameBox.setMaxLength(40);
        this.nameBox.setValue(curName);
        this.addRenderableWidget(this.nameBox);

        this.addRenderableWidget(Button.builder(Component.literal("Сохранить"), btn -> {
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            buf.writeBlockPos(currentPos);
            buf.writeUtf(this.nameBox.getValue());
            ClientPlayNetworking.send(FStopNetworking.ELEVATOR_RENAME_ID, buf);
        }).bounds(cx + 50, top + 15, 65, 20).build());

        int y = top + 52;
        for (int i = 0; i < floors.size(); i++) {
            BlockPos target = floors.get(i);
            boolean isHere = target.equals(currentPos);
            String label = "Этаж #" + (i + 1);
            if (mc.level.getBlockEntity(target) instanceof ApertureLogicBlockEntity fBe) {
                label = fBe.getFloorName();
            }
            String btnText = (isHere ? "§a► " : "§f") + label + " §7(Y: " + target.getY() + ")";
            Button floorBtn = Button.builder(Component.literal(btnText), btn -> {
                if (!isHere) {
                    FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
                    buf.writeBlockPos(target);
                    ClientPlayNetworking.send(FStopNetworking.ELEVATOR_GO_ID, buf);
                    this.onClose();
                }
            }).bounds(cx - 110, y, 225, 20).build();
            floorBtn.active = !isHere;
            this.addRenderableWidget(floorBtn);
            y += 24;
        }

        this.addRenderableWidget(Button.builder(Component.literal("Закрыть"), btn -> this.onClose())
            .bounds(cx - 50, Math.max(y + 10, this.height - 34), 100, 20).build());
    }

    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        this.renderBackground(g);
        int cx = this.width / 2;
        g.fill(cx - 125, 22, cx + 130, this.height - 16, 0xCC181B20);
        g.fill(cx - 125, 22, cx + 130, 25, 0xFFF07D1E);
        g.drawCenteredString(this.font, "§6APERTURE SCIENCE // ТЕРМИНАЛ ЛИФТА", cx, 32, 0xFFFFFF);
        super.render(g, mouseX, mouseY, delta);
    }
}

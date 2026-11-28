package com.fstop.client.gui;

import com.fstop.config.FStopConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class FStopConfigScreen extends Screen {
    private final Screen parent;
    private boolean preview;
    private boolean viewfinder;
    private boolean requireFilm;
    private boolean whitePanelsOnly;

    public FStopConfigScreen(Screen parent) {
        super(Component.literal("APERTURE SCIENCE // F-STOP CONFIG"));
        this.parent = parent;
        this.preview = FStopConfig.INSTANCE.showPlacementPreview;
        this.viewfinder = FStopConfig.INSTANCE.showCameraViewfinder;
        this.requireFilm = FStopConfig.INSTANCE.requireFilmInSurvival;
        this.whitePanelsOnly = FStopConfig.INSTANCE.portalsRequireWhitePanels;
    }

    private Component formatToggle(String label, boolean value) {
        String state = value ? "§b[ ВКЛ ]" : "§6[ ВЫКЛ ]";
        return Component.literal("§f" + label + ": " + state);
    }

    protected void init() {
        int cx = this.width / 2;
        int startY = this.height / 2 - 68;
        int btnW = 260;
        int btnH = 22;
        int gap = 28;

        this.addRenderableWidget(Button.builder(formatToggle("3D-голограмма перед установкой", preview), btn -> {
            preview = !preview;
            btn.setMessage(formatToggle("3D-голограмма перед установкой", preview));
        }).bounds(cx - btnW / 2, startY, btnW, btnH).build());

        this.addRenderableWidget(Button.builder(formatToggle("HUD-видоискатель камеры", viewfinder), btn -> {
            viewfinder = !viewfinder;
            btn.setMessage(formatToggle("HUD-видоискатель камеры", viewfinder));
        }).bounds(cx - btnW / 2, startY + gap, btnW, btnH).build());

        this.addRenderableWidget(Button.builder(formatToggle("Расход плёнки в выживании", requireFilm), btn -> {
            requireFilm = !requireFilm;
            btn.setMessage(formatToggle("Расход плёнки в выживании", requireFilm));
        }).bounds(cx - btnW / 2, startY + gap * 2, btnW, btnH).build());

        this.addRenderableWidget(Button.builder(formatToggle("Порталы только на белых панелях", whitePanelsOnly), btn -> {
            whitePanelsOnly = !whitePanelsOnly;
            btn.setMessage(formatToggle("Порталы только на белых панелях", whitePanelsOnly));
        }).bounds(cx - btnW / 2, startY + gap * 3, btnW, btnH).build());

        // Нижние кнопки управления
        this.addRenderableWidget(Button.builder(Component.literal("§cСБРОС"), btn -> {
            preview = true;
            viewfinder = true;
            requireFilm = true;
            whitePanelsOnly = true;
            this.rebuildWidgets();
        }).bounds(cx - btnW / 2, startY + gap * 4 + 10, 90, btnH).build());

        this.addRenderableWidget(Button.builder(Component.literal("§aСОХРАНИТЬ И ВЫЙТИ"), btn -> {
            FStopConfig.INSTANCE.showPlacementPreview = preview;
            FStopConfig.INSTANCE.showCameraViewfinder = viewfinder;
            FStopConfig.INSTANCE.requireFilmInSurvival = requireFilm;
            FStopConfig.INSTANCE.portalsRequireWhitePanels = whitePanelsOnly;
            FStopConfig.save();
            this.onClose();
        }).bounds(cx - btnW / 2 + 98, startY + gap * 4 + 10, 162, btnH).build());
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics);

        int cx = this.width / 2;
        int cy = this.height / 2;
        int boxW = 300;
        int boxH = 196;
        int left = cx - boxW / 2;
        int top = cy - boxH / 2;

        // Тёмная панель терминала в стиле Ultracraft / Aperture
        graphics.fill(left - 2, top - 2, left + boxW + 2, top + boxH + 2, 0xFFF07D1E);
        graphics.fill(left, top, left + boxW, top + boxH, 0xEE12141A);

        // Верхняя полоса заголовка
        graphics.fill(left, top, left + boxW, top + 24, 0xFF1C2029);
        graphics.fill(left, top + 23, left + boxW / 2, top + 25, 0xFFF07D1E);
        graphics.fill(left + boxW / 2, top + 23, left + boxW, top + 25, 0xFF5FB9EB);

        graphics.drawCenteredString(this.font, "§6APERTURE SCIENCE §7// §bF-STOP CONFIG", cx, top + 8, 0xFFFFFF);
        graphics.drawCenteredString(this.font, "§8[Клавиша O — открыть меню • Автор: Redic]", cx, top + boxH - 12, 0x888888);

        super.render(graphics, mouseX, mouseY, delta);
    }

    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}

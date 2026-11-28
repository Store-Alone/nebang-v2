package com.example.autochop.gui;

import com.example.autochop.AreaSelection;
import com.example.autochop.AutoChopBot;
import com.example.autochop.AutoChopConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** Menu AutoChop: start/stop, fitur on/off, radius 4 arah, kehalusan kamera. */
public final class AutoChopScreen extends Screen {
    private static final int COL_W = 150;
    private static final int GAP = 4;

    private ButtonWidget startStop;
    private int radiusHeaderY;
    private int infoY;
    private int titleY;

    public AutoChopScreen() {
        super(Text.literal("AutoChop"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    protected void init() {
        int full = COL_W * 2 + GAP;
        int left = width / 2 - full / 2;
        int col2 = left + COL_W + GAP;
        int mid = width / 2 - COL_W / 2;

        int step = Math.max(18, Math.min(24, (height - 40) / 10));
        int bh = step - 4;
        int total = 12 + step * 10 + 8;
        int y = Math.max(4, (height - total) / 2);

        titleY = y;
        y += 14;

        // START / STOP
        startStop = ButtonWidget.builder(startLabel(), b -> onStartStop())
                .dimensions(left, y, full, bh).build();
        addDrawableChild(startStop);
        y += step;

        // Fitur on/off
        addDrawableChild(toggle(left, y, COL_W, bh, "Auto Makan",
                () -> AutoChopConfig.autoEat, v -> AutoChopConfig.autoEat = v));
        addDrawableChild(toggle(col2, y, COL_W, bh, "Auto Tanam",
                () -> AutoChopConfig.autoPlant, v -> AutoChopConfig.autoPlant = v));
        y += step;
        addDrawableChild(toggle(left, y, COL_W, bh, "Mode Produktif",
                () -> AutoChopConfig.productive, v -> AutoChopConfig.productive = v));
        addDrawableChild(toggle(col2, y, COL_W, bh, "Hancurkan Daun",
                () -> AutoChopConfig.breakLeaves, v -> AutoChopConfig.breakLeaves = v));
        y += step;
        addDrawableChild(toggle(left, y, COL_W, bh, "Stop jika bahaya",
                () -> AutoChopConfig.safetyStop, v -> AutoChopConfig.safetyStop = v));
        ButtonWidget normal = ButtonWidget.builder(Text.literal("Tebang: Normal (vanilla)"), b -> { })
                .dimensions(col2, y, COL_W, bh).build();
        normal.active = false;
        addDrawableChild(normal);
        y += step;

        // Radius 4 arah
        radiusHeaderY = y + 2;
        y += 12;
        addDrawableChild(new IntSlider(mid, y, COL_W, bh, "Depan", 0, 64,
                AutoChopConfig.radiusFront, v -> AutoChopConfig.radiusFront = v));
        y += step;
        addDrawableChild(new IntSlider(left, y, COL_W, bh, "Kiri", 0, 64,
                AutoChopConfig.radiusLeft, v -> AutoChopConfig.radiusLeft = v));
        addDrawableChild(new IntSlider(col2, y, COL_W, bh, "Kanan", 0, 64,
                AutoChopConfig.radiusRight, v -> AutoChopConfig.radiusRight = v));
        y += step;
        addDrawableChild(new IntSlider(mid, y, COL_W, bh, "Belakang", 0, 64,
                AutoChopConfig.radiusBack, v -> AutoChopConfig.radiusBack = v));
        y += step;

        // Kamera & makan
        addDrawableChild(new IntSlider(left, y, COL_W, bh, "Kehalusan kamera", 1, 10,
                AutoChopConfig.cameraSmooth, v -> AutoChopConfig.cameraSmooth = v));
        addDrawableChild(new IntSlider(col2, y, COL_W, bh, "Makan saat lapar <=", 1, 19,
                AutoChopConfig.eatBelowFood, v -> AutoChopConfig.eatBelowFood = v));
        y += step;

        addDrawableChild(ButtonWidget.builder(Text.literal("Tutup"), b -> close())
                .dimensions(left, y, full, bh).build());
        y += step;
        infoY = y;
    }

    private Text startLabel() {
        return AutoChopBot.INSTANCE.isEnabled()
                ? Text.literal("STOP").formatted(Formatting.RED, Formatting.BOLD)
                : Text.literal("START").formatted(Formatting.GREEN, Formatting.BOLD);
    }

    private void onStartStop() {
        AutoChopBot bot = AutoChopBot.INSTANCE;
        AutoChopConfig.save();
        if (bot.isEnabled()) {
            bot.stop(client, "Dimatikan dari menu", true);
            startStop.setMessage(startLabel());
        } else {
            client.setScreen(null);
            bot.start(client);
        }
    }

    private ButtonWidget toggle(int x, int y, int w, int h, String name,
                                BooleanSupplier get, Consumer<Boolean> set) {
        final ButtonWidget[] ref = new ButtonWidget[1];
        ref[0] = ButtonWidget.builder(toggleText(name, get.getAsBoolean()), b -> {
            boolean now = !get.getAsBoolean();
            set.accept(now);
            ref[0].setMessage(toggleText(name, now));
        }).dimensions(x, y, w, h).build();
        return ref[0];
    }

    private static Text toggleText(String name, boolean on) {
        return Text.literal(name + ": ")
                .append(Text.literal(on ? "ON" : "OFF").formatted(on ? Formatting.GREEN : Formatting.RED));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("AutoChop"),
                width / 2, titleY, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Radius area (blok) dari posisi & arah hadapmu saat START"),
                width / 2, radiusHeaderY, 0xFFFFD866);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Tinggi: semua (-" + AreaSelection.BELOW + " s/d +" + AreaSelection.ABOVE
                        + " blok). R = start/stop, END = panic"),
                width / 2, infoY, 0xFFAAAAAA);
    }

    @Override
    public void removed() {
        AutoChopConfig.save();
    }

    // ---------------------------------------------------------------- slider

    private static final class IntSlider extends SliderWidget {
        private final String label;
        private final int min;
        private final int max;
        private final IntConsumer onChange;

        IntSlider(int x, int y, int w, int h, String label, int min, int max, int value, IntConsumer onChange) {
            super(x, y, w, h, Text.empty(), (value - min) / (double) (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.onChange = onChange;
            updateMessage();
        }

        private int current() {
            return min + (int) Math.round(value * (max - min));
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(label + ": " + current()));
        }

        @Override
        protected void applyValue() {
            onChange.accept(current());
        }
    }
}

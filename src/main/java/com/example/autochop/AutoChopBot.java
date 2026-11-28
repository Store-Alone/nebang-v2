package com.example.autochop;

import com.example.autochop.safety.AutoEat;
import com.example.autochop.safety.SafetyMonitor;
import com.example.autochop.task.Task;
import com.example.autochop.task.TreeChopTask;
import com.example.autochop.util.InputHelper;
import com.example.autochop.util.SmoothCamera;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;

public final class AutoChopBot {
    public static final AutoChopBot INSTANCE = new AutoChopBot();

    private final SafetyMonitor safety = new SafetyMonitor();
    private final AutoEat eat = new AutoEat();

    private AreaSelection area;
    private Task task;
    private boolean enabled;
    private long ticks;

    private AutoChopBot() {}

    public boolean isEnabled() { return enabled; }

    public String status() {
        if (!enabled || task == null) return "OFF";
        return task.name();
    }

    public void toggle(MinecraftClient mc) {
        if (enabled) {
            stop(mc, "Dimatikan", true);
        } else {
            start(mc);
        }
    }

    public void start(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) return;
        if (enabled) return;

        area = AreaSelection.around(p, mc.world,
                AutoChopConfig.radiusLeft, AutoChopConfig.radiusRight,
                AutoChopConfig.radiusFront, AutoChopConfig.radiusBack);

        safety.reset(p);
        String problem = safety.check(mc, p, mc.world);
        if (problem != null) {
            say(mc, "Tidak bisa mulai: " + problem);
            return;
        }
        AutoChopStats.reset();
        eat.reset(mc);
        SmoothCamera.release();
        task = new TreeChopTask(area);
        task.start(mc);
        enabled = true;
        ticks = 0;
        say(mc, "AutoChop aktif. Area " + area.describe());
    }

    public void panic(MinecraftClient mc) {
        stop(mc, "PANIC", true);
    }

    /** Matikan, lepas semua tombol. Aman dipanggil kapan saja (juga tanpa player). */
    public void stop(MinecraftClient mc, String reason, boolean notify) {
        boolean wasActive = enabled || task != null;
        enabled = false;
        if (task != null) {
            task.stop(mc);
            task = null;
        }
        eat.reset(mc);
        InputHelper.releaseAll(mc);
        SmoothCamera.release();
        if (notify && wasActive) {
            say(mc, "Berhenti: " + reason + " | pohon " + AutoChopStats.trees
                    + ", log " + AutoChopStats.logs + ", sapling " + AutoChopStats.saplings);
        }
    }

    public void tick(MinecraftClient mc) {
        if (!enabled) return;
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) {
            stop(mc, "Tidak ada dunia", false);
            return;
        }
        if (mc.currentScreen != null) {
            // Screen terbuka (UI/chat/inventory): lepas semua tombol dan jeda.
            InputHelper.releaseAll(mc);
            return;
        }

        String reason = safety.check(mc, p, mc.world);
        if (reason != null) {
            stop(mc, reason, true);
            return;
        }

        if (eat.tick(mc, p)) {
            return;
        }

        if (task == null) return;
        task.tick(mc);
        if (task.isDone()) {
            String end = task.endReason();
            stop(mc, end != null ? end : "Selesai", true);
            return;
        }

        ticks++;
        if (ticks % 10 == 0) {
            p.sendMessage(Text.literal("AutoChop: " + task.name()
                    + " | pohon " + AutoChopStats.trees
                    + " | log " + AutoChopStats.logs
                    + " | sapling " + AutoChopStats.saplings
                    + " | lapar " + p.getHungerManager().getFoodLevel() + "/20"), true);
        }
    }

    private static void say(MinecraftClient mc, String msg) {
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("[AutoChop] " + msg), false);
        }
    }
}

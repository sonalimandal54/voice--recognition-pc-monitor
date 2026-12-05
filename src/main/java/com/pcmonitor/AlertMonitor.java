package com.pcmonitor;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AlertMonitor {

    private static final int CPU_LIMIT = 90;
    private static final int RAM_LIMIT = 90;
    private static final int BATTERY_LIMIT = 20;
    private static final long COOLDOWN_MS = 5 * 60 * 1000; // ek alert 5 minute me ek baar

    private final PcMonitor monitor;
    private final Speaker speaker;
    private final Map<String, Long> lastAlert = new HashMap<>();
    private ScheduledExecutorService scheduler;

    public AlertMonitor(PcMonitor monitor, Speaker speaker) {
        this.monitor = monitor;
        this.speaker = speaker;
    }

    public void start() {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "alert-monitor");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(this::check, 15, 30, TimeUnit.SECONDS);
    }

    public void stop() {
        if (scheduler != null) scheduler.shutdownNow();
    }

    private void check() {
        try {
            if (monitor.cpuPercent() >= CPU_LIMIT)
                alert("cpu", "Warning. CPU usage is very high, " + monitor.cpuPercent() + " percent");
            if (monitor.ramPercent() >= RAM_LIMIT)
                alert("ram", "Warning. RAM usage is very high, " + monitor.ramPercent() + " percent");
            int b = monitor.batteryPercent();
            if (b >= 0 && b <= BATTERY_LIMIT && !monitor.isCharging())
                alert("battery", "Warning. Battery is low, " + b + " percent. Please connect the charger");
        } catch (Exception ignore) {
        }
    }

    private void alert(String key, String message) {
        long now = System.currentTimeMillis();
        Long last = lastAlert.get(key);
        if (last != null && now - last < COOLDOWN_MS) return;
        lastAlert.put(key, now);
        System.out.println("\n[ALERT] " + message);
        System.out.print("> ");
        AppLogger.log("ALERT", message);
        speaker.speak(message);
    }
}
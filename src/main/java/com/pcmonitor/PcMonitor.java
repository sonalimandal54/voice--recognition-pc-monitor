package com.pcmonitor;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

/** PC ki health: CPU, RAM, disk, battery. */
public class PcMonitor {

    private final com.sun.management.OperatingSystemMXBean os =
            (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

    /** CPU use, percent me (0-100). */
    public int cpuPercent() {
        double load = os.getSystemCpuLoad();
        if (load < 0) return 0;
        return (int) Math.round(load * 100);
    }

    /** RAM use, percent me. */
    public int ramPercent() {
        long total = os.getTotalPhysicalMemorySize();
        long free = os.getFreePhysicalMemorySize();
        if (total <= 0) return 0;
        return (int) Math.round((total - free) * 100.0 / total);
    }

    /** Battery percent, ya -1 agar battery nahi hai (desktop PC). */
    public int batteryPercent() {
        String out = run("(Get-CimInstance Win32_Battery).EstimatedChargeRemaining");
        try {
            return Integer.parseInt(out.trim());
        } catch (Exception e) {
            return -1;
        }
    }

    /** True agar charger laga hai. */
    public boolean isCharging() {
        String out = run("(Get-CimInstance Win32_Battery).BatteryStatus");
        // 2 = AC power, 6-9 = charging
        try {
            int s = Integer.parseInt(out.trim());
            return s == 2 || (s >= 6 && s <= 9);
        } catch (Exception e) {
            return false;
        }
    }

    public String cpu() {
        return "CPU usage is " + cpuPercent() + " percent";
    }

    public String ram() {
        return "RAM usage is " + ramPercent() + " percent";
    }

    public String disk() {
        File c = new File("C:\\");
        long total = c.getTotalSpace();
        long free = c.getFreeSpace();
        if (total <= 0) return "Disk info not available";
        long freeGb = free / (1024L * 1024 * 1024);
        long totalGb = total / (1024L * 1024 * 1024);
        return "C drive has " + freeGb + " GB free out of " + totalGb + " GB";
    }

    public String battery() {
        int b = batteryPercent();
        if (b < 0) return "No battery found";
        return "Battery is at " + b + " percent" + (isCharging() ? " and charging" : "");
    }

    public String all() {
        return cpu() + ". " + ram() + ". " + battery() + ". " + disk();
    }

    private String run(String psCommand) {
        try {
            Process p = new ProcessBuilder("powershell", "-NoProfile", "-Command", psCommand)
                    .redirectErrorStream(true).start();
            StringBuilder sb = new StringBuilder();
            try (Scanner sc = new Scanner(p.getInputStream())) {
                while (sc.hasNextLine()) sb.append(sc.nextLine()).append(" ");
            }
            p.waitFor(10, TimeUnit.SECONDS);
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
}
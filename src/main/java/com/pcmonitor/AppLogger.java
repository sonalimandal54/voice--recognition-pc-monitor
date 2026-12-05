package com.pcmonitor;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Har command aur reply ko activity.log me likhta hai. */
public class AppLogger {

    private static final File FILE = new File(System.getProperty("user.dir"), "activity.log");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static synchronized void log(String command, String reply) {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE, true))) {
            out.println(LocalDateTime.now().format(FMT) + " | " + command + " -> " + reply);
        } catch (Exception e) {
            System.out.println("Log write failed: " + e.getMessage());
        }
    }

    /** Aakhri n lines wapas deta hai. */
    public static synchronized String last(int n) {
        try {
            if (!FILE.exists()) return "No activity yet.";
            List<String> lines = Files.readAllLines(FILE.toPath(), StandardCharsets.UTF_8);
            int from = Math.max(0, lines.size() - n);
            List<String> part = new ArrayList<>(lines.subList(from, lines.size()));
            return part.isEmpty() ? "No activity yet." : String.join("\n", part);
        } catch (Exception e) {
            return "Could not read log.";
        }
    }
}
package com.pcmonitor;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Windows ki built-in awaaz se bolta hai (koi extra library nahi chahiye). */
public class Speaker {

    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "speaker");
        t.setDaemon(true);
        return t;
    });
    private volatile boolean enabled = true;

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void speak(String text) {
        if (!enabled || text == null || text.isEmpty()) return;
        final String safe = text.replace("'", " ").replace("\"", " ").replace("\n", ". ");
        executor.submit(() -> {
            try {
                String script = "Add-Type -AssemblyName System.Speech; "
                        + "(New-Object System.Speech.Synthesis.SpeechSynthesizer).Speak('" + safe + "')";
                new ProcessBuilder("powershell", "-NoProfile", "-Command", script)
                        .redirectErrorStream(true).start().waitFor();
            } catch (Exception ignore) {
            }
        });
    }
}
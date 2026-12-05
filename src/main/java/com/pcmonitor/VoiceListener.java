package com.pcmonitor;

import org.vosk.LibVosk;
import org.vosk.LogLevel;
import org.vosk.Model;
import org.vosk.Recognizer;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.TargetDataLine;
import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Mic se sunta hai. Command se pehle "computer" bolna zaroori hai. */
public class VoiceListener {

    private static final String WAKE_WORD = "computer";
    private static final long COOLDOWN_MS = 2500; // command ke baad itni der mic ignore
    private static final Pattern TEXT = Pattern.compile("\"text\"\\s*:\\s*\"([^\"]*)\"");

    // Vosk sirf in phrases me se choose karega, isse accuracy badh jati hai
    private static final String[] PHRASES = {
            "computer help", "computer time", "computer date", "computer status",
            "computer cpu", "computer processor", "computer ram", "computer memory",
            "computer battery", "computer disk", "computer storage",
            "computer screenshot", "computer lock",
            "computer open notepad", "computer open calculator", "computer open chrome",
            "computer open edge", "computer open paint",
            "computer volume up", "computer volume down", "computer mute",
            "computer shutdown", "computer restart", "computer cancel",
            "computer history", "computer exit", "[unk]"
    };

    private final CommandHandler handler;
    private final Runnable onExit;
    private final File modelDir = new File(System.getProperty("user.dir"), "model");
    private volatile boolean running = false;
    private volatile long ignoreUntil = 0;

    public VoiceListener(CommandHandler handler, Runnable onExit) {
        this.handler = handler;
        this.onExit = onExit;
    }

    public boolean start() {
        if (!new File(modelDir, "am").exists()) {
            System.out.println("[VOICE] Model folder not found: " + modelDir.getAbsolutePath());
            return false;
        }
        running = true;
        Thread t = new Thread(this::listen, "voice-listener");
        t.setDaemon(true);
        t.start();
        return true;
    }

    public void stop() {
        running = false;
    }

    private static String grammar() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < PHRASES.length; i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(PHRASES[i]).append("\"");
        }
        return sb.append("]").toString();
    }

    private void listen() {
        try {
            LibVosk.setLogLevel(LogLevel.WARNINGS);
            try (Model model = new Model(modelDir.getAbsolutePath());
                 Recognizer recognizer = new Recognizer(model, 16000f, grammar())) {

                AudioFormat format = new AudioFormat(16000f, 16, 1, true, false);
                DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
                if (!AudioSystem.isLineSupported(info)) {
                    System.out.println("[VOICE] Microphone not found.");
                    return;
                }
                TargetDataLine mic = (TargetDataLine) AudioSystem.getLine(info);
                mic.open(format);
                mic.start();

                byte[] buffer = new byte[4096];
                while (running) {
                    int n = mic.read(buffer, 0, buffer.length);
                    if (n <= 0) continue;
                    if (recognizer.acceptWaveForm(buffer, n)) {
                        process(recognizer.getResult());
                    }
                }
                mic.stop();
                mic.close();
            }
        } catch (Exception e) {
            System.out.println("[VOICE] Error: " + e.getMessage());
        }
    }

    private void process(String json) {
        if (System.currentTimeMillis() < ignoreUntil) return;

        Matcher m = TEXT.matcher(json);
        if (!m.find()) return;
        String said = m.group(1).trim();
        if (said.isEmpty() || said.equals("[unk]")) return;

        System.out.println("\n[VOICE] Heard: " + said);
        if (!said.startsWith(WAKE_WORD)) {
            System.out.print("> ");
            return;
        }
        String command = said.substring(WAKE_WORD.length()).trim();
        if (command.isEmpty()) return;

        command = command.replace("processor", "cpu");

        boolean keepRunning = handler.handle(command);
        ignoreUntil = System.currentTimeMillis() + COOLDOWN_MS;
        if (!keepRunning) onExit.run();
    }
}
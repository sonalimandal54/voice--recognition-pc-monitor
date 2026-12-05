package com.pcmonitor;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        Speaker speaker = new Speaker();
        PcMonitor monitor = new PcMonitor();
        ActionLauncher actions = new ActionLauncher();
        CommandHandler handler = new CommandHandler(actions, monitor, speaker);
        AlertMonitor alerts = new AlertMonitor(monitor, speaker);

        AppLogger.log("SYSTEM", "Assistant started");
        alerts.start();

        VoiceListener voice = new VoiceListener(handler, () -> {
            alerts.stop();
            AppLogger.log("SYSTEM", "Assistant stopped");
            System.exit(0);
        });

        System.out.println("=== Voice Recognition PC Monitor ===");
        if (voice.start()) {
            System.out.println("Voice ON. Say 'computer' and then a command, e.g. 'computer time'.");
        } else {
            System.out.println("Voice OFF. Typing mode only.");
        }
        System.out.println("You can also type a command ('help' to see all, 'exit' to quit).");
        speaker.speak("Assistant is ready");

        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.print("> ");
            if (!sc.hasNextLine()) break;
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;
            if (!handler.handle(line)) break;
        }

        voice.stop();
        alerts.stop();
        AppLogger.log("SYSTEM", "Assistant stopped");
        Thread.sleep(1500);
    }
}
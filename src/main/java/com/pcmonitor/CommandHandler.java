package com.pcmonitor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;


public class CommandHandler {

    private final ActionLauncher actions;
    private final PcMonitor monitor;
    private final Speaker speaker;
    private String pending = null; // "shutdown" ya "restart" jab confirmation chahiye

    public CommandHandler(ActionLauncher actions, PcMonitor monitor, Speaker speaker) {
        this.actions = actions;
        this.monitor = monitor;
        this.speaker = speaker;
    }


    public synchronized boolean handle(String input) {
        String cmd = input.toLowerCase().trim();
        String reply;
        boolean keepRunning = true;

        if (pending != null) {
            String what = pending;
            pending = null;
            if (cmd.equals("yes") || cmd.equals("confirm")) {
                reply = what.equals("shutdown") ? actions.shutdown() : actions.restart();
            } else {
                reply = "Cancelled";
            }
        } else if (cmd.equals("exit") || cmd.equals("quit") || cmd.equals("bye")) {
            reply = "Goodbye";
            keepRunning = false;
        } else if (cmd.contains("help")) {
            reply = help();
        } else if (cmd.contains("time")) {
            reply = "The time is " + LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
        } else if (cmd.contains("date") || cmd.contains("today")) {
            reply = "Today is " + LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy"));
        } else if (cmd.contains("status")) {
            reply = monitor.all();
        } else if (cmd.contains("cpu")) {
            reply = monitor.cpu();
        } else if (cmd.contains("ram") || cmd.contains("memory")) {
            reply = monitor.ram();
        } else if (cmd.contains("battery")) {
            reply = monitor.battery();
        } else if (cmd.contains("disk") || cmd.contains("storage")) {
            reply = monitor.disk();
        } else if (cmd.contains("screenshot")) {
            reply = actions.screenshot();
        } else if (cmd.contains("lock")) {
            reply = actions.lock();
        } else if (cmd.contains("notepad")) {
            reply = actions.open("notepad");
        } else if (cmd.contains("calculator")) {
            reply = actions.open("calculator");
        } else if (cmd.contains("paint")) {
            reply = actions.open("paint");
        } else if (cmd.contains("explorer")) {
            reply = actions.open("explorer");
        } else if (cmd.contains("task manager")) {
            reply = actions.open("task manager");
        } else if (cmd.contains("chrome")) {
            reply = actions.open("chrome");
        } else if (cmd.contains("edge")) {
            reply = actions.open("edge");
        } else if (cmd.contains("volume up")) {
            reply = actions.volumeUp();
        } else if (cmd.contains("volume down")) {
            reply = actions.volumeDown();
        } else if (cmd.contains("mute")) {
            reply = actions.mute();
        } else if (cmd.contains("cancel")) {
            reply = actions.cancelShutdown();
        } else if (cmd.contains("shutdown") || cmd.contains("shut down")) {
            pending = "shutdown";
            reply = "Are you sure you want to shut down? Type yes to confirm";
        } else if (cmd.contains("restart")) {
            pending = "restart";
            reply = "Are you sure you want to restart? Type yes to confirm";
        } else if (cmd.contains("voice off")) {
            speaker.setEnabled(false);
            reply = "Voice turned off";
        } else if (cmd.contains("voice on")) {
            speaker.setEnabled(true);
            reply = "Voice turned on";
        } else if (cmd.contains("history") || cmd.contains("log")) {
            reply = "Recent activity:\n" + AppLogger.last(5);
        } else {
            reply = "Sorry, I did not understand. Say help to hear the commands";
        }

        System.out.println("PC: " + reply);
        AppLogger.log(input, reply.replace("\n", " | "));
        speaker.speak(reply);
        return keepRunning;
    }

    private String help() {
        return "Commands: time, date, status, cpu, ram, battery, disk, screenshot, lock, "
                + "open notepad, open calculator, open chrome, open edge, open paint, "
                + "volume up, volume down, mute, shutdown, restart, cancel, "
                + "voice on, voice off, history, exit";
    }
}
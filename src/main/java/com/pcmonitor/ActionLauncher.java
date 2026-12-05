package com.pcmonitor;

import javax.imageio.ImageIO;
import java.awt.Desktop;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;

/** PC par asli kaam: screenshot, lock, apps kholna, volume, shutdown. */
public class ActionLauncher {

    public String screenshot() {
        try {
            File dir = new File(System.getProperty("user.dir"), "screenshots");
            if (!dir.exists()) dir.mkdirs();

            Rectangle area = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
            BufferedImage img = new Robot().createScreenCapture(area);

            File file = new File(dir, "shot_" + System.currentTimeMillis() + ".png");
            ImageIO.write(img, "png", file);
            System.out.println("Screenshot saved at: " + file.getAbsolutePath());

            if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(file);
            return "Screenshot captured and image opened";
        } catch (Exception e) {
            return "Screenshot failed: " + e.getMessage();
        }
    }

    public String lock() {
        return start("Locking your PC", "Could not lock the PC", "rundll32.exe", "user32.dll,LockWorkStation");
    }

    public String open(String app) {
        switch (app) {
            case "notepad":
                return start("Opening Notepad", "Could not open Notepad", "notepad.exe");
            case "calculator":
                return start("Opening Calculator", "Could not open Calculator", "calc.exe");
            case "paint":
                return start("Opening Paint", "Could not open Paint", "mspaint.exe");
            case "explorer":
                return start("Opening File Explorer", "Could not open Explorer", "explorer.exe");
            case "task manager":
                return start("Opening Task Manager", "Could not open Task Manager", "taskmgr.exe");
            case "chrome":
                return start("Opening Chrome", "Could not open Chrome", "cmd", "/c", "start", "chrome");
            case "edge":
                return start("Opening Edge", "Could not open Edge", "cmd", "/c", "start", "msedge");
            default:
                return "I don't know how to open " + app;
        }
    }

    public String volumeUp() {
        return key(175, "Volume up");
    }

    public String volumeDown() {
        return key(174, "Volume down");
    }

    public String mute() {
        return key(173, "Volume muted or unmuted");
    }

    /** 30 second baad PC band hoga. Cancel ho sakta hai. */
    public String shutdown() {
        return start("PC will shut down in 30 seconds. Say cancel to stop it", "Shutdown failed",
                "shutdown", "/s", "/t", "30");
    }

    public String restart() {
        return start("PC will restart in 30 seconds. Say cancel to stop it", "Restart failed",
                "shutdown", "/r", "/t", "30");
    }

    public String cancelShutdown() {
        return start("Shutdown cancelled", "Nothing to cancel", "shutdown", "/a");
    }

    private String key(int code, String okMessage) {
        return start(okMessage, "Volume control failed", "powershell", "-NoProfile", "-Command",
                "(New-Object -ComObject WScript.Shell).SendKeys([char]" + code + ")");
    }

    private String start(String ok, String fail, String... command) {
        try {
            new ProcessBuilder(command).start();
            return ok;
        } catch (Exception e) {
            return fail;
        }
    }
}
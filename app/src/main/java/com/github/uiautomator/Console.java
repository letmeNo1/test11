package com.github.uiautomator;

import android.graphics.Point;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import com.github.uiautomator.compat.WindowManagerWrapper;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

/* loaded from: classes6.dex */
public class Console {
    static final String PROCESS_NAME = "apkagent.cli";
    static final String VERSION = "1.0.0";

    private static void setArgV0(String text) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        try {
            Method setter = Process.class.getMethod("setArgV0", String.class);
            setter.invoke(Process.class, text);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e2) {
            e2.printStackTrace();
        } catch (InvocationTargetException e3) {
            e3.printStackTrace();
        }
    }

    public static void main(String[] args) throws IllegalAccessException, NoSuchMethodException, SecurityException, IOException, ClassNotFoundException, IllegalArgumentException, InvocationTargetException {
        setArgV0(PROCESS_NAME);
        Options options = new Options();
        options.addOption("v", "version", false, "show current version");
        options.addOption("h", "help", false, "show this message");
        options.addOption("d", "debug-info", false, "show debug info");
        CommandLineParser parser = new DefaultParser();
        HelpFormatter formatter = new HelpFormatter();
        try {
            CommandLine cmd = parser.parse(options, args);
            if (cmd.hasOption("help")) {
                formatter.printHelp(PROCESS_NAME, options);
                return;
            }
            if (cmd.hasOption("version")) {
                System.out.println(VERSION);
            } else if (cmd.hasOption("debug-info")) {
                System.out.println("Debug info is not ready yet.");
            } else {
                new Console().listenAndServe();
            }
        } catch (ParseException e) {
            System.err.println(e.getMessage());
            formatter.printHelp(PROCESS_NAME, options);
            System.exit(1);
        }
    }

    private void listenAndServe() throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Looper.prepare();
        new Handler();
        WindowManagerWrapper wm = new WindowManagerWrapper();
        Point size = wm.getDisplaySize();
        if (size == null) {
            System.err.println("Can not get device resolution");
            System.exit(1);
        }
        RotationAgent rotation = new RotationAgent("rotationagent");
        rotation.start();
        Looper.loop();
    }
}

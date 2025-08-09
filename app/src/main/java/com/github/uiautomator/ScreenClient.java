package com.github.uiautomator;

import android.os.Process;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/* loaded from: classes6.dex */
public class ScreenClient {
    private static final String PROCESS_NAME = "screen.cli";
    private static final String VERSION = "1.0";

    public static void main(String[] args) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        setArgV0(PROCESS_NAME);
        ScreenHttpServer server = new ScreenHttpServer(9010);
        try {
            try {
                server.initialize();
                server.start();
                System.out.println("Server started");
                while (server.isAlive()) {
                    Thread.sleep(100L);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } finally {
            server.stop();
            System.out.println("Server stopped");
        }
    }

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
}

package com.wetest.uia2;

import android.app.Instrumentation;
import android.app.UiAutomation;
import android.content.Context;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObjectNotFoundException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.googlecode.jsonrpc4j.ErrorResolver;
import com.googlecode.jsonrpc4j.JsonRpcServer;
import com.wetest.uia2.stub.AutomatorHttpServer;
import com.wetest.uia2.stub.AutomatorService;
import com.wetest.uia2.stub.AutomatorServiceImpl;
import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Method;
import java.util.List;
import uiautomator.InstrumentShellWrapper;

/* loaded from: classes7.dex */
public class Main {
    private static final int CUSTOM_ERROR_CODE = -32001;

    public static void main(String... args) {
        try {
            runServer(9008);
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    public static void setupTmpdir() {
        File tmpDir = new File("/data/local/tmp/u2");
        if (!tmpDir.exists()) {
            tmpDir.mkdirs();
        }
        Ln.i("tmpdir is " + tmpDir.getAbsolutePath());
        System.setProperty("java.io.tmpdir", tmpDir.getAbsolutePath());
    }

    private static UiDevice initializeUiDevice() {
        Ln.i("Initializing UiDevice for standalone execution");

        try {
            // Method 1: Try to start UIAutomator service first
            startUIAutomatorService();
            Thread.sleep(2000); // Wait for service to start

            // Method 2: Try to get UiDevice through reflection with proper initialization
            return initializeUiDeviceWithReflection();

        } catch (Exception e) {
            Ln.w("Failed to initialize UiDevice: " + e.getMessage());
            // Don't throw exception, let the server start anyway
            return null;
        }
    }

    private static void startUIAutomatorService() {
        try {
            // Start the UIAutomator service using am instrument
            Runtime.getRuntime().exec(new String[]{
                "am", "instrument", "-w", "-e", "debug", "false",
                "-e", "class", "com.wetest.uia2.stub.Stub#testUIAutomatorStub",
                "com.github.uiautomator.test/androidx.test.runner.AndroidJUnitRunner"
            });
            Ln.i("Started UIAutomator service");
        } catch (Exception e) {
            Ln.w("Could not start UIAutomator service: " + e.getMessage());
        }
    }

    private static UiDevice initializeUiDeviceWithReflection() throws Exception {
        // Try to create a proper Instrumentation context
        Class<?> activityThreadClass = Class.forName("android.app.ActivityThread");
        Method currentActivityThreadMethod = activityThreadClass.getMethod("currentActivityThread");
        Object activityThread = currentActivityThreadMethod.invoke(null);

        if (activityThread == null) {
            throw new RuntimeException("ActivityThread.currentActivityThread() returned null");
        }

        Method getSystemContextMethod = activityThreadClass.getMethod("getSystemContext");
        Context systemContext = (Context) getSystemContextMethod.invoke(activityThread);

        if (systemContext == null) {
            throw new RuntimeException("getSystemContext() returned null");
        }

        // Create instrumentation with system context
        Instrumentation instrumentation = new Instrumentation();

        // Try to initialize UiDevice with the instrumentation
        UiDevice device = UiDevice.getInstance(instrumentation);
        Ln.i("Successfully created UiDevice with system context");
        return device;
    }

    public static void runServer(int port) throws Exception {
        Ln.i("[UiAutomator2Server] Starting Server");

        // Try to initialize UiDevice, but continue even if it fails
        UiDevice device = null;
        try {
            device = initializeUiDevice();
            if (device != null) {
                device.wakeUp();
                Ln.i("UiDevice initialized successfully");
            }
        } catch (Exception e) {
            Ln.w("UiDevice initialization failed, starting server anyway: " + e.getMessage());
            // Continue without UiDevice - some functionality will be limited
        }
        JsonRpcServer jrs = new JsonRpcServer(new ObjectMapper(), new AutomatorServiceImpl(), AutomatorService.class);
        jrs.setShouldLogInvocationErrors(true);
        jrs.setErrorResolver(new ErrorResolver() { // from class: com.wetest.uia2.Main.1
            @Override // com.googlecode.jsonrpc4j.ErrorResolver
            public ErrorResolver.JsonError resolveError(Throwable throwable, Method method, List<JsonNode> list) {
                String data = throwable.getMessage();
                if (!throwable.getClass().equals(UiObjectNotFoundException.class)) {
                    throwable.printStackTrace();
                    StringWriter sw = new StringWriter();
                    throwable.printStackTrace(new PrintWriter(sw));
                    data = sw.toString();
                }
                return new ErrorResolver.JsonError(Main.CUSTOM_ERROR_CODE, throwable.getClass().getName(), data);
            }
        });
        setupTmpdir();
        AutomatorHttpServer server = new AutomatorHttpServer(port);
        server.route("/jsonrpc/0", jrs);
        server.start();
        Ln.i("http server listening on *:" + port);
        while (server.isAlive()) {
            Thread.sleep(500L);
        }
    }
}

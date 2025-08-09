package com.github.uiautomator;

import android.net.LocalServerSocket;
import android.net.LocalSocket;
import com.github.uiautomator.compat.WindowManagerWrapper;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.InvocationTargetException;
import java.util.Scanner;

/* loaded from: classes6.dex */
public class RotationAgent extends Thread {
    private static final String TAG = "RotationAgent";
    private final String socketName;
    private final WindowManagerWrapper wm;
    private PrintWriter writer;

    public RotationAgent(String socketName) throws IllegalAccessException, SecurityException, ClassNotFoundException, NoSuchMethodException {
        super("RotationAgent-main");
        WindowManagerWrapper windowManagerWrapper = new WindowManagerWrapper();
        this.wm = windowManagerWrapper;
        this.socketName = socketName;
        // windowManagerWrapper.watchRotation(new WindowManagerWrapper.RotationWatcher() { // from class: com.github.uiautomator.RotationAgent.1
        //     @Override // com.github.uiautomator.compat.WindowManagerWrapper.RotationWatcher
        //     public void onRotationChanged(int rotation) {
        //         System.out.println(rotation + RotationAgent.this.writer.toString());
        //         if (RotationAgent.this.writer != null) {
        //             RotationAgent.this.writer.println(rotation * 90);
        //             RotationAgent.this.writer.flush();
        //         }
        //     }
        // });
    }

    private void manageClientConnection(LocalServerSocket serverSocket) throws IOException {
        while (true) {
            try {
                final LocalSocket socket = serverSocket.accept();
                final PrintWriter writer = new PrintWriter(socket.getOutputStream());
                writer.println(this.wm.getRotation() * 90);
                writer.flush();
                new Thread(new Runnable() { // from class: com.github.uiautomator.RotationAgent$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        // this.f$0.m14x6716c3e9(writer, socket);
                    }
                }).start();
            } catch (IOException e) {
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /* renamed from: lambda$manageClientConnection$0$com-github-uiautomator-RotationAgent, reason: not valid java name */
    /* synthetic */ void m14x6716c3e9(final PrintWriter writer, LocalSocket socket) throws IOException {
        try {
            try {
                try {
                    // this.wm.watchRotation(new WindowManagerWrapper.RotationWatcher() { ... });
                    Scanner in = new Scanner(socket.getInputStream());
                    while (in.hasNextLine()) {
                        System.out.println(in.nextLine());
                    }
                    System.out.println("@" + this.socketName + " client connection closed");
                    socket.close();
                } catch (Exception e) {
                    e.printStackTrace();
                    System.out.println("@" + this.socketName + " client connection closed");
                    socket.close();
                }
            } catch (IOException e2) {
            }
        } catch (Throwable th) {
            try {
                System.out.println("@" + this.socketName + " client connection closed");
                socket.close();
            } catch (IOException e3) {
            }
            throw th;
        }
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        try {
            LocalServerSocket serverSocket = new LocalServerSocket(this.socketName);
            while (true) {
                final LocalSocket socket = serverSocket.accept();
                final PrintWriter writer = new PrintWriter(socket.getOutputStream());
                new Thread("RotationAgent-client") { // from class: com.github.uiautomator.RotationAgent$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        try {
                            writer.println(RotationAgent.this.wm.getRotation() * 90);
                            writer.flush();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }.start();
                new Thread(new Runnable() { // from class: com.github.uiautomator.RotationAgent$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        // this.f$0.m14x6716c3e9(writer, socket);
                    }
                }).start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws IOException {
        try {
            RotationAgent agent = new RotationAgent("rotation");
            agent.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

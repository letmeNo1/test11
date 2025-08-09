package com.github.uiautomator;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.github.uiautomator.monitor.AbstractMonitor;
import com.github.uiautomator.monitor.HttpPostNotifier;
import com.github.uiautomator.monitor.WifiMonitor;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes6.dex */
public class Service extends android.app.Service {
    public static final String ACTION_START = "com.github.uiautomator.ACTION_START";
    public static final String ACTION_STOP = "com.github.uiautomator.ACTION_STOP";
    private static final int NOTIFICATION_ID = 1;
    private static final String TAG = "UIAService";
    private NotificationCompat.Builder builder;
    private List<AbstractMonitor> monitors = new ArrayList();

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    private String createNotificationChannel(String channelId, String channelName) {
        NotificationChannel chan = new NotificationChannel(channelId, channelName, 0);
        chan.setLightColor(-16776961);
        chan.setLockscreenVisibility(0);
        NotificationManager service = (NotificationManager) getSystemService("notification");
        service.createNotificationChannel(chan);
        return channelId;
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        Intent notificationIntent = new Intent(this, (Class<?>) MainActivity.class);
        String channelId = JsonProperty.USE_DEFAULT_NAME;
        if (Build.VERSION.SDK_INT >= 26) {
            channelId = createNotificationChannel("monitor service", "Monitor Service");
        }
        NotificationCompat.Builder when = new NotificationCompat.Builder(this, channelId).setSmallIcon(R.drawable.ic_notification).setTicker(getString(R.string.monitor_service_ticker)).setContentTitle(getString(R.string.monitor_service_title)).setContentText(getString(R.string.monitor_service_text)).setContentIntent(PendingIntent.getActivity(this, 1, notificationIntent, 167772160)).setWhen(System.currentTimeMillis());
        this.builder = when;
        Notification notification = when.build();
        startForeground(1, notification);
        HttpPostNotifier notifier = new HttpPostNotifier("http://127.0.0.1:7912");
        getApplicationContext();
        addMonitor(new WifiMonitor(this, notifier));
    }

    public void setNotificationContentText(String text) {
        this.builder.setContentText(text);
        NotificationManager nm = (NotificationManager) getSystemService("notification");
        nm.notify(1, this.builder.build());
    }

    @Override // android.app.Service
    public void onDestroy() {
        super.onDestroy();
        Log.i(TAG, "Stopping service");
        removeAllMonitor();
        Log.i(TAG, "unregister all watchers");
        stopForeground(true);
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        Log.i(TAG, "On StartCommand");
        String action = intent.getAction();
        if (ACTION_START.equals(action)) {
            Log.i(TAG, "Receive start-service action, but ignore it");
            return 2;
        }
        if (ACTION_STOP.equals(action)) {
            stopSelf();
            return 2;
        }
        return 2;
    }

    @Override // android.app.Service, android.content.ComponentCallbacks
    public void onLowMemory() {
        Log.w(TAG, "Low memory");
    }

    private void addMonitor(AbstractMonitor monitor) {
        this.monitors.add(monitor);
    }

    private void removeAllMonitor() {
        for (AbstractMonitor monitor : this.monitors) {
            Log.i(TAG, "Unregister: " + monitor.toString());
            monitor.unregister();
        }
    }
}

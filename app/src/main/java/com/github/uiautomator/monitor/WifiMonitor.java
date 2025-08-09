package com.github.uiautomator.monitor;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.util.Log;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.github.uiautomator.R;
import com.github.uiautomator.Service;

/* loaded from: classes4.dex */
public class WifiMonitor extends AbstractMonitor {
    private static final String TAG = "WifiMonitor";
    private BroadcastReceiver receiver;

    public WifiMonitor(Context context, HttpPostNotifier notifier) {
        super(context, notifier);
    }

    @Override // com.github.uiautomator.monitor.AbstractMonitor
    public void init() {
        Log.i(TAG, "Wifi monitor init");
        this.receiver = new BroadcastReceiver() { // from class: com.github.uiautomator.monitor.WifiMonitor.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                NetworkInfo info;
                if ("android.net.wifi.STATE_CHANGE".equals(intent.getAction())) {
                    int wifiState = intent.getIntExtra("wifi_state", 0);
                    switch (wifiState) {
                        case 0:
                        case 1:
                            WifiMonitor wifiMonitor = WifiMonitor.this;
                            wifiMonitor.report(wifiMonitor.notifier, "wifi");
                            WifiMonitor wifiMonitor2 = WifiMonitor.this;
                            wifiMonitor2.report(wifiMonitor2.notifier, WifiMonitor.this.new WifiInfos(false, JsonProperty.USE_DEFAULT_NAME).toString());
                            break;
                    }
                }
                if ("android.net.conn.CONNECTIVITY_CHANGE".equals(intent.getAction()) && (info = (NetworkInfo) intent.getParcelableExtra("networkInfo")) != null && NetworkInfo.State.CONNECTED == info.getState() && info.isAvailable()) {
                    WifiManager wifi = (WifiManager) ((Service) context).getSystemService("wifi");
                    WifiInfo wInfo = wifi.getConnectionInfo();
                    WifiMonitor wifiMonitor3 = WifiMonitor.this;
                    wifiMonitor3.report(wifiMonitor3.notifier, WifiMonitor.this.new WifiInfos(true, wInfo.getSSID()).toString());
                }
                WifiManager wifiManager = (WifiManager) context.getSystemService("wifi");
                int ip = wifiManager.getConnectionInfo().getIpAddress();
                String ipStr = (ip & 255) + "." + ((ip >> 8) & 255) + "." + ((ip >> 16) & 255) + "." + ((ip >> 24) & 255);
                ((Service) context).setNotificationContentText(context.getString(R.string.monitor_service_text) + " " + ipStr);
            }
        };
    }

    @Override // com.github.uiautomator.monitor.AbstractMonitor
    public void register() {
        Log.i(TAG, "Wifi monitor starting");
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.net.wifi.STATE_CHANGE");
        filter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        this.context.registerReceiver(this.receiver, filter);
    }

    @Override // com.github.uiautomator.monitor.AbstractMonitor
    public void unregister() {
        if (this.receiver != null) {
            this.context.unregisterReceiver(this.receiver);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void report(HttpPostNotifier notifier, String content) {
        notifier.Notify("/info/wifi", content);
    }

    class WifiInfos {
        private String ssid;
        private boolean wifiStatus;

        public WifiInfos(boolean wifiStatus, String ssid) {
            this.wifiStatus = false;
            this.ssid = JsonProperty.USE_DEFAULT_NAME;
            this.wifiStatus = wifiStatus;
            this.ssid = ssid;
        }

        public String toString() {
            return "{wifiStatus:" + this.wifiStatus + ",ssid:" + this.ssid + "}";
        }
    }
}

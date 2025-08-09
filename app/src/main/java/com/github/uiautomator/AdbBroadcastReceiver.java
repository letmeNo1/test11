package com.github.uiautomator;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/* loaded from: classes6.dex */
public class AdbBroadcastReceiver extends BroadcastReceiver {
    private static final String TAG = "MockGPSReceiver";
    private MockLocationProvider mockGPS;
    private MockLocationProvider mockWifi;

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) throws NumberFormatException {
        if (!intent.getAction().equals("stop.mock")) {
            this.mockGPS = new MockLocationProvider("gps", context);
            this.mockWifi = new MockLocationProvider("network", context);
            double lat = Double.parseDouble(intent.getStringExtra("lat") != null ? intent.getStringExtra("lat") : "0");
            double lon = Double.parseDouble(intent.getStringExtra("lon") != null ? intent.getStringExtra("lon") : "0");
            double alt = Double.parseDouble(intent.getStringExtra("alt") != null ? intent.getStringExtra("alt") : "0");
            float accurate = Float.parseFloat(intent.getStringExtra("accurate") != null ? intent.getStringExtra("accurate") : "0");
            Log.i(TAG, String.format("setting mock to Latitude=%f, Longitude=%f Altitude=%f Accuracy=%f", Double.valueOf(lat), Double.valueOf(lon), Double.valueOf(alt), Float.valueOf(accurate)));
            this.mockGPS.pushLocation(lat, lon, alt, accurate);
            this.mockWifi.pushLocation(lat, lon, alt, accurate);
            return;
        }
        MockLocationProvider mockLocationProvider = this.mockGPS;
        if (mockLocationProvider != null) {
            mockLocationProvider.shutdown();
        }
        MockLocationProvider mockLocationProvider2 = this.mockWifi;
        if (mockLocationProvider2 != null) {
            mockLocationProvider2.shutdown();
        }
    }
}

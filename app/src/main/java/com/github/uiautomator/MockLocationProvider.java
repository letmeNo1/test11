package com.github.uiautomator;

import android.content.Context;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.SystemClock;

/* loaded from: classes6.dex */
class MockLocationProvider {
    private Context ctx;
    private String providerName;

    MockLocationProvider(String name, Context ctx) {
        this.providerName = name;
        this.ctx = ctx;
        LocationManager lm = (LocationManager) ctx.getSystemService("location");
        lm.addTestProvider(this.providerName, false, false, false, false, false, true, true, 0, 5);
        lm.setTestProviderEnabled(this.providerName, true);
    }

    void pushLocation(double lat, double lon, double alt, float accuracy) {
        LocationManager lm = (LocationManager) this.ctx.getSystemService("location");
        Location mockLocation = new Location(this.providerName);
        mockLocation.setLatitude(lat);
        mockLocation.setLongitude(lon);
        mockLocation.setAltitude(alt);
        mockLocation.setTime(System.currentTimeMillis());
        mockLocation.setAccuracy(accuracy);
        if (Build.VERSION.SDK_INT >= 17) {
            mockLocation.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
        }
        lm.setTestProviderLocation(this.providerName, mockLocation);
    }

    void shutdown() {
        LocationManager lm = (LocationManager) this.ctx.getSystemService("location");
        lm.removeTestProvider(this.providerName);
    }
}

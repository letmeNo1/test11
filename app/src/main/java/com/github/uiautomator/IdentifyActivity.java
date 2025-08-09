package com.github.uiautomator;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.internal.view.SupportMenu;
import androidx.core.os.EnvironmentCompat;
import androidx.core.view.ViewCompat;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/* loaded from: classes6.dex */
public class IdentifyActivity extends Activity {
    public static final String ACTION_IDENTITY = "com.github.uiautomator.ACTION_IDENTIFY";
    public static final String EXTRA_SERIAL = "serial";
    private static final String TAG = "IdentityActivity";

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        try {
            super.onCreate(savedInstanceState);
            Intent intent = getIntent();
            LinearLayout layout = new LinearLayout(this);
            layout.setKeepScreenOn(true);
            layout.setOrientation(1);
            layout.setLayoutParams(new LinearLayout.LayoutParams(-1, -1));
            Bundle extras = intent.getExtras();
            String activityTheme = "BLACK";
            if (extras != null && extras.getString("theme") != null) {
                activityTheme = extras.getString("theme").toUpperCase();
            }
            Log.i(TAG, "theme " + activityTheme);
            Float brightness = Float.valueOf(0.1f);
            Integer backgroundColor = Integer.valueOf(ViewCompat.MEASURED_STATE_MASK);
            if ("RED".equals(activityTheme)) {
                backgroundColor = Integer.valueOf(SupportMenu.CATEGORY_MASK);
                brightness = Float.valueOf(1.0f);
            }
            layout.setBackgroundColor(backgroundColor.intValue());
            layout.setPadding(16, 16, 16, 16);
            layout.setGravity(17);
            TelephonyManager tm = (TelephonyManager) getSystemService("phone");
            String serial = intent.getStringExtra(EXTRA_SERIAL);
            if (serial == null) {
                serial = getProperty("ro.serialno", EnvironmentCompat.MEDIA_UNKNOWN);
            }
            layout.addView(createLabel("SERIAL"));
            layout.addView(createData(serial));
            layout.addView(createLabel("MODEL"));
            layout.addView(createData(getProperty("ro.product.model", EnvironmentCompat.MEDIA_UNKNOWN)));
            layout.addView(createLabel("VERSION"));
            layout.addView(createData(Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ")"));
            layout.addView(createLabel("OPERATOR"));
            layout.addView(createData(tm.getSimOperatorName()));
            requestWindowFeature(1);
            ensureVisibility(brightness);
            setContentView(layout);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private View createLabel(String text) {
        TextView titleView = new TextView(this);
        titleView.setGravity(17);
        titleView.setTextColor(Color.parseColor("#c1272d"));
        titleView.setTextSize(16.0f);
        titleView.setText(text);
        return titleView;
    }

    private View createData(String text) {
        TextView dataView = new TextView(this);
        dataView.setGravity(17);
        dataView.setTextColor(-1);
        dataView.setTextSize(24.0f);
        dataView.setText(text);
        return dataView;
    }

    private void ensureVisibility(Float brightness) {
        Window window = getWindow();
        window.addFlags(2097152);
        window.addFlags(4194304);
        unlock();
        WindowManager.LayoutParams params = window.getAttributes();
        params.screenBrightness = brightness.floatValue();
        window.setAttributes(params);
    }

    private String getProperty(String name, String defaultValue) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        try {
            try {
                Class<?> SystemProperties = Class.forName("android.os.SystemProperties");
                try {
                    Method get = SystemProperties.getMethod("get", String.class, String.class);
                    return (String) get.invoke(SystemProperties, name, defaultValue);
                } catch (NoSuchMethodException e) {
                    Method get2 = SystemProperties.getMethod("get", String.class);
                    return (String) get2.invoke(SystemProperties, name);
                }
            } catch (ClassNotFoundException e2) {
                Log.e(TAG, "Class.forName() failed", e2);
                return defaultValue;
            } catch (IllegalAccessException e3) {
                Log.e(TAG, "invoke() failed", e3);
                return defaultValue;
            } catch (InvocationTargetException e4) {
                Log.e(TAG, "invoke() failed", e4);
                return defaultValue;
            }
        } catch (NoSuchMethodException e5) {
            Log.e(TAG, "getMethod() failed", e5);
            return defaultValue;
        }
    }

    private void unlock() {
        KeyguardManager keyguardManager = (KeyguardManager) getSystemService("keyguard");
        keyguardManager.newKeyguardLock("InputService/Unlock").disableKeyguard();
    }
}

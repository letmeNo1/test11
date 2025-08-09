package com.github.uiautomator;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.text.format.Formatter;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.github.uiautomator.util.Permissons4App;

/* loaded from: classes6.dex */
public class MainActivity extends Activity {
    private static final int REQUEST_IGNORE_BATTERY_OPTIMIZATIONS = 1001;
    private final String TAG = "ATXMainActivity";
    private FloatView floatView;
    private TextView textViewIP;
    private TextView tvInStorage;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Button btnFinish = (Button) findViewById(R.id.btn_finish);
        btnFinish.setOnClickListener(new View.OnClickListener() { // from class: com.github.uiautomator.MainActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                // this.f$0.m10lambda$onCreate$0$comgithubuiautomatorMainActivity(view);
            }
        });
        Button btnIdentify = (Button) findViewById(R.id.btn_identify);
        btnIdentify.setOnClickListener(new View.OnClickListener() { // from class: com.github.uiautomator.MainActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                // this.f$0.m11lambda$onCreate$1$comgithubuiautomatorMainActivity(view);
            }
        });
        findViewById(R.id.accessibility).setOnClickListener(new View.OnClickListener() { // from class: com.github.uiautomator.MainActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                // this.f$0.m12lambda$onCreate$2$comgithubuiautomatorMainActivity(view);
            }
        });
        findViewById(R.id.development_settings).setOnClickListener(new View.OnClickListener() { // from class: com.github.uiautomator.MainActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                // this.f$0.m13lambda$onCreate$3$comgithubuiautomatorMainActivity(view);
            }
        });
        Intent intent = getIntent();
        boolean isHide = intent.getBooleanExtra("hide", false);
        if (isHide) {
            Log.i("ATXMainActivity", "launch args hide:true, move to background");
            moveTaskToBack(true);
        }
        this.textViewIP = (TextView) findViewById(R.id.ip_address);
        this.tvInStorage = (TextView) findViewById(R.id.in_storage);
        String[] permissions = {"android.permission.ACCESS_COARSE_LOCATION", "android.permission.READ_PHONE_STATE", "android.permission.READ_PHONE_NUMBERS", "android.permission.READ_SMS", "android.permission.RECEIVE_SMS"};
        Permissons4App.initPermissions(this, permissions);
        TextView viewVersion = (TextView) findViewById(R.id.app_version);
        try {
            viewVersion.setText("version: " + getAppVersionName());
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            viewVersion.setText("version: unknown");
        }
    }

    /* renamed from: lambda$onCreate$0$com-github-uiautomator-MainActivity, reason: not valid java name */
    /* synthetic */ void m10lambda$onCreate$0$comgithubuiautomatorMainActivity(View view) {
        stopService(new Intent(this, (Class<?>) Service.class));
        finish();
    }

    /* renamed from: lambda$onCreate$1$com-github-uiautomator-MainActivity, reason: not valid java name */
    /* synthetic */ void m11lambda$onCreate$1$comgithubuiautomatorMainActivity(View v) {
        Intent intent = new Intent(this, (Class<?>) IdentifyActivity.class);
        Bundle bundle = new Bundle();
        bundle.putString("theme", "RED");
        intent.putExtras(bundle);
        startActivity(intent);
    }

    /* renamed from: lambda$onCreate$2$com-github-uiautomator-MainActivity, reason: not valid java name */
    /* synthetic */ void m12lambda$onCreate$2$comgithubuiautomatorMainActivity(View v) {
        startActivity(new Intent("android.settings.ACCESSIBILITY_SETTINGS"));
    }

    /* renamed from: lambda$onCreate$3$com-github-uiautomator-MainActivity, reason: not valid java name */
    /* synthetic */ void m13lambda$onCreate$3$comgithubuiautomatorMainActivity(View v) {
        startActivity(new Intent("android.settings.APPLICATION_DEVELOPMENT_SETTINGS"));
    }

    private String getAppVersionName() throws PackageManager.NameNotFoundException {
        try {
            PackageInfo packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            return packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override // android.app.Activity
    protected void onStart() {
        super.onStart();
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        Permissons4App.handleRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    public void requestIgnoreBatteryOptimizations(View view) {
        Intent intent = new Intent();
        intent.setAction("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS");
        intent.setData(Uri.parse("package:" + getPackageName()));
        startActivityForResult(intent, 1001);
    }

    @Override // android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001) {
            Log.d("ATXMainActivity", "requestIgnoreBatteryOptimizations resultCode: " + resultCode);
            if (Build.VERSION.SDK_INT >= 23) {
                if (isIgnoringBatteryOptimizations()) {
                    showToast("requestIgnoreBatteryOptimizations success");
                } else {
                    showToast("requestIgnoreBatteryOptimizations failure");
                }
            }
        }
    }

    private boolean isIgnoringBatteryOptimizations() {
        PowerManager powerManager = (PowerManager) getSystemService("power");
        if (powerManager == null) {
            return false;
        }
        boolean isIgnoring = powerManager.isIgnoringBatteryOptimizations(getPackageName());
        return isIgnoring;
    }

    private void showToast(String message) {
        Toast.makeText(getApplicationContext(), message, 0).show();
    }

    public void showFloatWindow(View view) {
        // boolean floatEnabled = FloatWindowManager.getInstance().checkFloatPermission(this);
        if (this.floatView == null) {
            this.floatView = new FloatView(this);
        }
        this.floatView.show();
    }

    public void dismissFloatWindow(View view) {
        if (this.floatView != null) {
            Log.d("ATXMainActivity", "remove floatView immediate");
            this.floatView.hide();
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        // this.tvInStorage.setText(Formatter.formatFileSize(this, MemoryManager.getAvailableInternalMemorySize()) + "/" + Formatter.formatFileSize(this, MemoryManager.getTotalExternalMemorySize()));
        checkNetworkAddress(null);
    }

    public void checkNetworkAddress(View v) {
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService("wifi");
        int ip = wifiManager.getConnectionInfo().getIpAddress();
        String ipStr = (ip & 255) + "." + ((ip >> 8) & 255) + "." + ((ip >> 16) & 255) + "." + ((ip >> 24) & 255);
        this.textViewIP.setText(ipStr);
        this.textViewIP.setTextColor(-16776961);
    }

    @Override // android.app.Activity
    protected void onRestart() {
        super.onRestart();
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        moveTaskToBack(true);
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        Log.i("ATXMainActivity", "unbind service");
    }
}

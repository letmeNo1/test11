package com.github.uiautomator.util;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.util.Log;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

/* loaded from: classes4.dex */
public class Permissons4App {
    private static final int PERMISSION_REQUEST_CODE = 1000;
    private static final String TAG = Permissons4App.class.getSimpleName();

    public static void initPermissions(Activity activity, String[] permissions) {
        initPermissions(activity, permissions, 1000);
    }

    public static void initPermissions(Activity activity, String[] permissions, int requestCode) {
        if (Build.VERSION.SDK_INT >= 23) {
            if (isAllGranted(activity, permissions)) {
                Log.i(TAG, "Permissions all granted");
            } else {
                Log.i(TAG, "Request permissions");
                ActivityCompat.requestPermissions(activity, permissions, requestCode);
            }
        }
    }

    private static boolean isAllGranted(Context context, String[] permissions) {
        return checkPermissionAllGranted(context, permissions);
    }

    private static boolean checkPermissionAllGranted(Context context, String[] permissions) {
        for (String str : permissions) {
            if (ContextCompat.checkSelfPermission(context, str) != 0) {
                return false;
            }
        }
        return true;
    }

    public static void handleRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        handleRequestPermissionsResult(requestCode, permissions, grantResults, 1000);
    }

    public static void handleRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults, int customRequestCode) {
        if (requestCode == customRequestCode) {
            for (int i = 0; i < grantResults.length && grantResults[i] == 0; i++) {
            }
        }
    }
}

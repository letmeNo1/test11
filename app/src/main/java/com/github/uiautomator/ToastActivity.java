package com.github.uiautomator;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
// import com.android.permission.FloatWindowManager;  // 注释掉，这个包不存在
import com.fasterxml.jackson.annotation.JsonProperty;
import com.googlecode.jsonrpc4j.JsonRpcBasicServer;

/* loaded from: classes6.dex */
public class ToastActivity extends Activity {
    static final String TAG = "ToastActivity";
    private static FloatView floatView;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.i(TAG, "onCreate");
        Intent intent = getIntent();
        String message = intent.getStringExtra(JsonRpcBasicServer.ERROR_MESSAGE);
        if (message != null && !JsonProperty.USE_DEFAULT_NAME.equals(message)) {
            Toast.makeText(this, "openatx: " + message, 0).show();
        }
        String showFloat = intent.getStringExtra("showFloatWindow");
        Log.i(TAG, "showFloat: " + showFloat);
        // boolean floatEnabled = FloatWindowManager.getInstance().checkPermission(this);
        if ("true".equals(showFloat)) {
            getFloatView().show();
        } else if ("false".equals(showFloat)) {
            getFloatView().hide();
        }
        moveTaskToBack(true);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
    }

    private FloatView getFloatView() {
        if (floatView == null) {
            floatView = new FloatView(this);
        }
        return floatView;
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        moveTaskToBack(true);
    }
}

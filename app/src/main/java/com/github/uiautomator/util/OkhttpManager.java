package com.github.uiautomator.util;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;

/* loaded from: classes4.dex */
public class OkhttpManager {
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final String TAG = "OkhttpManager";
    private static volatile OkhttpManager singleton;
    private OkHttpClient client = new OkHttpClient();

    private OkhttpManager() {
    }

    public static OkhttpManager getSingleton() {
        if (singleton == null) {
            synchronized (OkhttpManager.class) {
                if (singleton == null) {
                    singleton = new OkhttpManager();
                }
            }
        }
        return singleton;
    }

    public void newCall(Request request, Callback callback) {
        this.client.newCall(request).enqueue(callback);
    }

    public void post(String url, String json, Callback callback) {
        RequestBody body = RequestBody.create(JSON, json);
        Request request = new Request.Builder().url(url).post(body).build();
        Call call = this.client.newCall(request);
        call.enqueue(callback);
    }

    public void delete(String url, String json, Callback callback) {
        RequestBody body = RequestBody.create(JSON, json);
        Request request = new Request.Builder().url(url).delete(body).build();
        Call call = this.client.newCall(request);
        call.enqueue(callback);
    }
}

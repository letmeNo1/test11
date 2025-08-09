package com.github.uiautomator.monitor;

import com.github.uiautomator.util.OkhttpManager;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/* loaded from: classes4.dex */
public class HttpPostNotifier {
    private OkhttpManager okhttpManager = OkhttpManager.getSingleton();
    private String reportUrl;

    public HttpPostNotifier(String reportUrl) {
        this.reportUrl = reportUrl;
    }

    public void Notify(String baseUrl, String content) {
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), content);
        Notify(baseUrl, body);
    }

    public void Notify(String baseUrl, RequestBody body) {
        Request request = new Request.Builder().url(this.reportUrl + baseUrl).post(body).build();
        this.okhttpManager.newCall(request, new Callback() { // from class: com.github.uiautomator.monitor.HttpPostNotifier.1
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
            }
        });
    }
}

package com.github.uiautomator.monitor;

import android.content.Context;

/* loaded from: classes4.dex */
public abstract class AbstractMonitor {
    Context context;
    HttpPostNotifier notifier;

    public abstract void init();

    public abstract void register();

    public abstract void unregister();

    public AbstractMonitor(Context context, HttpPostNotifier notifier) {
        this.context = context;
        this.notifier = notifier;
        init();
        try {
            unregister();
        } catch (IllegalArgumentException e) {
        }
        register();
    }
}

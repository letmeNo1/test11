package com.wetest.uia2.exceptions;

import android.os.Build;

/* loaded from: classes7.dex */
public class NotImplementedException extends Exception {
    public NotImplementedException() {
        super("This method is not yet implemented in API level " + Build.VERSION.SDK_INT + ".");
    }

    public NotImplementedException(String method) {
        super(method + " is not yet implemented in API level " + Build.VERSION.SDK_INT + ".");
    }
}

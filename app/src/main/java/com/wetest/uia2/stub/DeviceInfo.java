package com.wetest.uia2.stub;

import android.os.Build;
import android.os.RemoteException;
import androidx.test.uiautomator.UiDevice;

/* loaded from: classes9.dex */
public class DeviceInfo {
    private String _currentPackageName;
    private int _displayHeight;
    private int _displayRotation;
    private int _displaySizeDpX;
    private int _displaySizeDpY;
    private int _displayWidth;
    private boolean _naturalOrientation;
    private String _productName;
    private boolean _screenOn;
    private int _sdkInt = Build.VERSION.SDK_INT;

    public static DeviceInfo getDeviceInfo() {
        return new DeviceInfo();
    }

    private DeviceInfo() {
        UiDevice ud = UiDevice.getInstance(null);
        this._currentPackageName = ud.getCurrentPackageName();
        this._displayWidth = ud.getDisplayWidth();
        this._displayHeight = ud.getDisplayHeight();
        this._displayRotation = ud.getDisplayRotation();
        this._productName = ud.getProductName();
        this._naturalOrientation = ud.isNaturalOrientation();
        this._displaySizeDpX = ud.getDisplaySizeDp().x;
        this._displaySizeDpY = ud.getDisplaySizeDp().y;
        try {
            this._screenOn = ud.isScreenOn();
        } catch (RemoteException e) {
            e.printStackTrace();
            Log.e(e.getMessage());
        }
    }

    public String getCurrentPackageName() {
        return this._currentPackageName;
    }

    public void setCurrentPackageName(String currentPackageName) {
        this._currentPackageName = currentPackageName;
    }

    public int getDisplayWidth() {
        return this._displayWidth;
    }

    public void setDisplayWidth(int displayWidth) {
        this._displayWidth = displayWidth;
    }

    public int getDisplayHeight() {
        return this._displayHeight;
    }

    public void setDisplayHeight(int displayHeight) {
        this._displayHeight = displayHeight;
    }

    public int getDisplayRotation() {
        return this._displayRotation;
    }

    public void setDisplayRotation(int displayRotation) {
        this._displayRotation = displayRotation;
    }

    public int getDisplaySizeDpX() {
        return this._displaySizeDpX;
    }

    public void setDisplaySizeDpX(int displaySizeDpX) {
        this._displaySizeDpX = displaySizeDpX;
    }

    public int getDisplaySizeDpY() {
        return this._displaySizeDpY;
    }

    public void setDisplaySizeDpY(int displaySizeDpY) {
        this._displaySizeDpY = displaySizeDpY;
    }

    public String getProductName() {
        return this._productName;
    }

    public void setProductName(String productName) {
        this._productName = productName;
    }

    public boolean isNaturalOrientation() {
        return this._naturalOrientation;
    }

    public void setNaturalOrientation(boolean naturalOrientation) {
        this._naturalOrientation = naturalOrientation;
    }

    public int getSdkInt() {
        return this._sdkInt;
    }

    public void setSdkInt(int sdkInt) {
        this._sdkInt = sdkInt;
    }

    public boolean getScreenOn() {
        return this._screenOn;
    }

    public void setScreenOn(boolean screenOn) {
        this._screenOn = screenOn;
    }
}

package com.wetest.uia2.stub;

/* loaded from: classes9.dex */
public class Point {
    private int _x;
    private int _y;

    public int getX() {
        return this._x;
    }

    public void setX(int x) {
        this._x = x;
    }

    public int getY() {
        return this._y;
    }

    public void setY(int y) {
        this._y = y;
    }

    public android.graphics.Point toPoint() {
        return new android.graphics.Point(this._x, this._y);
    }
}

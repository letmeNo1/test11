package com.wetest.uia2.stub;

/* loaded from: classes9.dex */
public class Rect {
    private int _bottom;
    private int _left;
    private int _right;
    private int _top;

    public static Rect from(android.graphics.Rect r) {
        Rect rect = new Rect();
        rect._top = r.top;
        rect._bottom = r.bottom;
        rect._left = r.left;
        rect._right = r.right;
        return rect;
    }

    public int getTop() {
        return this._top;
    }

    public void setTop(int top) {
        this._top = top;
    }

    public int getBottom() {
        return this._bottom;
    }

    public void setBottom(int bottom) {
        this._bottom = bottom;
    }

    public int getLeft() {
        return this._left;
    }

    public void setLeft(int left) {
        this._left = left;
    }

    public int getRight() {
        return this._right;
    }

    public void setRight(int right) {
        this._right = right;
    }

    public android.graphics.Rect toRect() {
        return new android.graphics.Rect(this._left, this._top, this._right, this._bottom);
    }
}

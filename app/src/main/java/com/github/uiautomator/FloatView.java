package com.github.uiautomator;

import android.content.Context;
import android.graphics.Point;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Interpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;

/* loaded from: classes6.dex */
public class FloatView extends FrameLayout {
    private static final String TAG = "FloatView";
    private Context context;
    private boolean isAnchoring;
    private boolean isShowing;
    private WindowManager.LayoutParams mParams;
    private float xDownInScreen;
    private float xInScreen;
    private float xInView;
    private float yDownInScreen;
    private float yInScreen;
    private float yInView;
    private WindowManager windowManager;

    public FloatView(Context context) {
        super(context);
        this.isAnchoring = false;
        this.isShowing = false;
        this.context = context;
        LayoutInflater.from(getContext());
        ImageView imageView = new ImageView(this.context);
        imageView.setImageResource(R.drawable.icon);
        Log.d(TAG, String.format("imageView size: %dx%d", Integer.valueOf(imageView.getWidth()), Integer.valueOf(imageView.getHeight())));
        addView(imageView);
        this.windowManager = (WindowManager) getContext().getSystemService("window");
    }

    public void show() {
        int mType;
        if (isShown()) {
            Log.i(TAG, "already shown");
            return;
        }
        Point size = new Point();
        this.windowManager.getDefaultDisplay().getSize(size);
        int screenWidth = size.x;
        int screenHeight = size.y;
        int minWidthHeight = size.x > size.y ? size.y : size.x;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams();
        params.packageName = this.context.getPackageName();
        params.width = -2;
        params.height = -2;
        params.flags = 65960;
        params.flags |= 16;
        params.flags &= -33;
        if (Build.VERSION.SDK_INT >= 26) {
            mType = 2038;
        } else {
            mType = 2010;
        }
        params.type = mType;
        params.format = 1;
        params.gravity = 51;
        params.width = minWidthHeight / 20;
        params.height = minWidthHeight / 20;
        params.x = (screenWidth - sideGap()) - params.width;
        params.y = (screenHeight / 3) * 2;
        params.alpha = 0.2f;
        setParams(params);
        this.windowManager.addView(this, params);
    }

    public void hide() {
        if (isShown()) {
            this.windowManager.removeView(this);
        }
    }

    private int dp2px(Context context, float dp) {
        float scale = context.getResources().getDisplayMetrics().density;
        return (int) ((dp * scale) + 0.5f);
    }

    public void setParams(WindowManager.LayoutParams params) {
        this.mParams = params;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        if (this.isAnchoring) {
            return true;
        }
        switch (event.getAction()) {
            case 0:
                this.xInView = event.getX();
                this.yInView = event.getY();
                this.xDownInScreen = event.getRawX();
                this.yDownInScreen = event.getRawY();
                this.xInScreen = event.getRawX();
                this.yInScreen = event.getRawY();
                return true;
            case 1:
                if (Math.abs(this.xDownInScreen - this.xInScreen) <= ViewConfiguration.get(getContext()).getScaledTouchSlop() && Math.abs(this.yDownInScreen - this.yInScreen) <= ViewConfiguration.get(getContext()).getScaledTouchSlop()) {
                    Toast.makeText(getContext(), "this float window is clicked", 0).show();
                } else {
                    anchorToSide();
                }
                return true;
            case 2:
                this.xInScreen = event.getRawX();
                this.yInScreen = event.getRawY();
                updateViewPosition();
                return true;
            default:
                return true;
        }
    }

    private int sideGap() {
        return dp2px(5.0f);
    }

    private void anchorToSide() {
        int xDistance;
        int yDistance;
        this.isAnchoring = true;
        Point size = new Point();
        this.windowManager.getDefaultDisplay().getSize(size);
        int screenWidth = size.x;
        int screenHeight = size.y;
        int middleX = this.mParams.x + (getWidth() / 2);
        int gap = sideGap();
        if (middleX <= (getWidth() / 2) + gap) {
            int xDistance2 = gap - this.mParams.x;
            xDistance = xDistance2;
        } else if (middleX <= screenWidth / 2) {
            int xDistance3 = gap - this.mParams.x;
            xDistance = xDistance3;
        } else if (middleX >= (screenWidth - (getWidth() / 2)) - gap) {
            int xDistance4 = ((screenWidth - this.mParams.x) - getWidth()) - gap;
            xDistance = xDistance4;
        } else {
            int xDistance5 = ((screenWidth - this.mParams.x) - getWidth()) - gap;
            xDistance = xDistance5;
        }
        if (this.mParams.y < gap) {
            int yDistance2 = gap - this.mParams.y;
            yDistance = yDistance2;
        } else if (this.mParams.y + getHeight() + gap >= screenHeight) {
            int yDistance3 = ((screenHeight - gap) - this.mParams.y) - getHeight();
            yDistance = yDistance3;
        } else {
            yDistance = 0;
        }
        Log.d(TAG, "xDistance  " + xDistance + "   yDistance" + yDistance);
        int animTime = Math.abs(xDistance) > Math.abs(yDistance) ? (int) ((xDistance / screenWidth) * 600.0f) : (int) ((yDistance / screenHeight) * 900.0f);
        post(new AnchorAnimRunnable(Math.abs(animTime), xDistance, yDistance, System.currentTimeMillis()));
    }

    public int dp2px(float dp) {
        float scale = getContext().getResources().getDisplayMetrics().density;
        return (int) ((dp * scale) + 0.5f);
    }

    private class AnchorAnimRunnable implements Runnable {
        private int animTime;
        private long currentStartTime;
        private Interpolator interpolator = new AccelerateDecelerateInterpolator();
        private int startX;
        private int startY;
        private int xDistance;
        private int yDistance;

        public AnchorAnimRunnable(int animTime, int xDistance, int yDistance, long currentStartTime) {
            this.animTime = animTime;
            this.currentStartTime = currentStartTime;
            this.xDistance = xDistance;
            this.yDistance = yDistance;
            this.startX = FloatView.this.mParams.x;
            this.startY = FloatView.this.mParams.y;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (System.currentTimeMillis() >= this.currentStartTime + this.animTime) {
                if (FloatView.this.mParams.x != this.startX + this.xDistance || FloatView.this.mParams.y != this.startY + this.yDistance) {
                    FloatView.this.mParams.x = this.startX + this.xDistance;
                    FloatView.this.mParams.y = this.startY + this.yDistance;
                    FloatView.this.windowManager.updateViewLayout(FloatView.this, FloatView.this.mParams);
                }
                FloatView.this.isAnchoring = false;
                return;
            }
            float delta = this.interpolator.getInterpolation((System.currentTimeMillis() - this.currentStartTime) / this.animTime);
            int xMoveDistance = (int) (this.xDistance * delta);
            int yMoveDistance = (int) (this.yDistance * delta);
            Log.d(FloatView.TAG, "delta:  " + delta + "  xMoveDistance  " + xMoveDistance + "   yMoveDistance  " + yMoveDistance);
            FloatView.this.mParams.x = this.startX + xMoveDistance;
            FloatView.this.mParams.y = this.startY + yMoveDistance;
            FloatView.this.windowManager.updateViewLayout(FloatView.this, FloatView.this.mParams);
            FloatView.this.postDelayed(this, 16L);
        }
    }

    private void updateViewPosition() {
        this.mParams.x = (int) (this.xInScreen - this.xInView);
        this.mParams.y = (int) (this.yInScreen - this.yInView);
        Log.d(TAG, "x  " + this.mParams.x + "   y  " + this.mParams.y);
        FloatView.this.windowManager.updateViewLayout(this, this.mParams);
    }
}

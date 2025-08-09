package com.github.uiautomator.compat;

import android.graphics.Point;
import android.os.RemoteException;
// import android.view.IRotationWatcher;  // 注释掉，这个类不存在
import com.github.uiautomator.util.InternalApi;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/* loaded from: classes7.dex */
public class WindowManagerWrapper {
    private RotationInjector rotationInjector;
    private Object windowManager = getWindowManager();

    private interface RotationInjector {
        void freezeRotation(int i);

        void thawRotation();
    }

    public interface RotationWatcher {
        void onRotationChanged(int i);
    }

    public WindowManagerWrapper() {
        try {
            this.rotationInjector = new FreezeThawRotationInjector();
        } catch (UnsupportedOperationException e) {
            this.rotationInjector = new SetRotationRotationInjector();
        }
    }

    public void freezeRotation(int rotation) {
        this.rotationInjector.freezeRotation(rotation);
    }

    public void thawRotation() {
        this.rotationInjector.thawRotation();
    }

    public Point getDisplaySize() throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Object displayManager = InternalApi.getSingleton("android.hardware.display.DisplayManagerGlobal");
        try {
            Object displayInfo = displayManager.getClass().getMethod("getDisplayInfo", Integer.TYPE).invoke(displayManager, 0);
            if (displayInfo != null) {
                Class<?> cls = displayInfo.getClass();
                int width = cls.getDeclaredField("logicalWidth").getInt(displayInfo);
                int height = cls.getDeclaredField("logicalHeight").getInt(displayInfo);
                int rotation = cls.getDeclaredField("rotation").getInt(displayInfo);
                if (rotation % 2 == 1) {
                    int width2 = width ^ height;
                    height ^= width2;
                    width = width2 ^ height;
                }
                return new Point(width, height);
            }
            return null;
        } catch (IllegalAccessException e) {
            e.printStackTrace();
            return null;
        } catch (NoSuchFieldException e2) {
            e2.printStackTrace();
            return null;
        } catch (NoSuchMethodException e3) {
            e3.printStackTrace();
            return null;
        } catch (InvocationTargetException e4) {
            e4.printStackTrace();
            return null;
        }
    }

    public int getRotation() throws NoSuchMethodException, SecurityException {
        try {
            Method getter = this.windowManager.getClass().getMethod("getDefaultDisplayRotation", new Class[0]);
            return ((Integer) getter.invoke(this.windowManager, new Object[0])).intValue();
        } catch (Exception e) {
            e.printStackTrace();
            try {
                Method getter2 = this.windowManager.getClass().getMethod("getRotation", new Class[0]);
                return ((Integer) getter2.invoke(this.windowManager, new Object[0])).intValue();
            } catch (Exception e2) {
                e2.printStackTrace();
                return 0;
            }
        }
    }

    // public Object watchRotation(final RotationWatcher watcher) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
    //     // 注释掉，IRotationWatcher 不存在
    //     return null;
    // }

    public static Object getWindowManager() {
        try {
            return InternalApi.getServiceAsInterface("window", "android.view.IWindowManager$Stub");
        } catch (Exception e) {
            throw new UnsupportedOperationException(e);
        }
    }

    private class FreezeThawRotationInjector implements RotationInjector {
        private Method freezeRotationInjector;
        private Method thawRotationInjector;

        public FreezeThawRotationInjector() {
            try {
                this.freezeRotationInjector = WindowManagerWrapper.this.windowManager.getClass().getMethod("freezeRotation", Integer.TYPE);
                this.thawRotationInjector = WindowManagerWrapper.this.windowManager.getClass().getMethod("thawRotation", new Class[0]);
            } catch (NoSuchMethodException e) {
                throw new UnsupportedOperationException("InputManagerEventInjector is not supported");
            }
        }

        @Override // com.github.uiautomator.compat.WindowManagerWrapper.RotationInjector
        public void freezeRotation(int rotation) {
            try {
                this.freezeRotationInjector.invoke(WindowManagerWrapper.this.windowManager, Integer.valueOf(rotation));
            } catch (ReflectiveOperationException e) {
                throw new UnsupportedOperationException(e);
            }
        }

        @Override // com.github.uiautomator.compat.WindowManagerWrapper.RotationInjector
        public void thawRotation() {
            try {
                this.thawRotationInjector.invoke(WindowManagerWrapper.this.windowManager, new Object[0]);
            } catch (ReflectiveOperationException e) {
                throw new UnsupportedOperationException(e);
            }
        }
    }

    private class SetRotationRotationInjector implements RotationInjector {
        private Method setRotationInjector;

        public SetRotationRotationInjector() {
            try {
                this.setRotationInjector = WindowManagerWrapper.this.windowManager.getClass().getMethod("setRotation", Integer.TYPE, Boolean.TYPE, Integer.TYPE);
            } catch (NoSuchMethodException e) {
                throw new UnsupportedOperationException("InputManagerEventInjector is not supported");
            }
        }

        @Override // com.github.uiautomator.compat.WindowManagerWrapper.RotationInjector
        public void freezeRotation(int rotation) {
            try {
                this.setRotationInjector.invoke(WindowManagerWrapper.this.windowManager, Integer.valueOf(rotation), true, 0);
            } catch (ReflectiveOperationException e) {
                throw new UnsupportedOperationException(e);
            }
        }

        @Override // com.github.uiautomator.compat.WindowManagerWrapper.RotationInjector
        public void thawRotation() {
            // 空实现
        }
    }
}

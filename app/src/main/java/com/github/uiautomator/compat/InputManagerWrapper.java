package com.github.uiautomator.compat;

import android.view.InputEvent;
import android.view.KeyEvent;
import com.github.uiautomator.util.InternalApi;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/* loaded from: classes7.dex */
public class InputManagerWrapper {
    private EventInjector eventInjector;
    private Object inputManager;
    private Object windowManager;

    private interface EventInjector {
        boolean injectInputEvent(InputEvent inputEvent);

        boolean injectKeyEvent(KeyEvent keyEvent);
    }

    public InputManagerWrapper() {
        try {
            this.eventInjector = new InputManagerEventInjector();
        } catch (ClassNotFoundException e) {
            try {
                this.eventInjector = new WindowManagerEventInjector();
            } catch (Exception e2) {
                throw new UnsupportedOperationException(e2);
            }
        }
    }

    public boolean injectKeyEvent(KeyEvent event) {
        return this.eventInjector.injectKeyEvent(event);
    }

    public boolean injectInputEvent(InputEvent event) {
        return this.eventInjector.injectInputEvent(event);
    }

    private class InputManagerEventInjector implements EventInjector {
        public static final int INJECT_INPUT_EVENT_MODE_ASYNC = 0;
        private Method injector;

        public InputManagerEventInjector() throws ClassNotFoundException, SecurityException {
            try {
                Object singleton = InternalApi.getSingleton("android.hardware.input.InputManager");
                // this.inputManager = singleton;
                this.injector = singleton.getClass().getMethod("injectInputEvent", InputEvent.class, Integer.TYPE);
            } catch (NoSuchMethodException e) {
                throw new UnsupportedOperationException("InputManagerEventInjector is not supported");
            }
        }

        @Override // com.github.uiautomator.compat.InputManagerWrapper.EventInjector
        public boolean injectKeyEvent(KeyEvent event) {
            return injectInputEvent(event);
        }

        @Override // com.github.uiautomator.compat.InputManagerWrapper.EventInjector
        public boolean injectInputEvent(InputEvent event) {
            // return InputManagerWrapper.this.inputManager.injectInputEvent(event, 0);
            return false;
        }
    }

    private class WindowManagerEventInjector implements EventInjector {
        private Method keyInjector;

        public WindowManagerEventInjector() {
            try {
                Object windowManager = WindowManagerWrapper.getWindowManager();
                // this.windowManager = windowManager;
                this.keyInjector = windowManager.getClass().getMethod("injectKeyEvent", KeyEvent.class, Boolean.TYPE);
            } catch (NoSuchMethodException e) {
                e.printStackTrace();
                throw new UnsupportedOperationException("WindowManagerEventInjector is not supported");
            }
        }

        @Override // com.github.uiautomator.compat.InputManagerWrapper.EventInjector
        public boolean injectKeyEvent(KeyEvent event) {
            // return InputManagerWrapper.this.windowManager.injectKeyEvent(event, false);
            return false;
        }

        @Override // com.github.uiautomator.compat.InputManagerWrapper.EventInjector
        public boolean injectInputEvent(InputEvent event) {
            return false;
        }
    }
}

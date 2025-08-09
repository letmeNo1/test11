package com.github.uiautomator.util;

import android.os.IBinder;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/* loaded from: classes4.dex */
public class InternalApi {
    public static boolean hasService(String name) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        try {
            Class<?> ServiceManager = Class.forName("android.os.ServiceManager");
            Method getService = ServiceManager.getMethod("getService", String.class);
            return getService.invoke(null, name) != null;
        } catch (ClassNotFoundException e) {
            return false;
        } catch (IllegalAccessException e2) {
            return false;
        } catch (NoSuchMethodException e3) {
            return false;
        } catch (InvocationTargetException e4) {
            return false;
        }
    }

    public static Object getServiceBinder(String name) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        try {
            Class<?> ServiceManager = Class.forName("android.os.ServiceManager");
            Method getService = ServiceManager.getMethod("getService", String.class);
            return getService.invoke(null, name);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        } catch (IllegalAccessException e2) {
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

    public static Object getServiceAsInterface(String serviceName, String interfaceClass) throws NoSuchMethodException, SecurityException, ClassNotFoundException {
        try {
            Object serviceBinder = getServiceBinder(serviceName);
            Class<?> Stub = Class.forName(interfaceClass);
            Method asInterface = Stub.getMethod("asInterface", IBinder.class);
            return asInterface.invoke(null, serviceBinder);
        } catch (ClassNotFoundException e) {
            throw new UnsupportedOperationException("Unsupported service " + serviceName + ": " + e.getMessage());
        } catch (IllegalAccessException e2) {
            throw new UnsupportedOperationException("Unsupported service " + serviceName + ": " + e2.getMessage());
        } catch (NoSuchMethodException e3) {
            throw new UnsupportedOperationException("Unsupported service " + serviceName + ": " + e3.getMessage());
        } catch (InvocationTargetException e4) {
            throw new UnsupportedOperationException("Unsupported service " + serviceName + ": " + e4.getMessage());
        }
    }

    public static Object getSingleton(String className) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        try {
            Class<?> aClass = Class.forName(className);
            Method getInstance = aClass.getMethod("getInstance", new Class[0]);
            return getInstance.invoke(null, new Object[0]);
        } catch (ClassNotFoundException e) {
            throw new UnsupportedOperationException("Unsupported singleton " + className + ": " + e.getMessage());
        } catch (IllegalAccessException e2) {
            throw new UnsupportedOperationException("Unsupported singleton " + className + ": " + e2.getMessage());
        } catch (NoSuchMethodException e3) {
            throw new UnsupportedOperationException("Unsupported singleton " + className + ": " + e3.getMessage());
        } catch (InvocationTargetException e4) {
            throw new UnsupportedOperationException("Unsupported singleton " + className + ": " + e4.getMessage());
        }
    }
}

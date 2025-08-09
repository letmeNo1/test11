package com.genymobile.scrcpy;

/* loaded from: classes2.dex */
public final class DisplayInfo {
    public static final int FLAG_SUPPORTS_PROTECTED_BUFFERS = 1;
    private final int displayId;
    private final int flags;
    private final int layerStack;
    private final int rotation;
    private final Size size;

    public DisplayInfo(int displayId, Size size, int rotation, int layerStack, int flags) {
        this.displayId = displayId;
        this.size = size;
        this.rotation = rotation;
        this.layerStack = layerStack;
        this.flags = flags;
    }

    public int getDisplayId() {
        return this.displayId;
    }

    public Size getSize() {
        return this.size;
    }

    public int getRotation() {
        return this.rotation;
    }

    public int getLayerStack() {
        return this.layerStack;
    }

    public int getFlags() {
        return this.flags;
    }
}

package com.github.uiautomator;

import android.graphics.Bitmap;
import android.graphics.Rect;
import android.media.MediaCodec;
import android.media.MediaCrypto;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import android.view.Surface;
import com.fasterxml.jackson.annotation.JsonProperty;
import fi.iki.elonen.NanoHTTPD;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.util.Map;

/* loaded from: classes6.dex */
public class ScreenHttpServer extends NanoHTTPD {
    private static final String MIME_TYPE = "video/avc";
    private static final String TAG = "ScreenHttpServer";
    protected static final int TIMEOUT_USEC = 10000;
    private boolean landscape;
    private int mHeight;
    private int mWidth;
    private Method rCloseTransaction;
    private Method rCreateDisplay;
    private Method rDestroyDisplay;
    private Method rOpenTransaction;
    private Boolean recording;
    private Class surfaceControl;

    public ScreenHttpServer(int port) {
        super(port);
        this.mWidth = 1080;
        this.mHeight = 1920;
        this.landscape = false;
        this.recording = false;
    }

    public void initialize() throws Exception {
        this.surfaceControl = Class.forName("android.view.SurfaceControl");
        // Method rScreenshot = this.surfaceControl.getDeclaredMethod("screenshot", Integer.TYPE, Integer.TYPE);
        // Bitmap bmp = (Bitmap) rScreenshot.invoke(null, 0, 0);
        this.mWidth = 1080;
        this.mHeight = 1920;
        this.landscape = false;
        System.out.println("System info:\n" + String.format("\tSDK: %d\n\tDisplay: %dx%d", Integer.valueOf(Build.VERSION.SDK_INT), Integer.valueOf(this.mWidth), Integer.valueOf(this.mHeight)));
        if (Build.VERSION.SDK_INT < 21) {
            System.out.println("Screenrecord require SDK >= 21");
        }
    }

    @Override // fi.iki.elonen.NanoHTTPD
    public NanoHTTPD.Response serve(String uri, NanoHTTPD.Method method, Map<String, String> headers, Map<String, String> params, Map<String, String> files) {
        Log.d(TAG, String.format("URI: %s, Method: %s, params, %s, files: %s", uri, method, params, files));
        try {
            if ("/stop".equals(uri)) {
                stop();
                return newFixedLengthResponse("Server stopped");
            }
            if ("/screenshot".equals(uri)) {
                return handleGetScreenshot();
            }
            if ("/screenrecord".equals(uri) && NanoHTTPD.Method.POST == method) {
                return handlePostScreenrecord(params);
            }
            if ("/screenrecord".equals(uri) && NanoHTTPD.Method.PUT == method) {
                return handlePutScreenrecord();
            }
            return newFixedLengthResponse("404 Not found");
        } catch (Exception ex) {
            ex.printStackTrace();
            System.out.println("Internal Error: " + ex.getMessage());
            return newFixedLengthResponse(NanoHTTPD.Response.Status.INTERNAL_ERROR, NanoHTTPD.MIME_PLAINTEXT, ex.getMessage());
        }
    }

    private NanoHTTPD.Response handleGetScreenshot() {
        try {
            // Method rScreenshot = this.surfaceControl.getDeclaredMethod("screenshot", Integer.TYPE, Integer.TYPE);
            // Bitmap bmp = (Bitmap) rScreenshot.invoke(null, 0, 0);
            Bitmap bmp = takeScreenshot();
            ByteArrayOutputStream bout = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, 75, bout);
            bmp.recycle();
            return newChunkedResponse(NanoHTTPD.Response.Status.OK, "image/jpeg", new ByteArrayInputStream(bout.toByteArray()));
        } catch (Exception e) {
            e.printStackTrace();
            return newFixedLengthResponse("Screenshot exception: " + e.toString());
        }
    }

    private Bitmap takeScreenshot() throws Exception {
        try {
            // Method rScreenshot = this.surfaceControl.getDeclaredMethod("screenshot", Integer.TYPE, Integer.TYPE);
            // Bitmap bmp = (Bitmap) rScreenshot.invoke(null, 0, 0);
            // 临时返回一个空的 Bitmap
            Bitmap bmp = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888);
            this.mWidth = bmp.getWidth();
            this.mHeight = bmp.getHeight();
            return bmp;
        } catch (Exception e) {
            throw new Exception("Failed to take screenshot", e);
        }
    }

    /* JADX WARN: Type inference failed for: r2v2, types: [com.github.uiautomator.ScreenHttpServer$1] */
    private NanoHTTPD.Response handlePostScreenrecord(Map<String, String> params) throws Exception {
        if (Build.VERSION.SDK_INT < 21) {
            return newFixedLengthResponse("Screenrecord require SDK >= 21");
        }
        if (this.recording.booleanValue()) {
            return newFixedLengthResponse("Already started record!");
        }
        boolean z = true;
        this.recording = true;
        if (!"true".equals(params.get("landscape")) && !"1".equals(params.get("landscape"))) {
            z = false;
        }
        this.landscape = z;
        String videoPath = params.get("path");
        if (videoPath == null || JsonProperty.USE_DEFAULT_NAME.equals(videoPath)) {
            videoPath = "/sdcard/video.mp4";
        }
        new File(videoPath).delete();
        final MediaCodec avc = createAVC();
        final MediaMuxer muxer = new MediaMuxer(videoPath, 0);
        final String finalVideoPath = videoPath;
        new Thread("ScreenRecord") { // from class: com.github.uiautomator.ScreenHttpServer.1
            /* JADX WARN: Multi-variable type inference failed */
            /* JADX WARN: Type inference failed for: r0v0, types: [java.lang.String] */
            /* JADX WARN: Type inference failed for: r0v7, types: [com.github.uiautomator.ScreenHttpServer] */
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                PrintStream printStream;
                StringBuilder sb;
                String str = "> Recording finished, saved to ";
                IBinder virtualDisplay = null;
                try {
                    try {
                        virtualDisplay = ScreenHttpServer.this.createVirtualDisplay(avc);
                        System.out.println("> Recording started");
                        ScreenHttpServer.this.startRecording(avc, muxer);
                        printStream = System.out;
                        sb = new StringBuilder();
                    } catch (Exception e) {
                        e.printStackTrace();
                        printStream = System.out;
                        sb = new StringBuilder();
                    }
                    sb.append("> Recording finished, saved to ");
                    sb.append(finalVideoPath);
                    printStream.println(sb.toString());
                    // str = ScreenHttpServer.this;
                    // str.releaseRecording(avc, virtualDisplay, muxer);
                    try {
                        ScreenHttpServer.this.releaseRecording(avc, virtualDisplay, muxer);
                    } catch (Exception e2) {
                        e2.printStackTrace();
                    }
                } catch (Throwable th) {
                    System.out.println(str + finalVideoPath);
                    try {
                        ScreenHttpServer.this.releaseRecording(avc, virtualDisplay, muxer);
                    } catch (Exception e2) {
                        e2.printStackTrace();
                    }
                    throw th;
                }
            }
        }.start();
        return newFixedLengthResponse("OK");
    }

    private NanoHTTPD.Response handlePutScreenrecord() throws Exception {
        this.recording = false;
        return newFixedLengthResponse("OK");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startRecording(MediaCodec avc, MediaMuxer muxer) throws Exception {
        MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
        int track = -1;
        while (this.recording.booleanValue()) {
            try {
                int index = avc.dequeueOutputBuffer(bufferInfo, 10000L);
                if (index != -1) {
                    if (index == -2) {
                        if (track != -1) {
                            throw new RuntimeException("format changed twice");
                        }
                        MediaFormat format = avc.getOutputFormat();
                        System.out.println("Output format changed to " + format.toString());
                        track = muxer.addTrack(format);
                        muxer.start();
                    } else if (index >= 0) {
                        if (track == -1) {
                            throw new Exception("MediaCodec track index is not setted!");
                        }
                        ByteBuffer data = avc.getOutputBuffer(index);
                        if ((bufferInfo.flags & 2) != 0) {
                            System.out.println("ignoring BUFFER_FLAG_CODEC_CONFIG");
                            bufferInfo.size = 0;
                        }
                        if (bufferInfo.size == 0) {
                            System.out.println("Ignore data(size=0)");
                            data = null;
                        }
                        if (data != null) {
                            data.position(bufferInfo.offset);
                            data.limit(bufferInfo.offset + bufferInfo.size);
                            muxer.writeSampleData(track, data, bufferInfo);
                            avc.releaseOutputBuffer(index, false);
                        }
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public IBinder createVirtualDisplay(MediaCodec mediaCodec) throws Exception {
        try {
            // this.rCreateDisplay = this.surfaceControl.getDeclaredMethod("createDisplay", String.class, Boolean.TYPE);
            // this.rOpenTransaction = this.surfaceControl.getDeclaredMethod("openTransaction", new Class[0]);
            // this.rCloseTransaction = this.surfaceControl.getDeclaredMethod("closeTransaction", new Class[0]);
            // this.rDestroyDisplay = this.surfaceControl.getDeclaredMethod("destroyDisplay", IBinder.class);
            // IBinder mDisplay = (IBinder) this.rCreateDisplay.invoke(null, "UIAutomatorDisplay", false);
            // Method setDisplaySurface = this.surfaceControl.getDeclaredMethod("setDisplaySurface", IBinder.class, Surface.class);
            // Method setDisplayProjection = this.surfaceControl.getDeclaredMethod("setDisplayProjection", IBinder.class, Integer.TYPE, Rect.class, Rect.class);
            // Method setDisplayLayerStack = this.surfaceControl.getDeclaredMethod("setDisplayLayerStack", IBinder.class, Integer.TYPE);
            // this.rOpenTransaction.invoke(null, new Object[0]);
            // setDisplaySurface.invoke(null, mDisplay, surface);
            // setDisplayProjection.invoke(null, mDisplay, 0, getCurrentDisplayRect(), getCurrentDisplayRect());
            // setDisplayLayerStack.invoke(null, mDisplay, 0);
            // this.rCloseTransaction.invoke(null, new Object[0]);
            // this.rDestroyDisplay.invoke(null, bDisplay);
            Surface surface = mediaCodec.createInputSurface();
            mediaCodec.start();
            return null;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void releaseRecording(MediaCodec avc, IBinder bDisplay, MediaMuxer muxer) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        try {
            avc.stop();
            avc.release();
            // this.rDestroyDisplay.invoke(null, bDisplay);
            muxer.stop();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private MediaCodec createAVC() throws Exception {
        Rect display = getCurrentDisplayRect();
        MediaFormat format = MediaFormat.createVideoFormat(MIME_TYPE, display.width(), display.height());
        format.setInteger("color-format", 2130708361);
        format.setInteger("bitrate", 1500000);
        format.setInteger("frame-rate", 20);
        format.setInteger("i-frame-interval", 10);
        MediaCodec mMediaCodec = MediaCodec.createEncoderByType(MIME_TYPE);
        mMediaCodec.configure(format, (Surface) null, (MediaCrypto) null, 1);
        return mMediaCodec;
    }

    private Rect getCurrentDisplayRect() {
        if (this.landscape) {
            return new Rect(0, 0, this.mHeight, this.mWidth);
        }
        return new Rect(0, 0, this.mWidth, this.mHeight);
    }
}

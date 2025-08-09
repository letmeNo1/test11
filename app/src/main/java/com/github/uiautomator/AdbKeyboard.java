package com.github.uiautomator;

import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.inputmethodservice.InputMethodService;
import android.inputmethodservice.Keyboard;
import android.inputmethodservice.KeyboardView;
import android.util.Base64;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.googlecode.jsonrpc4j.JsonRpcBasicServer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/* loaded from: classes6.dex */
public class AdbKeyboard extends InputMethodService {
    private static final String TAG = "AdbKeyboard";
    private int imeAction;
    private KeyboardView inputView;
    private Keyboard keyboard;
    private BroadcastReceiver mReceiver = null;

    public enum KeyboardAction {
        ADB_KEYBOARD_SMART_ENTER,
        ADB_KEYBOARD_INPUT_TEXT,
        ADB_KEYBOARD_CLEAR_TEXT,
        ADB_KEYBOARD_SET_TEXT,
        ADB_KEYBOARD_INPUT_KEYCODE,
        ADB_KEYBOARD_EDITOR_CODE,
        ADB_KEYBOARD_GET_CLIPBOARD,
        ADB_KEYBOARD_HIDE,
        ADB_KEYBOARD_SHOW
    }

    @Override // android.inputmethodservice.InputMethodService
    public View onCreateInputView() {
        this.inputView = (KeyboardView) getLayoutInflater().inflate(R.layout.input, (ViewGroup) null);
        Keyboard keyboard = new Keyboard(this, R.xml.keyboard);
        this.keyboard = keyboard;
        this.inputView.setKeyboard(keyboard);
        this.inputView.setOnKeyboardActionListener(new MyKeyboardActionListener(this, null));
        return this.inputView;
    }

    @Override // android.inputmethodservice.InputMethodService, android.app.Service
    public void onCreate() {
        super.onCreate();
        Log.i(TAG, "Input created");
        if (this.mReceiver == null) {
            IntentFilter filter = new IntentFilter();
            for (KeyboardAction ka : KeyboardAction.values()) {
                filter.addAction(ka.toString());
            }
            InputMessageReceiver inputMessageReceiver = new InputMessageReceiver();
            this.mReceiver = inputMessageReceiver;
            registerReceiver(inputMessageReceiver, filter);
        }
    }

    @Override // android.inputmethodservice.InputMethodService, android.inputmethodservice.AbstractInputMethodService, android.app.Service
    public void onDestroy() {
        super.onDestroy();
        Log.i(TAG, "Input destroyed");
        BroadcastReceiver broadcastReceiver = this.mReceiver;
        if (broadcastReceiver != null) {
            unregisterReceiver(broadcastReceiver);
        }
    }

    @Override // android.inputmethodservice.InputMethodService
    public boolean onEvaluateFullscreenMode() {
        return false;
    }

    public class InputMessageReceiver extends BroadcastReceiver {
        public InputMessageReceiver() {
        }

        private String charSequenceToString(CharSequence input) {
            return input == null ? JsonProperty.USE_DEFAULT_NAME : input.toString();
        }

        private String getClipboardText(Context context) {
            ClipData cd;
            ClipboardManager cm = (ClipboardManager) context.getSystemService("clipboard");
            if (cm != null) {
                return (!cm.hasPrimaryClip() || (cd = cm.getPrimaryClip()) == null || cd.getItemCount() == 0) ? JsonProperty.USE_DEFAULT_NAME : charSequenceToString(cd.getItemAt(0).coerceToText(context));
            }
            Log.e(AdbKeyboard.TAG, "Cannot get an instance of ClipboardManager");
            return null;
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            try {
                String resultData = handleAction(context, intent);
                setResultCode(-1);
                setResultData(resultData);
            } catch (Exception ex) {
                setResult(0, "error:" + ex.getMessage(), null);
            }
        }

        public String handleAction(Context context, Intent intent) throws Exception {
            String action = intent.getAction();
            InputConnection ic = AdbKeyboard.this.getCurrentInputConnection();
            if (ic == null) {
                return action;
            }
            KeyboardAction keyAction = KeyboardAction.valueOf(action);
            Log.i(AdbKeyboard.TAG, "KeyboardAction received:" + keyAction);
            switch (AnonymousClass1.$SwitchMap$com$github$uiautomator$AdbKeyboard$KeyboardAction[keyAction.ordinal()]) {
                case 1:
                    String msgText = intent.getStringExtra("text");
                    if (msgText != null) {
                        AdbKeyboard.this.inputTextBase64(msgText);
                        return null;
                    }
                    return action;
                case 2:
                    int code = intent.getIntExtra(JsonRpcBasicServer.ERROR_CODE, -1);
                    if (code != -1) {
                        ic.sendKeyEvent(new KeyEvent(0, code));
                        return null;
                    }
                    return null;
                case 3:
                    AdbKeyboard.this.clearText();
                    return null;
                case 4:
                    String msgText2 = intent.getStringExtra("text");
                    if (msgText2 == null) {
                        msgText2 = JsonProperty.USE_DEFAULT_NAME;
                    }
                    ic.beginBatchEdit();
                    AdbKeyboard.this.clearText();
                    AdbKeyboard.this.inputTextBase64(msgText2);
                    ic.endBatchEdit();
                    return null;
                case 5:
                    int code2 = intent.getIntExtra(JsonRpcBasicServer.ERROR_CODE, -1);
                    if (code2 != -1) {
                        ic.performEditorAction(code2);
                        return null;
                    }
                    return null;
                case 6:
                    Log.i(AdbKeyboard.TAG, "Getting current clipboard content");
                    String clipboardContent = getClipboardText(context);
                    if (clipboardContent == null) {
                        throw new Exception("clipboard empty");
                    }
                    return Base64.encodeToString(clipboardContent.getBytes(StandardCharsets.UTF_8), 2);
                case 7:
                    AdbKeyboard.this.hideInputMethod(context);
                    return null;
                case 8:
                    AdbKeyboard.this.showInputMethod(context);
                    return null;
                case 9:
                    switch (AdbKeyboard.this.imeAction) {
                        case 1:
                        case 2:
                        case 3:
                        case 4:
                        case 5:
                        case 6:
                            ic.performEditorAction(AdbKeyboard.this.imeAction);
                            return AdbKeyboard.convertActionToString(AdbKeyboard.this.imeAction);
                        default:
                            ic.performEditorAction(66);
                            return "Enter";
                    }
                default:
                    return null;
            }
        }
    }

    /* renamed from: com.github.uiautomator.AdbKeyboard$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$github$uiautomator$AdbKeyboard$KeyboardAction;

        static {
            int[] iArr = new int[KeyboardAction.values().length];
            $SwitchMap$com$github$uiautomator$AdbKeyboard$KeyboardAction = iArr;
            try {
                iArr[KeyboardAction.ADB_KEYBOARD_INPUT_TEXT.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$com$github$uiautomator$AdbKeyboard$KeyboardAction[KeyboardAction.ADB_KEYBOARD_INPUT_KEYCODE.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$com$github$uiautomator$AdbKeyboard$KeyboardAction[KeyboardAction.ADB_KEYBOARD_CLEAR_TEXT.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                $SwitchMap$com$github$uiautomator$AdbKeyboard$KeyboardAction[KeyboardAction.ADB_KEYBOARD_SET_TEXT.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                $SwitchMap$com$github$uiautomator$AdbKeyboard$KeyboardAction[KeyboardAction.ADB_KEYBOARD_EDITOR_CODE.ordinal()] = 5;
            } catch (NoSuchFieldError e5) {
            }
            try {
                $SwitchMap$com$github$uiautomator$AdbKeyboard$KeyboardAction[KeyboardAction.ADB_KEYBOARD_GET_CLIPBOARD.ordinal()] = 6;
            } catch (NoSuchFieldError e6) {
            }
            try {
                $SwitchMap$com$github$uiautomator$AdbKeyboard$KeyboardAction[KeyboardAction.ADB_KEYBOARD_HIDE.ordinal()] = 7;
            } catch (NoSuchFieldError e7) {
            }
            try {
                $SwitchMap$com$github$uiautomator$AdbKeyboard$KeyboardAction[KeyboardAction.ADB_KEYBOARD_SHOW.ordinal()] = 8;
            } catch (NoSuchFieldError e8) {
            }
            try {
                $SwitchMap$com$github$uiautomator$AdbKeyboard$KeyboardAction[KeyboardAction.ADB_KEYBOARD_SMART_ENTER.ordinal()] = 9;
            } catch (NoSuchFieldError e9) {
            }
        }
    }

    @Override // android.inputmethodservice.InputMethodService
    public void onStartInputView(EditorInfo attribute, boolean restarting) {
        super.onStartInput(attribute, restarting);
        int i = attribute.imeOptions & 255;
        this.imeAction = i;
        String actionName = convertActionToString(i);
        Log.i(TAG, "imeAction: " + this.imeAction + " " + actionName);
        setEnterKeyLabel(actionName);
        this.inputView.invalidateAllKeys();
    }

    private void setEnterKeyLabel(String label) {
        List<Keyboard.Key> keys = this.keyboard.getKeys();
        for (Keyboard.Key key : keys) {
            if (key.codes[0] == -8) {
                key.label = label;
            }
        }
    }

    private class MyKeyboardActionListener implements KeyboardView.OnKeyboardActionListener {
        private MyKeyboardActionListener() {
        }

        /* synthetic */ MyKeyboardActionListener(AdbKeyboard x0, AnonymousClass1 x1) {
            this();
        }

        @Override // android.inputmethodservice.KeyboardView.OnKeyboardActionListener
        public void onPress(int i) {
        }

        @Override // android.inputmethodservice.KeyboardView.OnKeyboardActionListener
        public void onRelease(int i) {
        }

        @Override // android.inputmethodservice.KeyboardView.OnKeyboardActionListener
        public void onKey(int primaryCode, int[] keyCodes) {
            InputConnection ic = AdbKeyboard.this.getCurrentInputConnection();
            if (primaryCode == -3) {
                Log.d(AdbKeyboard.TAG, "Keyboard CANCEL not implemented");
                return;
            }
            if (primaryCode == -10) {
                AdbKeyboard.this.clearText();
                return;
            }
            if (primaryCode == -5) {
                AdbKeyboard.this.changeInputMethod();
                return;
            }
            if (primaryCode == -7) {
                ic.commitText(AdbKeyboard.this.randomString(1), 1);
                return;
            }
            if (primaryCode == -8) {
                ic.performEditorAction(AdbKeyboard.this.imeAction);
                return;
            }
            Log.w(AdbKeyboard.TAG, "Unknown primaryCode " + primaryCode);
        }

        @Override // android.inputmethodservice.KeyboardView.OnKeyboardActionListener
        public void onText(CharSequence charSequence) {
        }

        @Override // android.inputmethodservice.KeyboardView.OnKeyboardActionListener
        public void swipeLeft() {
        }

        @Override // android.inputmethodservice.KeyboardView.OnKeyboardActionListener
        public void swipeRight() {
        }

        @Override // android.inputmethodservice.KeyboardView.OnKeyboardActionListener
        public void swipeDown() {
        }

        @Override // android.inputmethodservice.KeyboardView.OnKeyboardActionListener
        public void swipeUp() {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void inputTextBase64(String base64text) {
        byte[] data = Base64.decode(base64text, 0);
        String text = new String(data, StandardCharsets.UTF_8);
        InputConnection ic = getCurrentInputConnection();
        ic.commitText(text, 1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearText() {
        InputConnection ic = getCurrentInputConnection();
        CharSequence currentText = ic.getExtractedText(new ExtractedTextRequest(), 0).text;
        CharSequence beforCursorText = ic.getTextBeforeCursor(currentText.length(), 0);
        CharSequence afterCursorText = ic.getTextAfterCursor(currentText.length(), 0);
        ic.deleteSurroundingText(beforCursorText.length(), afterCursorText.length());
    }

    private String getText() {
        try {
            InputConnection ic = getCurrentInputConnection();
            ExtractedTextRequest req = new ExtractedTextRequest();
            req.hintMaxChars = 100000;
            req.hintMaxLines = 10000;
            req.flags = 0;
            req.token = 0;
            String text = ic.getExtractedText(req, 0).text.toString();
            return text;
        } catch (Throwable th) {
            return JsonProperty.USE_DEFAULT_NAME;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void changeInputMethod() {
        InputMethodManager imm = (InputMethodManager) getSystemService("input_method");
        imm.showInputMethodPicker();
    }

    public String randomString(int length) {
        Random random = new Random();
        StringBuilder buf = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int num = random.nextInt(62);
            buf.append("abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".charAt(num));
        }
        return buf.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showInputMethod(Context context) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService("input_method");
        Window window = getWindow().getWindow();
        Objects.requireNonNull(window);
        imm.showSoftInputFromInputMethod(window.getAttributes().token, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideInputMethod(Context context) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService("input_method");
        Window window = getWindow().getWindow();
        Objects.requireNonNull(window);
        imm.hideSoftInputFromInputMethod(window.getAttributes().token, 0);
    }

    public static String convertActionToString(int action) {
        switch (action) {
            case 1:
                return "None";
            case 2:
                return "Go";
            case 3:
                return "Search";
            case 4:
                return "Send";
            case 5:
                return "Next";
            case 6:
                return "Done";
            default:
                return "Enter";
        }
    }
}

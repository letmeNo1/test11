package proxy;

import proxy.wrappers.ClipboardManager;
import proxy.wrappers.InputManager;

/**
 * Bridge class to provide access to system services
 */
public class Bridge {
    private static Bridge instance;
    private ClipboardManager clipboardManager;
    private InputManager inputManager;
    
    private Bridge() {
        this.clipboardManager = new ClipboardManager();
        this.inputManager = new InputManager();
    }
    
    public static synchronized Bridge getInstance() {
        if (instance == null) {
            instance = new Bridge();
        }
        return instance;
    }
    
    public ClipboardManager getClipboardManager() {
        return clipboardManager;
    }
    
    public InputManager getInputManager() {
        return inputManager;
    }
}

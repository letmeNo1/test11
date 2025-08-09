package proxy.wrappers;

import android.view.InputEvent;
import android.view.KeyEvent;
import com.github.uiautomator.compat.InputManagerWrapper;

/**
 * Wrapper for InputManager functionality
 */
public class InputManager {
    private InputManagerWrapper inputManagerWrapper;
    
    public InputManager() {
        this.inputManagerWrapper = new InputManagerWrapper();
    }
    
    public boolean injectInputEvent(InputEvent event, int mode) {
        return inputManagerWrapper.injectInputEvent(event);
    }
    
    public boolean injectKeyEvent(KeyEvent event) {
        return inputManagerWrapper.injectKeyEvent(event);
    }
}

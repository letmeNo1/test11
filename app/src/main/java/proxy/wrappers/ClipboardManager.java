package proxy.wrappers;

import android.content.ClipData;
import android.content.Context;
import androidx.test.platform.app.InstrumentationRegistry;

/**
 * Wrapper for Android ClipboardManager
 */
public class ClipboardManager {
    private android.content.ClipboardManager systemClipboardManager;
    
    public ClipboardManager() {
        Context context = InstrumentationRegistry.getInstrumentation().getContext();
        this.systemClipboardManager = (android.content.ClipboardManager) 
            context.getSystemService(Context.CLIPBOARD_SERVICE);
    }
    
    public CharSequence getText() {
        if (systemClipboardManager.hasPrimaryClip()) {
            ClipData clipData = systemClipboardManager.getPrimaryClip();
            if (clipData != null && clipData.getItemCount() > 0) {
                return clipData.getItemAt(0).getText();
            }
        }
        return null;
    }
    
    public void setText(CharSequence text) {
        ClipData clipData = ClipData.newPlainText("text", text);
        systemClipboardManager.setPrimaryClip(clipData);
    }
    
    // Simplified version - remove dependency on internal API
    public void addPrimaryClipChangedListener(Object listener) {
        // This would normally use IOnPrimaryClipChangedListener
        // For now, we'll provide a no-op implementation
        // In a real implementation, you might use a different approach
    }
}

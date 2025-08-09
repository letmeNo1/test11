package uiautomator;

/**
 * Wrapper for instrument shell functionality
 */
public class InstrumentShellWrapper {
    private static InstrumentShellWrapper instance;
    private boolean compressedLayoutHierarchy = false;
    
    private InstrumentShellWrapper() {
    }
    
    public static synchronized InstrumentShellWrapper getInstance() {
        if (instance == null) {
            instance = new InstrumentShellWrapper();
        }
        return instance;
    }
    
    public void setCompressedLayoutHierarchy(boolean compressed) {
        this.compressedLayoutHierarchy = compressed;
    }
    
    public boolean getCompressedLayoutHierarchy() {
        return compressedLayoutHierarchy;
    }
}

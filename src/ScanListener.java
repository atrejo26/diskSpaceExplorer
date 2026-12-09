import java.io.File;

// OBSERVER: receives scan lifecycle and progress updates
public interface ScanListener {
    void scanStarted(File folder);
    void scanProgress(int filesScanned);
    void scanFinished(FolderItem root);
    void scanFailed(String message);
}
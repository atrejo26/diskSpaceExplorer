import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.SwingWorker;

// OBSERVER: the Subject. Scans a folder on a background thread and notifies listeners
public class DiskScanner {
    private static final int PROGRESS_EVERY = 500;

    private final List<ScanListener> listeners = new ArrayList<>();

    public void addListener(ScanListener listener) {
        listeners.add(listener);
    }

    public void removeListener(ScanListener listener) {
        listeners.remove(listener);
    }

    /** Starts a scan in the background and returns right away. */
    public void startScan(File folder) {
        notifyStarted(folder);
        new ScanWorker(folder).execute();
    }

    private void notifyStarted(File folder) {
        for (ScanListener listener : new ArrayList<>(listeners)) {
            listener.scanStarted(folder);
        }
    }

    private void notifyProgress(int filesScanned) {
        for (ScanListener listener : new ArrayList<>(listeners)) {
            listener.scanProgress(filesScanned);
        }
    }

    private void notifyFinished(FolderItem root) {
        for (ScanListener listener : new ArrayList<>(listeners)) {
            listener.scanFinished(root);
        }
    }

    private void notifyFailed(String message) {
        for (ScanListener listener : new ArrayList<>(listeners)) {
            listener.scanFailed(message);
        }
    }

    //Does the scan on a background thread
    private class ScanWorker extends SwingWorker<FolderItem, Integer> {
        private final File start;
        private int filesScanned = 0;

        ScanWorker(File start) {
            this.start = start;
        }

        @Override
        protected FolderItem doInBackground() throws Exception {
            if (start == null || !start.exists() || !start.isDirectory()) {
                throw new IllegalArgumentException("Selected path is not a valid directory.");
            }
            FolderItem retVal = buildFolder(start);
            if (retVal != null) {
                retVal.sortBySize();
            }
            return retVal;
        }

        // Builds a FolderItem for one folder and everything inside it (recursion)
        private FolderItem buildFolder(File dir) {
            String name = dir.getName().isEmpty() ? dir.getPath() : dir.getName();
            FolderItem retVal = new FolderItem(name, dir.getAbsolutePath());

            File[] entries = dir.listFiles();
            if (entries == null) {
                return retVal;
            }

            for (File entry : entries) {
                try {
                    if (Files.isSymbolicLink(entry.toPath())) {
                        continue;
                    }
                    if (entry.isDirectory()) {
                        retVal.add(buildFolder(entry));
                    } else if (entry.isFile()) {
                        long size = Files.size(entry.toPath());
                        retVal.add(new FileItem(entry.getName(), entry.getAbsolutePath(), size));
                        filesScanned++;
                        if (filesScanned % PROGRESS_EVERY == 0) {
                            publish(filesScanned);
                        }
                    }
                } catch (Exception ignored) {
                    // Skip unreadable or restricted entries and continue scanning
                }
            }
            return retVal;
        }

        @Override
        protected void process(List<Integer> counts) {
            if (!counts.isEmpty()) {
                notifyProgress(counts.get(counts.size() - 1));
            }
        }

        @Override
        protected void done() {
            try {
                FolderItem root = get();
                notifyFinished(root);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                notifyFailed("Scan was interrupted.");
            } catch (ExecutionException e) {
                Throwable cause = e.getCause() != null ? e.getCause() : e;
                notifyFailed(cause.getMessage() != null ? cause.getMessage() : "Scan failed.");
            }
        }
    }
}
import java.awt.BorderLayout;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;

// Bottom bar: progress bar and message. A scan OBSERVER
public class StatusBar extends JPanel implements ScanListener {
    private final JProgressBar progressBar = new JProgressBar();
    private final JLabel message = new JLabel("Choose a folder to scan.");

    public StatusBar() {
        super(new BorderLayout(8, 0));
        setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);

        add(message, BorderLayout.CENTER);
        add(progressBar, BorderLayout.EAST);
    }

    @Override
    public void scanStarted(File folder) {
        progressBar.setVisible(true);
        message.setText("Scanning " + folder.getAbsolutePath() + "…");
    }

    @Override
    public void scanProgress(int filesScanned) {
        message.setText(String.format("Scanned %,d files…", filesScanned));
    }

    @Override
    public void scanFinished(FolderItem root) {
        progressBar.setVisible(false);
        if (root == null) {
            message.setText("No folder data returned.");
        } else {
            FileCountVisitor counts = new FileCountVisitor();
            root.accept(counts);
            message.setText(String.format(
                    "%s — %s (%,d files, %,d folders)",
                    root.getPath(),
                    SizeFormatter.format(root.getSize()),
                    counts.getFileCount(),
                    counts.getFolderCount()));
        }
    }

    @Override
    public void scanFailed(String text) {
        progressBar.setVisible(false);
        message.setText("Error: " + text);
    }
}
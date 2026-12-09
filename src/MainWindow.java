import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSplitPane;

// Main application window connecting the scanner, tree view, and details view.
public class MainWindow extends JFrame implements ScanListener {
    private final DiskScanner scanner = new DiskScanner();
    private final FolderTreePanel treePanel = new FolderTreePanel();
    private final DetailsPanel detailsPanel = new DetailsPanel();
    private final StatusBar statusBar = new StatusBar();
    private final JButton chooseButton = new JButton("Choose Folder...");

    public MainWindow() {
        super("Disk Explorer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(4, 4));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.add(chooseButton);
        add(topBar, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, treePanel, detailsPanel);
        splitPane.setDividerLocation(320);
        add(splitPane, BorderLayout.CENTER);

        add(statusBar, BorderLayout.SOUTH);

        chooseButton.addActionListener(e -> chooseAndScanFolder());
        treePanel.setSelectionListener(detailsPanel::showFolder);
        scanner.addListener(this);
        scanner.addListener(statusBar);
    }

    private void chooseAndScanFolder() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selected = chooser.getSelectedFile();
            scanner.startScan(selected);
        }
    }

    @Override
    public void scanStarted(File folder) {
        chooseButton.setEnabled(false);
    }

    @Override
    public void scanProgress(int filesScanned) {
        // Handled by StatusBar
    }

    @Override
    public void scanFinished(FolderItem root) {
        chooseButton.setEnabled(true);
        if (root != null) {
            treePanel.showTree(root);
            detailsPanel.showFolder(root);
        }
    }

    @Override
    public void scanFailed(String message) {
        chooseButton.setEnabled(true);
    }
}
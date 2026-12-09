import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

// Right side: largest files and space by file type for the selected folder
public class DetailsPanel extends JPanel {
    private static final int TOP_FILES = 20;

    private final JLabel heading = new JLabel(" ");
    private final DefaultTableModel largestModel = new DefaultTableModel(new Object[] {"File", "Size"}, 0);
    private final DefaultTableModel typesModel = new DefaultTableModel(new Object[] {"Type", "Size"}, 0);

    public DetailsPanel() {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 14f));
        add(heading, BorderLayout.NORTH);

        JTable largestTable = new JTable(largestModel);
        JTable typesTable = new JTable(typesModel);

        JPanel tablesPanel = new JPanel(new GridLayout(2, 1, 0, 8));
        tablesPanel.add(titled("Largest Files (Top " + TOP_FILES + ")", largestTable));
        tablesPanel.add(titled("Space by File Type", typesTable));

        add(tablesPanel, BorderLayout.CENTER);
    }

    // Shows the analysis for one folder
    public void showFolder(FolderItem folder) {
        if (folder == null) {
            heading.setText(" ");
            largestModel.setRowCount(0);
            typesModel.setRowCount(0);
            return;
        }

        FileCountVisitor counts = new FileCountVisitor();
        folder.accept(counts);

        heading.setText(String.format(
                "%s — %s (%d files, %d folders)",
                folder.getName(),
                SizeFormatter.format(folder.getSize()),
                counts.getFileCount(),
                counts.getFolderCount()));

        largestModel.setRowCount(0);
        typesModel.setRowCount(0);

        LargestFilesVisitor largestVisitor = new LargestFilesVisitor(TOP_FILES);
        folder.accept(largestVisitor);
        for (FileItem file : largestVisitor.getLargestFiles()) {
            largestModel.addRow(new Object[] {
                file.getName(),
                SizeFormatter.format(file.getSize())
            });
        }

        FileTypeVisitor typeVisitor = new FileTypeVisitor();
        folder.accept(typeVisitor);
        List<Map.Entry<String, Long>> typeResults = typeVisitor.getResults();
        for (Map.Entry<String, Long> entry : typeResults) {
            typesModel.addRow(new Object[] {
                entry.getKey(),
                SizeFormatter.format(entry.getValue())
            });
        }
    }

    // Wraps a table in a scroll pane with a titled border
    private JComponent titled(String title, JTable table) {
        table.setDefaultEditor(Object.class, null);
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane retVal = new JScrollPane(table);
        retVal.setBorder(BorderFactory.createTitledBorder(title));
        return retVal;
    }
}
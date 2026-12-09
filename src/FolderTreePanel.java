import java.awt.BorderLayout;
import java.util.function.Consumer;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

// Left side: the folder tree, largest first
public class FolderTreePanel extends JPanel {
    private final JTree tree = new JTree(new DefaultMutableTreeNode("No folder scanned yet"));
    private Consumer<FolderItem> selectionListener;

    public FolderTreePanel() {
        super(new BorderLayout());
        tree.setCellRenderer(new SizeTreeCellRenderer());
        tree.addTreeSelectionListener(e -> folderSelected());
        add(new JScrollPane(tree), BorderLayout.CENTER);
    }

    public void setSelectionListener(Consumer<FolderItem> listener) {
        this.selectionListener = listener;
    }

    public void showTree(FolderItem root) {
        tree.setModel(new DefaultTreeModel(buildNode(root)));
    }

    // Wraps an item and its sub-folders in tree nodes (recursion)
    private DefaultMutableTreeNode buildNode(DiskItem item) {
        DefaultMutableTreeNode retVal = new DefaultMutableTreeNode(item);
        if (item.isFolder()) {
            FolderItem folder = (FolderItem) item;
            for (DiskItem child : folder.getChildren()) {
                if (child.isFolder()) {
                    retVal.add(buildNode(child));
                }
            }
        }
        return retVal;
    }

    private void folderSelected() {
        if (selectionListener == null) {
            return;
        }
        Object selected = tree.getLastSelectedPathComponent();
        if (selected instanceof DefaultMutableTreeNode node) {
            Object userObject = node.getUserObject();
            if (userObject instanceof FolderItem folder) {
                selectionListener.accept(folder);
            }
        }
    }
}
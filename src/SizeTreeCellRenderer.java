import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;

// Custom renderer showing each DiskItem's name, formatted size, folder icon, and a size bar
// The bar shows the item's share of its parent folder. Every row reserves the same text width, so the bars of
// folders at the same level line up in one column and are easy to compare
public class SizeTreeCellRenderer extends DefaultTreeCellRenderer {
    private static final int BAR_WIDTH = 60;    // full width of every bar, in pixels
    private static final int LABEL_WIDTH = 175; // space reserved for the icon and text before the bar
    private static final int BAR_HEIGHT = 9;
    private static final int BAR_GAP = 10;      // space between the text and the bar
    private static final Color BAR_TRACK_COLOR = new Color(228, 228, 228);
    private static final Color BAR_BORDER_COLOR = new Color(150, 150, 150);
    private static final Color BAR_COLOR = new Color(60, 120, 200);

    private double sizeRatio = 0.0;
    private boolean showBar = false;

    public SizeTreeCellRenderer() {
        setOpaque(false);
    }

    @Override
    public Component getTreeCellRendererComponent(
            JTree tree,
            Object value,
            boolean selected,
            boolean expanded,
            boolean leaf,
            int row,
            boolean hasFocus) {
        super.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, hasFocus);

        sizeRatio = 0.0;
        showBar = false;

        if (value instanceof DefaultMutableTreeNode node) {
            Object userObject = node.getUserObject();
            if (userObject instanceof DiskItem item) {
                setText(item.getName() + " (" + SizeFormatter.format(item.getSize()) + ")");
                if (item.isFolder()) {
                    setIcon(expanded ? getOpenIcon() : getClosedIcon());
                }

                // The top folder has no parent, so it gets no bar
                FolderItem parent = item.getParent();
                if (parent != null) {
                    showBar = true;
                    if (parent.getSize() > 0) {
                        sizeRatio = Math.min(1.0, (double) item.getSize() / parent.getSize());
                    }
                }
            }
        }
        return this;
    }

    // Makes each row wide enough for the reserved text space plus the bar
    @Override
    public Dimension getPreferredSize() {
        Dimension retVal = super.getPreferredSize();
        if (showBar) {
            retVal = new Dimension(Math.max(retVal.width, LABEL_WIDTH) + BAR_GAP + BAR_WIDTH, retVal.height);
        }
        return retVal;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);  // draws the icon and text as usual
        if (showBar) {
            int x = getWidth() - BAR_WIDTH - 2;
            int y = (getHeight() - BAR_HEIGHT) / 2;
            int filled = (int) Math.round(BAR_WIDTH * sizeRatio);

            g.setColor(BAR_TRACK_COLOR);
            g.fillRect(x, y, BAR_WIDTH, BAR_HEIGHT);
            g.setColor(BAR_COLOR);
            g.fillRect(x, y, filled, BAR_HEIGHT);
            g.setColor(BAR_BORDER_COLOR);
            g.drawRect(x, y, BAR_WIDTH - 1, BAR_HEIGHT - 1);
        }
    }
}

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// COMPOSITE: the Composite. A folder holds files and other folders.
public class FolderItem extends DiskItem {
    private final List<DiskItem> children = new ArrayList<>();
    private Long cachedSize = null;

    public FolderItem(String name, String path) {
        super(name, path);
    }

    public void add(DiskItem child) {
        if (child != null) {
            children.add(child);
            child.setParent(this);
            cachedSize = null;
        }
    }

    public List<DiskItem> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public long getSize() {
        if (cachedSize == null) {
            long total = 0L;
            for (DiskItem child : children) {
                total += child.getSize();
            }
            cachedSize = total;
        }
        long retVal = cachedSize;
        return retVal;
    }

    public void sortBySize() {
        children.sort(Comparator.comparingLong(DiskItem::getSize).reversed());
        for (DiskItem child : children) {
            if (child.isFolder()) {
                ((FolderItem) child).sortBySize();
            }
        }
    }

    @Override
    public boolean isFolder() {
        return true;
    }

    @Override
    public void accept(DiskVisitor visitor) {
        visitor.visitFolder(this);
        for (DiskItem child : children) {
            child.accept(visitor);
        }
    }
}
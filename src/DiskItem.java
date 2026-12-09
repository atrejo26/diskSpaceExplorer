// COMPOSITE: the Component. Anything on disk, a file or a folder.
public abstract class DiskItem {
    private final String name;
    private final String path;
    private FolderItem parent;

    protected DiskItem(String name, String path) {
        this.name = name;
        this.path = path;
    }

    public String getName() {
        return name;
    }

    public String getPath() {
        return path;
    }

    public FolderItem getParent() {
        return parent;
    }

    void setParent(FolderItem parent) {
        this.parent = parent;
    }

    // Total size in bytes
    public abstract long getSize();

    // True for folders
    public abstract boolean isFolder();

    // VISITOR: hands this item to the visitor
    public abstract void accept(DiskVisitor visitor);

    @Override
    public String toString() {
        return name;
    }
}
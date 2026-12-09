// COMPOSITE: the Leaf. A single file.
public class FileItem extends DiskItem {
    private final long size;
    private final String extension;

    public FileItem(String name, String path, long size) {
        super(name, path);
        this.size = size;
        this.extension = findExtension(name);
    }

    @Override
    public long getSize() {
        return size;
    }

    public String getExtension() {
        return extension;
    }

    @Override
    public boolean isFolder() {
        return false;
    }

    @Override
    public void accept(DiskVisitor visitor) {
        visitor.visitFile(this);
    }

    // "Photo.JPG" -> "jpg", "README" -> "(none)"
    private static String findExtension(String fileName) {
        String retVal = "(none)";
        if (fileName != null) {
            int dotIndex = fileName.lastIndexOf('.');
            if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
                retVal = fileName.substring(dotIndex + 1).toLowerCase();
            }
        }
        return retVal;
    }
}
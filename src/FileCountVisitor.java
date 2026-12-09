// VISITOR: counts files and folders
public class FileCountVisitor implements DiskVisitor {
    private int fileCount = 0;
    private int folderCount = 0;

    @Override
    public void visitFile(FileItem file) {
        fileCount++;
    }

    @Override
    public void visitFolder(FolderItem folder) {
        folderCount++;
    }

    public int getFileCount() {
        return fileCount;
    }

    public int getFolderCount() {
        return folderCount;
    }
}
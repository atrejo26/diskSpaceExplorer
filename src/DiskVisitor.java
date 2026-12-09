// VISITOR: one class per analysis of the tree.
public interface DiskVisitor {

    void visitFile(FileItem file);
    void visitFolder(FolderItem folder);
}
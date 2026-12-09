import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//VISITOR: total bytes per file type
public class FileTypeVisitor implements DiskVisitor {
    private final Map<String, Long> bytesByType = new HashMap<>();

    @Override
    public void visitFile(FileItem file) {
        bytesByType.merge(file.getExtension(), file.getSize(), Long::sum);
    }

    @Override
    public void visitFolder(FolderItem folder) {
        // Nothing to do for folders
    }

    // Each file type with its total bytes, largest first
    public List<Map.Entry<String, Long>> getResults() {
        List<Map.Entry<String, Long>> retVal = new ArrayList<>(bytesByType.entrySet());
        retVal.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
        return retVal;
    }
}
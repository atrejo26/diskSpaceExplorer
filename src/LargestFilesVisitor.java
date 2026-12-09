import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

// VISITOR: finds the N largest files in a folder subtree
public class LargestFilesVisitor implements DiskVisitor {
    private final int limit;
    private final PriorityQueue<FileItem> minHeap;

    public LargestFilesVisitor(int limit) {
        this.limit = Math.max(0, limit);
        this.minHeap = new PriorityQueue<>(Comparator.comparingLong(FileItem::getSize));
    }

    @Override
    public void visitFile(FileItem file) {
        if (limit == 0) {
            return;
        }
        if (minHeap.size() < limit) {
            minHeap.offer(file);
        } else if (minHeap.peek() != null && file.getSize() > minHeap.peek().getSize()) {
            minHeap.poll();
            minHeap.offer(file);
        }
    }

    @Override
    public void visitFolder(FolderItem folder) {
        // Nothing to do for folders
    }

    public List<FileItem> getLargestFiles() {
        List<FileItem> result = new ArrayList<>(minHeap);
        result.sort(Comparator.comparingLong(FileItem::getSize).reversed());
        return Collections.unmodifiableList(result);
    }
}
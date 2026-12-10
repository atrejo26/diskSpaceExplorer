import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import javax.swing.SwingUtilities;

// Starts the app. Runs a quick self-test first and prints PASS or FAIL for each check in the terminal.
public class Driver {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        runTests();
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }

    private static void runTests() throws Exception {
        System.out.println("Disk Space Explorer self-test");
        System.out.println("=============================");

        testComposite();
        testVisitors();
        testFileExtensions();
        testSizeFormatter();
        testScanner();

        System.out.println("=============================");
        System.out.println(passed + " passed, " + failed + " failed");
        System.out.println();
    }

    // Sample tree used by the tests:
    // root
    //   notes.txt     100 B
    //   Photos/  a.JPG 2,000 B   b.jpg 3,000 B
    //   Videos/  trip.mp4 10,000 B
    private static FolderItem buildSampleTree() {
        FolderItem retVal = new FolderItem("root", "/root");
        FolderItem photos = new FolderItem("Photos", "/root/Photos");
        FolderItem videos = new FolderItem("Videos", "/root/Videos");

        photos.add(new FileItem("a.JPG", "/root/Photos/a.JPG", 2000));
        photos.add(new FileItem("b.jpg", "/root/Photos/b.jpg", 3000));
        videos.add(new FileItem("trip.mp4", "/root/Videos/trip.mp4", 10000));

        retVal.add(new FileItem("notes.txt", "/root/notes.txt", 100));
        retVal.add(photos);
        retVal.add(videos);
        return retVal;
    }

    // COMPOSITE: files and folders treated the same, folder size = sum of its children
    private static void testComposite() {
        section("Composite");
        FolderItem root = buildSampleTree();
        FolderItem photos = (FolderItem) root.getChildren().get(1);
        DiskItem firstPhoto = photos.getChildren().get(0);

        checkEquals("a file reports its own size", 2000L, firstPhoto.getSize());
        checkEquals("a folder adds up its files", 5000L, photos.getSize());
        checkEquals("the root adds up nested folders", 15100L, root.getSize());
        check("add() sets the child's parent", firstPhoto.getParent() == photos);
        check("a file is not a folder, a folder is", !firstPhoto.isFolder() && photos.isFolder());

        FolderItem cache = new FolderItem("cache", "/cache");
        cache.add(new FileItem("x.txt", "/cache/x.txt", 10));
        cache.getSize();                                       // fills the cached size
        cache.add(new FileItem("y.txt", "/cache/y.txt", 5));   // should clear it
        checkEquals("adding a child resets the cached size", 15L, cache.getSize());

        root.sortBySize();
        checkEquals("sortBySize puts the largest child first", "Videos", root.getChildren().get(0).getName());
    }

    // VISITOR: each analysis is its own class, the tree classes never change
    private static void testVisitors() {
        section("Visitor");
        FolderItem root = buildSampleTree();

        FileCountVisitor counts = new FileCountVisitor();
        root.accept(counts);
        checkEquals("FileCountVisitor counts every file", 4, counts.getFileCount());
        checkEquals("FileCountVisitor counts folders (including the start folder)", 3, counts.getFolderCount());

        FileTypeVisitor types = new FileTypeVisitor();
        root.accept(types);
        List<Map.Entry<String, Long>> results = types.getResults();
        checkEquals("FileTypeVisitor finds 3 types (JPG and jpg merged)", 3, results.size());
        checkEquals("FileTypeVisitor lists the biggest type first", "mp4", results.get(0).getKey());
        checkEquals("FileTypeVisitor totals jpg bytes", 5000L, results.get(1).getValue());

        LargestFilesVisitor largest = new LargestFilesVisitor(2);
        root.accept(largest);
        List<String> names = new ArrayList<>();
        for (FileItem file : largest.getLargestFiles()) {
            names.add(file.getName());
        }
        checkEquals("LargestFilesVisitor keeps the top 2, largest first", List.of("trip.mp4", "b.jpg"), names);

        FolderItem photos = (FolderItem) root.getChildren().get(1);
        LargestFilesVisitor inPhotos = new LargestFilesVisitor(10);
        photos.accept(inPhotos);
        checkEquals("a visitor started on a subfolder only sees that subfolder", 2, inPhotos.getLargestFiles().size());
    }

    private static void testFileExtensions() {
        section("FileItem");
        checkEquals("\"Photo.JPG\" -> jpg", "jpg", new FileItem("Photo.JPG", "p", 1).getExtension());
        checkEquals("\"archive.tar.gz\" -> gz", "gz", new FileItem("archive.tar.gz", "p", 1).getExtension());
        checkEquals("\"README\" -> (none)", "(none)", new FileItem("README", "p", 1).getExtension());
        checkEquals("\".gitignore\" -> (none)", "(none)", new FileItem(".gitignore", "p", 1).getExtension());
    }

    private static void testSizeFormatter() {
        section("SizeFormatter");
        checkEquals("0 bytes", "0 B", SizeFormatter.format(0));
        checkEquals("1023 bytes stays in B", "1023 B", SizeFormatter.format(1023));
        checkEquals("1536 bytes", "1.5 KB", SizeFormatter.format(1536));
        checkEquals("1 MB", "1.0 MB", SizeFormatter.format(1024L * 1024));
        checkEquals("5 GB", "5.0 GB", SizeFormatter.format(5L * 1024 * 1024 * 1024));
    }

    // OBSERVER: scans a small temporary folder with a test listener that records what the scanner tells it
    private static void testScanner() throws Exception {
        section("Observer (DiskScanner)");
        Path temp = Files.createTempDirectory("dse-selftest");
        try {
            Files.write(temp.resolve("a.txt"), new byte[10]);
            Files.createDirectory(temp.resolve("sub"));
            Files.write(temp.resolve("sub").resolve("b.bin"), new byte[20]);

            List<String> events = new ArrayList<>();
            List<FolderItem> roots = new ArrayList<>();
            CountDownLatch done = new CountDownLatch(1);
            DiskScanner scanner = new DiskScanner();
            scanner.addListener(recorder(events, roots, done));
            scanner.startScan(temp.toFile());
            boolean finished = done.await(10, TimeUnit.SECONDS);

            check("listener was told the scan finished", finished);
            checkEquals("events arrive in order", List.of("started", "finished"), events);
            checkEquals("scanned tree has the right total size", 30L, roots.isEmpty() ? -1L : roots.get(0).getSize());

            List<String> badEvents = new ArrayList<>();
            CountDownLatch badDone = new CountDownLatch(1);
            DiskScanner badScanner = new DiskScanner();
            badScanner.addListener(recorder(badEvents, new ArrayList<>(), badDone));
            badScanner.startScan(temp.resolve("does-not-exist").toFile());
            badDone.await(10, TimeUnit.SECONDS);
            checkEquals("a missing folder sends scanFailed", List.of("started", "failed"), badEvents);
        } finally {
            deleteFolder(temp);
        }
    }

    // A test observer: writes each notification into the events list
    private static ScanListener recorder(List<String> events, List<FolderItem> roots, CountDownLatch done) {
        ScanListener retVal = new ScanListener() {
            @Override
            public void scanStarted(File folder) {
                events.add("started");
            }

            @Override
            public void scanProgress(int filesScanned) {
                // Only sent every 500 files, so not expected here
            }

            @Override
            public void scanFinished(FolderItem root) {
                roots.add(root);
                events.add("finished");
                done.countDown();
            }

            @Override
            public void scanFailed(String message) {
                events.add("failed");
                done.countDown();
            }
        };
        return retVal;
    }

    // ---------- test helpers

    private static void section(String title) {
        System.out.println();
        System.out.println("[" + title + "]");
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("  PASS  " + name);
        } else {
            failed++;
            System.out.println("  FAIL  " + name);
        }
    }

    private static void checkEquals(String name, Object expected, Object actual) {
        boolean ok = Objects.equals(expected, actual);
        check(name, ok);
        if (!ok) {
            System.out.println("        expected " + expected + " but got " + actual);
        }
    }

    private static void deleteFolder(Path folder) throws IOException {
        try (Stream<Path> paths = Files.walk(folder)) {
            for (Path p : (Iterable<Path>) paths.sorted(Comparator.reverseOrder())::iterator) {
                Files.deleteIfExists(p);
            }
        }
    }
}
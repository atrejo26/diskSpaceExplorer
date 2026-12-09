// Turns byte counts into readable sizes: 1536 -> "1.5 KB"
public final class SizeFormatter {
    private static final String[] UNITS = {"B", "KB", "MB", "GB", "TB"};

    private SizeFormatter() {
        // Static helper only
    }

    public static String format(long bytes) {
        double value = bytes;
        int unitIndex = 0;
        while (value >= 1024.0 && unitIndex < UNITS.length - 1) {
            value /= 1024.0;
            unitIndex++;
        }
        String retVal = (unitIndex == 0) ? bytes + " B" : String.format("%.1f %s", value, UNITS[unitIndex]);
        return retVal;
    }
}
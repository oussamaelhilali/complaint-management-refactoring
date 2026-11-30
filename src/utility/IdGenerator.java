package utility;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * IdGenerator produces simple, unique, human-readable IDs such as
 * "USR1001" and "CMP1001" using an in-memory counter.
 *
 * The counters are initialised from whatever is already saved on disk
 * (see FileManager) so that IDs stay unique even after the
 * application is restarted.
 */
public class IdGenerator {

    private static final AtomicInteger userCounter = new AtomicInteger(1000);
    private static final AtomicInteger complaintCounter = new AtomicInteger(1000);

    /** Call once at startup after loading existing users, so new IDs never clash. */
    public static void initUserCounter(int lastUsedNumber) {
        if (lastUsedNumber > userCounter.get()) {
            userCounter.set(lastUsedNumber);
        }
    }

    /** Call once at startup after loading existing complaints, so new IDs never clash. */
    public static void initComplaintCounter(int lastUsedNumber) {
        if (lastUsedNumber > complaintCounter.get()) {
            complaintCounter.set(lastUsedNumber);
        }
    }

    public static String nextUserId() {
        return "USR" + userCounter.incrementAndGet();
    }

    public static String nextComplaintId() {
        return "CMP" + complaintCounter.incrementAndGet();
    }

    /** Extracts the numeric part of an ID like "CMP1005" -> 1005. Returns 0 if not parseable. */
    public static int extractNumber(String id) {
        try {
            return Integer.parseInt(id.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}

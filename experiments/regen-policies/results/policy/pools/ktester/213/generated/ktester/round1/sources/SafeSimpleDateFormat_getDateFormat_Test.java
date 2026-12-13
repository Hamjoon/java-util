package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_getDateFormat_Test {

    private static void clearThreadLocalCache() throws Exception {
        getThreadLocalMap().clear();
    }

    @Test
    void sameFormatReturnsSameInstance() {
        String pattern = "yyyy/MM/dd HH:mm:ss.SSS";
        SimpleDateFormat fmt1 = SafeSimpleDateFormat.getDateFormat(pattern);
        SimpleDateFormat fmt2 = SafeSimpleDateFormat.getDateFormat(pattern);
        assertSame(fmt1, fmt2, "Calling getDateFormat twice with the same pattern should return the same instance");
    }

    @Test
    void differentFormatsReturnDifferentInstances() {
        String patternA = "yyyy/MM/dd";
        String patternB = "dd-MM-yyyy";
        SimpleDateFormat fmtA = SafeSimpleDateFormat.getDateFormat(patternA);
        SimpleDateFormat fmtB = SafeSimpleDateFormat.getDateFormat(patternB);
        assertNotSame(fmtA, fmtB, "Different patterns should result in different SimpleDateFormat instances");
    }

    @Test
    void formatterCanFormatAndParse() throws Exception {
        String pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
        SimpleDateFormat formatter = SafeSimpleDateFormat.getDateFormat(pattern);
        Date now = new Date();
        String formatted = formatter.format(now);
        Date parsed = formatter.parse(formatted);
        // The parsed date may differ by a few milliseconds due to rounding,
        // so we compare the epoch milliseconds.
        assertEquals(now.getTime(), parsed.getTime(), "Parsed date should be equal to the original date");
    }

    @Test
    void threadLocalIsolation() throws Exception {
        String pattern = "yyyyMMdd";
        // Hold the formatter obtained in the main test thread.
        SimpleDateFormat mainThreadFormatter = SafeSimpleDateFormat.getDateFormat(pattern);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<SimpleDateFormat> otherThreadFormatterRef = new AtomicReference<>();
        Thread otherThread = new Thread(() -> {
            // Obtain formatter inside a different thread.
            SimpleDateFormat otherFormatter = SafeSimpleDateFormat.getDateFormat(pattern);
            otherThreadFormatterRef.set(otherFormatter);
            latch.countDown();
        });
        otherThread.start();
        // Wait for the other thread to finish obtaining its formatter.
        latch.await();
        SimpleDateFormat otherThreadFormatter = otherThreadFormatterRef.get();
        assertNotNull(otherThreadFormatter, "Other thread should have obtained a formatter");
        assertNotSame(mainThreadFormatter, otherThreadFormatter, "Each thread should have its own SimpleDateFormat instance for the same pattern");
    }

    @SuppressWarnings("unchecked")
    private static Map<String, SimpleDateFormat> getThreadLocalMap() throws Exception {
        Field field = SafeSimpleDateFormat.class.getDeclaredField("_dateFormats");
        field.setAccessible(true);
        ThreadLocal<Map<String, SimpleDateFormat>> tl = (ThreadLocal<Map<String, SimpleDateFormat>>) field.get(null);
        return tl.get();
    }

    /**
     * SingleThreadCreation – the cache is empty, a new formatter is created.
     */
    @Test
    void singleThreadCreationCreatesAndCachesFormatter() throws Exception {
        // ensure a clean slate for this thread
        clearThreadLocalCache();
        String pattern = "yyyy-MM-dd";
        SimpleDateFormat formatter = SafeSimpleDateFormat.getDateFormat(pattern);
        assertNotNull(formatter, "Formatter must not be null");
        assertEquals(pattern, formatter.toPattern(), "Formatter should be created with the requested pattern");
        // Verify that the formatter is stored in the thread‑local map.
        Map<String, SimpleDateFormat> map = getThreadLocalMap();
        assertTrue(map.containsKey(pattern), "Thread‑local cache should contain the new pattern");
        assertSame(formatter, map.get(pattern), "The cached instance must be the same object that was returned");
    }

    /**
     * CacheHit – subsequent call with the same pattern returns the cached instance.
     */
    @Test
    void cacheHitReturnsSameInstanceWithinThread() throws Exception {
        clearThreadLocalCache();
        String pattern = "yyyy-MM-dd";
        SimpleDateFormat first = SafeSimpleDateFormat.getDateFormat(pattern);
        SimpleDateFormat second = SafeSimpleDateFormat.getDateFormat(pattern);
        assertSame(first, second, "Second call with identical pattern should return the same cached instance");
    }

    /**
     * NullFormatException – passing null should propagate NullPointerException.
     */
    @Test
    void nullFormatThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> SafeSimpleDateFormat.getDateFormat(null), "Calling getDateFormat with null should throw NullPointerException");
    }

    /**
     * InvalidPatternException – malformed pattern propagates IllegalArgumentException.
     */
    @Test
    void malformedPatternThrowsIllegalArgumentException() {
        // unmatched quote
        String badPattern = "yyyy-MM-dd'";
        assertThrows(IllegalArgumentException.class, () -> SafeSimpleDateFormat.getDateFormat(badPattern), "Malformed pattern should cause IllegalArgumentException from SimpleDateFormat");
    }

    /**
     * ConcurrentSameFormatWithinThread – many parallel calls in the same thread result in a single cached instance.
     */
    @Test
    void concurrentCallsSamePatternSingleThreadCacheSingleInstance() throws Exception {
        clearThreadLocalCache();
        String pattern = "yyyy-MM-dd";
        // Single‑thread executor guarantees all tasks run on the same thread.
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            int taskCount = 50;
            Callable<SimpleDateFormat> task = () -> SafeSimpleDateFormat.getDateFormat(pattern);
            // Submit many tasks concurrently.
            Future<SimpleDateFormat>[] futures = new Future[taskCount];
            for (int i = 0; i < taskCount; i++) {
                futures[i] = executor.submit(task);
            }
            // Collect results and verify reference equality.
            SimpleDateFormat first = futures[0].get();
            for (int i = 1; i < taskCount; i++) {
                SimpleDateFormat next = futures[i].get();
                assertSame(first, next, "All concurrent calls within the same thread must return the same instance");
            }
            // The thread‑local map should contain exactly one entry for the pattern.
            Map<String, SimpleDateFormat> map = getThreadLocalMap();
            assertEquals(1, map.size(), "Thread‑local cache should contain only one entry after many calls");
            assertSame(first, map.get(pattern), "The cached instance must be the same object returned by the calls");
        } finally {
            executor.shutdownNow();
        }
    }
}

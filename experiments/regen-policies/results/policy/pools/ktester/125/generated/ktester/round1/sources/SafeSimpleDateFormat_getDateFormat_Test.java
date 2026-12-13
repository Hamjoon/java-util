package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Map;

class SafeSimpleDateFormat_getDateFormat_Test {

    /**
     * Clears the thread‑local cache used by {@link SafeSimpleDateFormat}.
     * This is required for tests that need a fresh “cache‑miss” state.
     */
    private static void clearThreadLocalCache() {
        try {
            Field field = SafeSimpleDateFormat.class.getDeclaredField("_dateFormats");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Map<String, SimpleDateFormat>> threadLocal = (ThreadLocal<Map<String, SimpleDateFormat>>) field.get(null);
            // Remove the map for the current thread – next call will recreate it.
            threadLocal.remove();
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to clear SafeSimpleDateFormat cache", e);
        }
    }

    /**
     * Verifies that requesting the same format string twice from the same thread
     * returns the identical {@link SimpleDateFormat} instance.
     */
    @Test
    void sameFormatReturnsSameInstance() {
        String pattern = "yyyy-MM-dd HH:mm:ss";
        SimpleDateFormat first = SafeSimpleDateFormat.getDateFormat(pattern);
        SimpleDateFormat second = SafeSimpleDateFormat.getDateFormat(pattern);
        assertSame(first, second, "Two calls with the same pattern should return the same instance");
    }

    /**
     * Verifies that different format strings result in distinct {@link SimpleDateFormat}
     * instances even when called from the same thread.
     */
    @Test
    void differentFormatsReturnDifferentInstances() {
        SimpleDateFormat fmt1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        SimpleDateFormat fmt2 = SafeSimpleDateFormat.getDateFormat("MM/dd/yyyy");
        assertNotSame(fmt1, fmt2, "Different patterns should yield different SimpleDateFormat instances");
    }

    /**
     * Ensures that the thread‑local map isolates formatter instances per thread.
     * The same pattern requested from two different threads must not return the same object.
     */
    @Test
    void formattersAreThreadLocal() throws ExecutionException, InterruptedException {
        String pattern = "dd-MMM-yyyy";
        // Formatter in the main (test) thread
        SimpleDateFormat mainThreadFormatter = SafeSimpleDateFormat.getDateFormat(pattern);
        // Callable that obtains a formatter for the same pattern in a new thread
        Callable<SimpleDateFormat> task = () -> SafeSimpleDateFormat.getDateFormat(pattern);
        FutureTask<SimpleDateFormat> future = new FutureTask<>(task);
        Thread t = new Thread(future);
        t.start();
        // blocks until result
        SimpleDateFormat otherThreadFormatter = future.get();
        assertNotSame(mainThreadFormatter, otherThreadFormatter, "Formatters for the same pattern should be different across threads");
    }

    /**
     * Checks that the formatter returned by {@code getDateFormat} behaves like a normal
     * {@link SimpleDateFormat}: it can format a date and parse the resulting string back
     * to an equal {@link Date} instance.
     */
    @Test
    void formatterCanFormatAndParse() throws ParseException {
        String pattern = "yyyy/MM/dd HH:mm:ss.SSS";
        SimpleDateFormat formatter = SafeSimpleDateFormat.getDateFormat(pattern);
        java.util.Date now = new java.util.Date();
        String formatted = formatter.format(now);
        java.util.Date parsed = formatter.parse(formatted);
        // The parsed date may lose some milliseconds precision depending on the pattern,
        // so we compare the formatted strings instead of the raw Date objects.
        assertEquals(formatted, formatter.format(parsed), "Parsed date should format to the same string as the original");
    }

    /**
     * Cache‑miss scenario: the thread‑local map is empty, so a new {@link SimpleDateFormat}
     * should be created and returned. The returned formatter must have the expected pattern.
     */
    @Test
    void cacheMissCreatesFormatterWithCorrectPattern() {
        // ensure a clean state for this thread
        clearThreadLocalCache();
        String pattern = "yyyy-MM-dd";
        SimpleDateFormat formatter = SafeSimpleDateFormat.getDateFormat(pattern);
        assertNotNull(formatter, "Formatter must not be null on cache miss");
        assertEquals(pattern, formatter.toPattern(), "Formatter pattern should match the requested format");
    }

    /**
     * Cache‑hit scenario: after a formatter has been cached, subsequent calls with the same
     * pattern must return the *same* instance (reference equality).
     */
    @Test
    void cacheHitReturnsSameInstance() {
        // start from a known empty cache
        clearThreadLocalCache();
        String pattern = "yyyy-MM-dd";
        SimpleDateFormat first = SafeSimpleDateFormat.getDateFormat(pattern);
        SimpleDateFormat second = SafeSimpleDateFormat.getDateFormat(pattern);
        assertSame(first, second, "Subsequent calls with the same pattern should return the cached instance");
    }

    /**
     * Passing {@code null} as the format string should propagate the {@link NullPointerException}
     * thrown by {@link SimpleDateFormat}'s constructor.
     */
    @Test
    void nullFormatThrowsNullPointerException() {
        clearThreadLocalCache();
        assertThrows(NullPointerException.class, () -> SafeSimpleDateFormat.getDateFormat(null), "Calling getDateFormat(null) must throw NullPointerException");
    }

    /**
     * An empty pattern string is legal for {@link SimpleDateFormat}. The method should
     * return a non‑null formatter whose {@code toPattern()} is the empty string.
     */
    @Test
    void emptyPatternReturnsFormatterWithEmptyPattern() {
        clearThreadLocalCache();
        SimpleDateFormat formatter = SafeSimpleDateFormat.getDateFormat("");
        assertNotNull(formatter, "Formatter must not be null for empty pattern");
        assertEquals("", formatter.toPattern(), "Formatter pattern should be the empty string");
    }

    /**
     * An illegal pattern (e.g., an unmatched quote) causes {@link SimpleDateFormat}
     * to throw {@link IllegalArgumentException}. The exception must propagate out of
     * {@code getDateFormat}.
     */
    @Test
    void invalidPatternThrowsIllegalArgumentException() {
        clearThreadLocalCache();
        // unmatched quote
        String illegalPattern = "yyyy-MM-dd'T";
        assertThrows(IllegalArgumentException.class, () -> SafeSimpleDateFormat.getDateFormat(illegalPattern), "Invalid pattern should cause IllegalArgumentException");
    }

    /**
     * Verifies thread‑local isolation when the same pattern is requested from two
     * separate threads. Each thread must obtain its own formatter instance.
     */
    @Test
    void threadLocalIsolationDifferentThreadsGetDistinctInstances() throws Exception {
        clearThreadLocalCache();
        String pattern = "yyyy-MM-dd";
        // Formatter in the main thread
        SimpleDateFormat mainThreadFormatter = SafeSimpleDateFormat.getDateFormat(pattern);
        // Callable that fetches the formatter in a new thread
        Callable<SimpleDateFormat> task = () -> SafeSimpleDateFormat.getDateFormat(pattern);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<SimpleDateFormat> future = executor.submit(task);
        // wait for result
        SimpleDateFormat otherThreadFormatter = future.get();
        executor.shutdownNow();
        assertNotSame(mainThreadFormatter, otherThreadFormatter, "Each thread should have its own formatter instance for the same pattern");
    }
}
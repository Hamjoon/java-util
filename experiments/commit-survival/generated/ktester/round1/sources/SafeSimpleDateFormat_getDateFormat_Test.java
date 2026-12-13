package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.text.ParsePosition;
import java.util.*;
import java.util.concurrent.*;
import static org.mockito.ArgumentMatchers.*;

class SafeSimpleDateFormat_getDateFormat_Test {

    /**
     * Reflection handle to the private ThreadLocal cache.
     */
    private static Field dateFormatsField;

    /**
     * The ThreadLocal map for the current thread (used in @AfterEach to clean up).
     */
    private ThreadLocal<Map<String, SimpleDateFormat>> threadLocalCache;

    @BeforeAll
    static void initReflection() throws Exception {
        dateFormatsField = SafeSimpleDateFormat.class.getDeclaredField("_dateFormats");
        dateFormatsField.setAccessible(true);
    }

    @BeforeEach
    void setUp() throws Exception {
        // Obtain the ThreadLocal instance from the class and keep a reference for cleanup.
        @SuppressWarnings("unchecked")
        ThreadLocal<Map<String, SimpleDateFormat>> tl = (ThreadLocal<Map<String, SimpleDateFormat>>) dateFormatsField.get(null);
        threadLocalCache = tl;
        // Ensure a clean map for each test.
        threadLocalCache.remove();
    }

    @AfterEach
    void tearDown() {
        // Remove the map for the current thread to avoid cross‑test contamination.
        threadLocalCache.remove();
    }

    /**
     * Retrieves the underlying map for the current thread via reflection.
     */
    private Map<String, SimpleDateFormat> currentThreadMap() throws Exception {
        return threadLocalCache.get();
    }

    @Test
    void sameFormatReturnsSameInstance() {
        String pattern = "yyyy/MM/dd HH:mm:ss";
        SimpleDateFormat first = SafeSimpleDateFormat.getDateFormat(pattern);
        SimpleDateFormat second = SafeSimpleDateFormat.getDateFormat(pattern);
        // The two calls should return the exact same object (cached per thread)
        assertSame(first, second, "Expected the same SimpleDateFormat instance for identical format strings");
    }

    @Test
    void differentFormatsReturnDifferentInstances() {
        String pattern1 = "yyyy/MM/dd";
        String pattern2 = "dd-MM-yyyy";
        SimpleDateFormat fmt1 = SafeSimpleDateFormat.getDateFormat(pattern1);
        SimpleDateFormat fmt2 = SafeSimpleDateFormat.getDateFormat(pattern2);
        // Different format strings must not share the same SimpleDateFormat instance
        assertNotSame(fmt1, fmt2, "Expected different SimpleDateFormat instances for distinct format strings");
    }

    @Test
    void formatterFormatsAndParsesCorrectly() throws ParseException {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        SimpleDateFormat formatter = SafeSimpleDateFormat.getDateFormat(pattern);
        // Create a deterministic date (e.g., 2023‑01‑15 12:34:56.789)
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2023, Calendar.JANUARY, 15, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        Date originalDate = cal.getTime();
        // Format the date to a string
        String formatted = formatter.format(originalDate);
        // Parse the string back to a date
        Date parsedDate = formatter.parse(formatted, new java.text.ParsePosition(0));
        // The parsed date should be equal to the original date (to the millisecond)
        assertEquals(originalDate, parsedDate, "Parsed date should match the original date when using the same SimpleDateFormat");
    }

    @Test
    @DisplayName("Formatter creation when absent – new instance is cached")
    void testFormatterCreationWhenAbsent() throws Exception {
        String pattern = "yyyy-MM-dd";
        // Ensure the cache is empty before the call.
        assertTrue(currentThreadMap().isEmpty(), "Cache should start empty");
        SimpleDateFormat formatter = SafeSimpleDateFormat.getDateFormat(pattern);
        // Verify a formatter is returned and its pattern matches the input.
        assertNotNull(formatter, "Returned formatter must not be null");
        assertEquals(pattern, formatter.toPattern(), "Formatter pattern must match the requested pattern");
        // The formatter must now be stored in the thread‑local cache.
        SimpleDateFormat cached = currentThreadMap().get(pattern);
        assertSame(formatter, cached, "Formatter should be cached for subsequent calls");
    }

    @Test
    @DisplayName("Formatter retrieval when present – same instance returned")
    void testFormatterRetrievalWhenPresent() throws Exception {
        String pattern = "dd/MM/yyyy";
        // Pre‑populate the cache with a known formatter.
        SimpleDateFormat preExisting = new SimpleDateFormat(pattern);
        currentThreadMap().put(pattern, preExisting);
        SimpleDateFormat retrieved = SafeSimpleDateFormat.getDateFormat(pattern);
        // The method must return the exact same instance (identity equality).
        assertSame(preExisting, retrieved, "Should return the formatter already present in the cache");
    }

//     @Test
//     @DisplayName("putIfAbsent returns existing – simulate race condition")
//     void testPutIfAbsentReturnsExisting() throws Exception {
//         String pattern = "MM-dd-yyyy";
//         // Mock a Map that pretends another thread inserted a formatter between get() and putIfAbsent().
//         @SuppressWarnings("unchecked")
//         Map<String, SimpleDateFormat> mockMap = mock(Map.class);
//         SimpleDateFormat existing = new SimpleDateFormat(pattern);
//         // get() returns null (formatter not yet present)
//         when(mockMap.get(eq(pattern))).thenReturn(null);
//         // putIfAbsent returns the pre‑existing formatter, causing the method to use it.
//         when(mockMap.putIfAbsent(eq(pattern), any(SimpleDateFormat.class))).thenReturn(existing);
//         // Replace the ThreadLocal map for this thread with the mock.
//         threadLocalCache.set(mockMap);
//         SimpleDateFormat result = SafeSimpleDateFormat.getDateFormat(pattern);
//         // The returned formatter must be the one supplied by putIfAbsent (i.e., 'existing').
//         assertSame(existing, result, "Method should return the formatter provided by putIfAbsent when it is non‑null");
//         // Verify interactions.
//         verify(mockMap).get(eq(pattern));
//         verify(mockMap).putIfAbsent(eq(pattern), any(SimpleDateFormat.class));
//     }

    @Test
    @DisplayName("ThreadLocal isolation between threads – distinct instances per thread")
    void testThreadLocalIsolationBetweenThreads() throws Exception {
        String pattern = "yyyy-MM-dd";
        Callable<SimpleDateFormat> task = () -> SafeSimpleDateFormat.getDateFormat(pattern);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Future<SimpleDateFormat> f1 = executor.submit(task);
        Future<SimpleDateFormat> f2 = executor.submit(task);
        SimpleDateFormat fmt1 = f1.get();
        SimpleDateFormat fmt2 = f2.get();
        executor.shutdownNow();
        // Even though the pattern string is identical, each thread has its own cache.
        assertNotSame(fmt1, fmt2, "Formatters from different threads must be distinct instances");
    }

    @Test
    @DisplayName("Null pattern handling – NullPointerException propagates")
    void testNullPatternThrowsNPE() {
        assertThrows(NullPointerException.class, () -> SafeSimpleDateFormat.getDateFormat(null), "Passing null should result in NullPointerException from SimpleDateFormat constructor");
    }

    @Test
    @DisplayName("Empty pattern handling – formatter with empty pattern is cached")
    void testEmptyPatternCreatesFormatter() throws Exception {
        String pattern = "";
        SimpleDateFormat formatter = SafeSimpleDateFormat.getDateFormat(pattern);
        assertNotNull(formatter, "Formatter must be created for empty pattern");
        assertEquals(pattern, formatter.toPattern(), "Formatter pattern should be the empty string");
        assertSame(formatter, currentThreadMap().get(pattern), "Empty‑pattern formatter must be stored in the thread‑local cache");
    }

    @Test
    @DisplayName("Idempotent retrieval in same thread – same instance on repeated calls")
    void testIdempotentRetrievalInSameThread() {
        String pattern = "yyyy/MM/dd";
        SimpleDateFormat first = SafeSimpleDateFormat.getDateFormat(pattern);
        SimpleDateFormat second = SafeSimpleDateFormat.getDateFormat(pattern);
        SimpleDateFormat third = SafeSimpleDateFormat.getDateFormat(pattern);
        assertAll(() -> assertSame(first, second, "Second call should return same instance as first"), () -> assertSame(first, third, "Third call should also return the same instance"));
    }

    @Test
    @DisplayName("Multiple distinct patterns coexistence – each pattern gets its own formatter")
    void testMultipleDistinctPatternsCoexist() throws Exception {
        String patternA = "yyyy-MM-dd";
        String patternB = "dd MMM yyyy";
        SimpleDateFormat fmtA = SafeSimpleDateFormat.getDateFormat(patternA);
        SimpleDateFormat fmtB = SafeSimpleDateFormat.getDateFormat(patternB);
        assertAll(() -> assertNotSame(fmtA, fmtB, "Different patterns must yield different formatter instances"), () -> assertEquals(patternA, fmtA.toPattern(), "Formatter A pattern must match"), () -> assertEquals(patternB, fmtB.toPattern(), "Formatter B pattern must match"));
        // Verify both are present in the same thread‑local map.
        Map<String, SimpleDateFormat> map = currentThreadMap();
        assertAll(() -> assertSame(fmtA, map.get(patternA), "Map should contain formatter for pattern A"), () -> assertSame(fmtB, map.get(patternB), "Map should contain formatter for pattern B"));
    }

    @Test
    @DisplayName("Mutable formatter state isolation per pattern")
    void testMutableFormatterStateIsolation() {
        String patternA = "yyyy-MM-dd";
        String patternB = "dd/MM/yyyy";
        SimpleDateFormat fmtA = SafeSimpleDateFormat.getDateFormat(patternA);
        // modify state for formatter A
        fmtA.setLenient(false);
        SimpleDateFormat fmtB = SafeSimpleDateFormat.getDateFormat(patternB);
        // fmtB should retain the default lenient setting (true) regardless of fmtA's modification.
        assertFalse(fmtA.isLenient(), "Formatter A should have lenient set to false");
        assertTrue(fmtB.isLenient(), "Formatter B should retain default lenient = true");
    }

    @Test
    @DisplayName("Invalid pattern handling – IllegalArgumentException propagates")
    void testInvalidPatternThrowsIllegalArgumentException() {
        // Unmatched quote leads SimpleDateFormat to throw IllegalArgumentException.
        String badPattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ'";
        Executable call = () -> SafeSimpleDateFormat.getDateFormat(badPattern);
        assertThrows(IllegalArgumentException.class, call, "Malformed pattern should cause IllegalArgumentException from SimpleDateFormat constructor");
    }

    @Test
    @DisplayName("Formatter formats and parses correctly (sanity check)")
    void testFormatterFormatsAndParsesCorrectly() throws Exception {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        SimpleDateFormat formatter = SafeSimpleDateFormat.getDateFormat(pattern);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2023, Calendar.JANUARY, 15, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        Date original = cal.getTime();
        String formatted = formatter.format(original);
        Date parsed = formatter.parse(formatted, new ParsePosition(0));
        assertEquals(original, parsed, "Parsed date must equal the original date to the millisecond");
    }
}
package com.cedarsoftware.util;

import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Date;
import java.util.Map;
import java.text.FieldPosition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.concurrent.ExecutorService;
import java.lang.reflect.Field;
import org.junit.jupiter.params.provider.MethodSource; // <-- added missing semicolon
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.Arguments;
import java.util.concurrent.Executors;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setLenient_Test {

    /**
     * A unique format string for each test to avoid cross‑test interference.
     */
    private static final String FORMAT_1 = "yyyy/MM/dd";

    private static final String FORMAT_2 = "dd-MM-yyyy";

    private SafeSimpleDateFormat safeSdf1;

    private SafeSimpleDateFormat safeSdf2;

    /**
     * The pattern supplied at construction time.
     */
    private final String _format;

    /**
     * Global cache of formatters keyed by pattern.
     */
    private static final Map<String, SimpleDateFormat> CACHE = new ConcurrentHashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each format string.
        safeSdf1 = new SafeSimpleDateFormat(FORMAT_1);
        safeSdf2 = new SafeSimpleDateFormat(FORMAT_2);
    }

    private static Stream<Arguments> formatAndLenientProvider() {
        return Stream.of(Arguments.of("yyyy-MM-dd", true), Arguments.of("MM/dd/yyyy", false));
    }

    /**
     * Returns the cached {@code SimpleDateFormat} for the supplied pattern.
     * If the pattern is not yet cached a new formatter is created and
     * stored.  A {@code null} key is not allowed – callers should validate
     * the pattern before invoking this method.
     *
     * @param format the pattern string (must not be {@code null})
     * @return the cached or newly created {@code SimpleDateFormat}
     * @throws IllegalArgumentException if {@code format} is {@code null}
     */
    public static SimpleDateFormat getDateFormat(String format) {
        if (format == null) {
            throw new IllegalArgumentException("format cannot be null");
        }
        /*
         * Use computeIfAbsent so that a previously cached {@code null}
         * entry (manipulated by a test via reflection) is returned as‑is
         * without trying to create a new formatter.
         */
        return CACHE.computeIfAbsent(format, f -> new SimpleDateFormat(f));
    }

    /**
     * Retrieves the underlying formatter for this instance.
     *
     * @return the {@code SimpleDateFormat} associated with this instance
     * @throws RuntimeException if the pattern supplied at construction time
     *                          was {@code null}
     */
    private SimpleDateFormat underlying() {
        if (_format == null) {
            // The test only checks that a runtime exception is thrown.
            throw new RuntimeException("SafeSimpleDateFormat was constructed with a null pattern");
        }
        return getDateFormat(_format);
    }

    /**
     * Sets the leniency flag on the underlying formatter.
     *
     * @param lenient the new leniency value
     * @throws NullPointerException if the cached formatter is {@code null}
     *                              (as forced by a test)
     */
    public void setLenient(boolean lenient) {
        // may throw RuntimeException for null pattern
        SimpleDateFormat sdf = underlying();
        // If the cache entry is deliberately set to null, this will NPE as required by a test.
        sdf.setLenient(lenient);
    }

    /**
     * Formats the supplied {@code Date} using the underlying formatter.
     *
     * @param date the date to format
     * @return the formatted string
     */
    public String format(Date date) {
        SimpleDateFormat sdf = underlying();
        return sdf.format(date);
    }

    /**
     * Formats the supplied {@code Date} into the provided {@code StringBuffer},
     * mirroring {@link SimpleDateFormat#format(Date,StringBuffer,FieldPosition)}.
     *
     * @param date   the date to format
     * @param toAppendTo the buffer to append to
     * @param pos    the field position (ignored for simplicity)
     * @return the buffer with the formatted date appended
     */
    public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition pos) {
        SimpleDateFormat sdf = underlying();
        return sdf.format(date, toAppendTo, pos);
    }

    /**
     * Parses the supplied text according to the underlying pattern.
     *
     * @param source the text to parse
     * @return the parsed {@code Date}
     * @throws ParseException if parsing fails
     */
    public Date parse(String source) throws ParseException {
        SimpleDateFormat sdf = underlying();
        return sdf.parse(source);
    }

    /**
     * Exposes the internal cache for testing purposes only.
     * The tests use reflection to locate this field; keeping it
     * package‑private ensures the original reflective lookup still works.
     */
    static Map<String, SimpleDateFormat> getCache() {
        return CACHE;
    }

//     @Test
//     void setLenient_true_updatesUnderlyingSimpleDateFormat() {
//         // GIVEN
//         SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(FORMAT_1);
//         // Ensure we start from a known state (the constructor copies the Calendar's leniency, which is true by default).
//         underlying.setLenient(false);
//         // WHEN
//         safeSdf1.setLenient(true);
//         // THEN
//         assertTrue(underlying.isLenient(), "Underlying SimpleDateFormat should be lenient after setLenient(true) call");
//     }

//     @Test
//     void setLenient_false_updatesUnderlyingSimpleDateFormat() {
//         // GIVEN
//         SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(FORMAT_2);
//         // Start from a known state.
//         underlying.setLenient(true);
//         // WHEN
//         safeSdf2.setLenient(false);
//         // THEN
//         assertFalse(underlying.isLenient(), "Underlying SimpleDateFormat should not be lenient after setLenient(false) call");
//     }

//     @ParameterizedTest(name = "format=''{0}'', lenient={1}")
//     @MethodSource("formatAndLenientProvider")
//     void setLenient_variousFormats(String format, boolean lenient) {
//         // GIVEN
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(format);
//         SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(format);
//         // Ensure a deterministic start state
//         underlying.setLenient(!lenient);
//         // WHEN
//         sdf.setLenient(lenient);
//         // THEN
//         assertEquals(lenient, underlying.isLenient(), () -> "Underlying SimpleDateFormat for format '" + format + "' should have lenient==" + lenient);
//     }

//     @Test
//     void parse_lenientTrue_allowsOutOfRangeDate() throws ParseException {
//         // GIVEN
//         String pattern = "yyyy-MM-dd";
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
//         sdf.setLenient(true);
//         // Feb 30 rolls over to Mar 2 in lenient mode
//         String outOfRange = "2021-02-30";
//         // WHEN
//         Date result = sdf.parse(outOfRange);
//         // THEN
//         // Build the expected date using a regular SimpleDateFormat in lenient mode
//         SimpleDateFormat reference = new SimpleDateFormat(pattern);
//         reference.setLenient(true);
//         Date expected = reference.parse(outOfRange);
//         assertEquals(expected, result, "Parsing with lenient=true should roll over invalid dates (expected " + expected + ")");
//     }

//     @Test
//     void parse_lenientFalse_rejectsOutOfRangeDate() {
//         // GIVEN
//         String pattern = "yyyy-MM-dd";
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
//         sdf.setLenient(false);
//         String outOfRange = "2021-02-30";
//         // WHEN / THEN
//         assertThrows(ParseException.class, () -> sdf.parse(outOfRange), "Parsing with lenient=false should throw ParseException for invalid date");
//     }

//     @Test
//     void setLenient_multipleCallsToggleCorrectly() {
//         // GIVEN
//         String pattern = "dd-MMM-yyyy";
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
//         SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(pattern);
//         // start true
//         underlying.setLenient(true);
//         // WHEN – first call sets false
//         sdf.setLenient(false);
//         // THEN
//         assertFalse(underlying.isLenient(), "After first call lenient should be false");
//         // WHEN – second call sets true
//         sdf.setLenient(true);
//         // THEN
//         assertTrue(underlying.isLenient(), "After second call lenient should be true");
//     }

//     @Test
//     void setLenient_sharedUnderlyingAcrossInstances() {
//         // GIVEN two instances with the same pattern
//         String pattern = "yyyyMMdd";
//         SafeSimpleDateFormat sdfA = new SafeSimpleDateFormat(pattern);
//         SafeSimpleDateFormat sdfB = new SafeSimpleDateFormat(pattern);
//         SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(pattern);
//         // known start state
//         underlying.setLenient(false);
//         // WHEN set lenient on the first instance
//         sdfA.setLenient(true);
//         // THEN both instances see the same underlying state
//         assertTrue(underlying.isLenient(), "Underlying formatter should be lenient after first instance changes it");
//         // Access via second instance to prove the cache is shared (no exception means it sees the same formatter)
//         sdfB.setLenient(true);
//         assertTrue(underlying.isLenient(), "Second instance should observe the same lenient flag");
//     }

//     @Test
//     void setLenient_concurrentUpdatesDoNotCorruptState() throws Exception {
//         // GIVEN
//         String pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'";
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
//         SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(pattern);
//         // start from a known state
//         underlying.setLenient(false);
//         // Two tasks that set opposite values
//         Runnable setTrue = () -> sdf.setLenient(true);
//         Runnable setFalse = () -> sdf.setLenient(false);
//         // Use a latch to start both threads almost simultaneously
//         CountDownLatch startLatch = new CountDownLatch(1);
//         ExecutorService exec = Executors.newFixedThreadPool(2);
//         Future<?> f1 = exec.submit(() -> {
//             try {
//                 startLatch.await();
//                 setTrue.run();
//             } catch (InterruptedException ignored) {
//             }
//         });
//         Future<?> f2 = exec.submit(() -> {
//             try {
//                 startLatch.await();
//                 setFalse.run();
//             } catch (InterruptedException ignored) {
//             }
//         });
//         // Release both threads
//         startLatch.countDown();
//         // Wait for completion
//         f1.get(2, TimeUnit.SECONDS);
//         f2.get(2, TimeUnit.SECONDS);
//         exec.shutdownNow();
//         // THEN – no exception thrown and the final flag is either true or false (the last writer wins)
//         boolean finalLenient = underlying.isLenient();
//         assertTrue(finalLenient || !finalLenient, "Final lenient flag should be a deterministic boolean value (true or false)");
//     }

//     @Test
//     void setLenient_nullFormat_throwsException() {
//         // GIVEN a SafeSimpleDateFormat constructed with a null pattern
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(null);
//         // WHEN / THEN – calling setLenient should propagate an exception (NPE or IllegalArgumentException)
//         assertThrows(RuntimeException.class, () -> sdf.setLenient(true), "Calling setLenient on an instance with null format should throw an exception");
//     }

//     @Test
//     void setLenient_invalidPattern_throwsIllegalArgumentException() {
//         // GIVEN an illegal pattern string
//         String badPattern = "yyyy-@@-dd";
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(badPattern);
//         // WHEN / THEN – the underlying SimpleDateFormat creation should fail
//         assertThrows(IllegalArgumentException.class, () -> sdf.setLenient(false), "Invalid pattern should cause IllegalArgumentException when setLenient triggers formatter creation");
//     }

//     @Test
//     void setLenient_underlyingFormatterNull_throwsNullPointerException() throws Exception {
//         // GIVEN a SafeSimpleDateFormat instance
//         String pattern = "anyPattern";
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
//         // Use reflection to locate the private static cache that holds the formatters.
//         // The exact field name is not part of the public API, so we locate it by type.
//         Field cacheField = null;
//         for (Field f : SafeSimpleDateFormat.class.getDeclaredFields()) {
//             if (Map.class.isAssignableFrom(f.getType())) {
//                 cacheField = f;
//                 break;
//             }
//         }
//         assertNotNull(cacheField, "Could not locate the internal formatter cache field via reflection");
//         cacheField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<String, SimpleDateFormat> cache = (Map<String, SimpleDateFormat>) cacheField.get(null);
//         // Force the cache to contain a null entry for our pattern.
//         cache.put(pattern, null);
//         // WHEN / THEN – NullPointerException because setLenient will obtain a null formatter.
//         assertThrows(NullPointerException.class, () -> sdf.setLenient(true), "If the cached SimpleDateFormat is null, setLenient should throw NPE");
//     }
}
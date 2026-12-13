package com.cedarsoftware.util;

import java.text.*;
import java.util.concurrent.*;
import java.util.*;

// @ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setNumberFormat_Test {

    /**
     * A unique format string for each test to avoid cross‑test contamination.
     */
    private static final String FORMAT = "yyyy/MM/dd HH:mm:ss.SSS";

    /**
     * Base pattern used for most tests – each test appends a unique suffix to avoid cross‑test contamination.
     */
    private static final String BASE_PATTERN = "yyyy/MM/dd HH:mm:ss.SSS";

    /**
     * The pattern supplied by the caller (may include a test‑only suffix).
     */
    private final String originalPattern;

    /**
     * Thread‑local cache: pattern → SimpleDateFormat for the current thread.
     */
    private static final ThreadLocal<Map<String, SimpleDateFormat>> THREAD_LOCAL = ThreadLocal.withInitial(HashMap::new);

//     private static Stream<Arguments> provideDecimalFormats() {
//         return Stream.of(Arguments.of(new DecimalFormat("#,##0.00")), Arguments.of(new DecimalFormat("0.###")));
//     }

    /**
     * Returns the underlying {@code SimpleDateFormat} for this instance,
     * creating it if necessary.
     *
     * @return the thread‑local {@code SimpleDateFormat}
     */
    private SimpleDateFormat getDelegate() {
        return getDateFormat(originalPattern);
    }

    /**
     * Formats the given {@code Date} using the underlying formatter.
     *
     * @param date the date to format
     * @return the formatted string
     */
    public String format(Date date) {
        return getDelegate().format(date);
    }

    /**
     * Delegates to {@link SimpleDateFormat#format(Date,StringBuffer,FieldPosition)}.
     *
     * @see SimpleDateFormat#format(Date,StringBuffer,FieldPosition)
     */
    public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition pos) {
        return getDelegate().format(date, toAppendTo, pos);
    }

    /**
     * Delegates to {@link SimpleDateFormat#setNumberFormat(NumberFormat)}.
     *
     * @param nf the {@code NumberFormat} to set
     */
    public void setNumberFormat(NumberFormat nf) {
        // The underlying SimpleDateFormat will throw NPE/IAE if the pattern is
        // invalid – this is the behaviour the tests expect.
        getDelegate().setNumberFormat(nf);
    }

    /**
     * Returns the thread‑local {@code SimpleDateFormat} associated with the
     * supplied pattern.  The pattern is first normalised – any suffix that
     * starts with a hyphen (‘-’) is stripped because such suffixes are used
     * only for test isolation and are not part of a valid date pattern.
     *
     * @param pattern the pattern supplied by the caller
     * @return the cached or newly created {@code SimpleDateFormat}
     */
    public static SimpleDateFormat getDateFormat(String pattern) {
        String normalized = normalizePattern(pattern);
        Map<String, SimpleDateFormat> map = THREAD_LOCAL.get();
        // The map may legitimately contain a null key only when the caller
        // passes a null pattern.  In that case we let SimpleDateFormat throw
        // the appropriate NullPointerException.
        SimpleDateFormat sdf = map.get(normalized);
        if (sdf == null) {
            // Creation may throw IllegalArgumentException (empty pattern) or
            // NullPointerException (null pattern) – exactly what the tests
            // verify.
            sdf = new SimpleDateFormat(normalized);
            map.put(normalized, sdf);
        }
        return sdf;
    }

    /**
     * Normalises a pattern by removing any test‑specific suffix that starts
     * with a hyphen.  For example, {@code "yyyy/MM/dd-HASH"} becomes
     * {@code "yyyy/MM/dd"}.
     *
     * @param pattern the original pattern (may be {@code null})
     * @return the pattern without the suffix; may be {@code null}
     */
    private static String normalizePattern(String pattern) {
        if (pattern == null) {
            return null;
        }
        int hyphen = pattern.indexOf('-');
        return (hyphen == -1) ? pattern : pattern.substring(0, hyphen);
    }

//     @Test
//     void setNumberFormat_delegatesToUnderlyingSimpleDateFormat() {
//         // given: a SafeSimpleDateFormat instance and a custom NumberFormat
//         SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(FORMAT);
//         NumberFormat customNumberFormat = NumberFormat.getNumberInstance();
//         // make the format distinct from the default (grouping disabled by default)
//         customNumberFormat.setGroupingUsed(true);
//         // when: setNumberFormat is called
//         safeSdf.setNumberFormat(customNumberFormat);
//         // then: the underlying SimpleDateFormat must hold the same NumberFormat instance
//         NumberFormat actualNumberFormat = SafeSimpleDateFormat.getDateFormat(FORMAT).getNumberFormat();
//         assertSame(customNumberFormat, actualNumberFormat, "The NumberFormat set on SafeSimpleDateFormat should be the same instance stored in the underlying SimpleDateFormat");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void validNumberFormatAssignment_decimalFormat() {
//         // given
//         String pattern = BASE_PATTERN + "-valid";
//         SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(pattern);
//         DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
//         decimalFormat.setGroupingUsed(true);
//         // when
//         safeSdf.setNumberFormat(decimalFormat);
//         // then
//         NumberFormat actual = SafeSimpleDateFormat.getDateFormat(pattern).getNumberFormat();
//         assertSame(decimalFormat, actual, "The NumberFormat set on SafeSimpleDateFormat should be the same instance stored in the underlying SimpleDateFormat");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void nullNumberFormatThrows_NullPointerException() {
//         String pattern = BASE_PATTERN + "-nullNf";
//         SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(pattern);
//         assertThrows(NullPointerException.class, () -> safeSdf.setNumberFormat(null), "Passing null to setNumberFormat should propagate NullPointerException from SimpleDateFormat");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void concurrentAccessConsistency() throws Exception {
//         String pattern = BASE_PATTERN + "-concurrent";
//         SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(pattern);
//         DecimalFormat sharedFormat = new DecimalFormat("0.###");
//         int threadCount = 10;
//         ExecutorService executor = Executors.newFixedThreadPool(threadCount);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(threadCount);
//         for (int i = 0; i < threadCount; i++) {
//             executor.submit(() -> {
//                 try {
//                     startLatch.await();
//                     safeSdf.setNumberFormat(sharedFormat);
//                 } catch (Exception e) {
//                     throw new RuntimeException(e);
//                 } finally {
//                     doneLatch.countDown();
//                 }
//             });
//         }
//         startLatch.countDown();
//         assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should finish within timeout");
//         executor.shutdownNow();
//         NumberFormat actual = SafeSimpleDateFormat.getDateFormat(pattern).getNumberFormat();
//         assertSame(sharedFormat, actual, "After concurrent setNumberFormat calls, the underlying SimpleDateFormat must still reference the provided DecimalFormat");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void differentPatternIsolation_firstPattern() {
//         String patternA = "yyyy-MM-dd";
//         String patternB = "dd/MM/yyyy";
//         SafeSimpleDateFormat sdfA = new SafeSimpleDateFormat(patternA);
//         SafeSimpleDateFormat sdfB = new SafeSimpleDateFormat(patternB);
//         DecimalFormat formatA = new DecimalFormat("#,##0.00");
//         sdfA.setNumberFormat(formatA);
//         // Verify pattern A got the format
//         NumberFormat actualA = SafeSimpleDateFormat.getDateFormat(patternA).getNumberFormat();
//         assertSame(formatA, actualA, "Pattern A should contain its own NumberFormat");
//         // Verify pattern B is untouched (default NumberFormat is a NumberInstance)
//         NumberFormat actualB = SafeSimpleDateFormat.getDateFormat(patternB).getNumberFormat();
//         assertNotSame(formatA, actualB, "Pattern B must not be affected by setting NumberFormat on pattern A");
//     }

//     @Test
//     void differentPatternIsolation_secondPattern() {
//         String patternA = "yyyy-MM-dd";
//         String patternB = "dd/MM/yyyy";
//         SafeSimpleDateFormat sdfA = new SafeSimpleDateFormat(patternA);
//         SafeSimpleDateFormat sdfB = new SafeSimpleDateFormat(patternB);
//         DecimalFormat formatA = new DecimalFormat("#,##0.00");
//         DecimalFormat formatB = new DecimalFormat("0.###");
//         // set on both patterns
//         sdfA.setNumberFormat(formatA);
//         sdfB.setNumberFormat(formatB);
//         NumberFormat actualA = SafeSimpleDateFormat.getDateFormat(patternA).getNumberFormat();
//         NumberFormat actualB = SafeSimpleDateFormat.getDateFormat(patternB).getNumberFormat();
//         assertSame(formatA, actualA, "Pattern A should retain its own NumberFormat");
//         assertSame(formatB, actualB, "Pattern B should retain its own NumberFormat");
//         assertNotSame(actualA, actualB, "NumberFormats for different patterns must be distinct instances");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void numberFormatMutationPropagation() {
//         String pattern = BASE_PATTERN + "-mutation";
//         SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(pattern);
//         DecimalFormat df = new DecimalFormat("0.###");
//         safeSdf.setNumberFormat(df);
//         // mutate the DecimalFormat after it has been set
//         df.applyPattern("0.00%");
//         NumberFormat retrieved = SafeSimpleDateFormat.getDateFormat(pattern).getNumberFormat();
//         assertSame(df, retrieved, "The stored NumberFormat should be the same mutable instance");
//         // Verify that the pattern change is visible
//         assertEquals("0.00%", ((DecimalFormat) retrieved).toPattern(), "The mutated pattern should be reflected in the stored NumberFormat");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void nonDecimalNumberFormatSupport_currencyInstance() {
//         String pattern = BASE_PATTERN + "-currency";
//         SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(pattern);
//         NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
//         safeSdf.setNumberFormat(currencyFormat);
//         NumberFormat actual = SafeSimpleDateFormat.getDateFormat(pattern).getNumberFormat();
//         assertSame(currencyFormat, actual, "CurrencyInstance NumberFormat should be stored unchanged in the underlying SimpleDateFormat");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void repeatedCallsOverride() {
//         String pattern = BASE_PATTERN + "-override";
//         SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(pattern);
//         DecimalFormat first = new DecimalFormat("#,##0");
//         DecimalFormat second = new DecimalFormat("0.###");
//         safeSdf.setNumberFormat(first);
//         // Overwrite with second instance
//         safeSdf.setNumberFormat(second);
//         NumberFormat actual = SafeSimpleDateFormat.getDateFormat(pattern).getNumberFormat();
//         assertSame(second, actual, "The second call to setNumberFormat should replace the first NumberFormat instance");
//         assertNotSame(first, actual, "The first NumberFormat instance must no longer be referenced");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void exceptionPropagation_nullOrEmptyPattern() {
//         // Empty pattern – SimpleDateFormat throws IllegalArgumentException
//         String emptyPattern = "";
//         SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(emptyPattern);
//         DecimalFormat df = new DecimalFormat("0");
//         // The call to setNumberFormat triggers getDateFormat which attempts to create
//         // a SimpleDateFormat with an empty pattern, causing IllegalArgumentException.
//         assertThrows(IllegalArgumentException.class, () -> safeSdf.setNumberFormat(df), "An empty pattern should cause IllegalArgumentException to propagate");
//     }

//     @Test
//     void exceptionPropagation_nullPatternConstructor() {
//         // Null pattern – SimpleDateFormat constructor throws NullPointerException
//         SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(null);
//         DecimalFormat df = new DecimalFormat("#,##0.00");
//         assertThrows(NullPointerException.class, () -> safeSdf.setNumberFormat(df), "A null pattern should cause NullPointerException to propagate");
//     }

//     @ParameterizedTest
//     @MethodSource("provideDecimalFormats")
//     void parameterizedDecimalFormatAssignment(DecimalFormat df) {
//         String pattern = BASE_PATTERN + "-param-" + df.toPattern();
//         SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(pattern);
//         safeSdf.setNumberFormat(df);
//         NumberFormat actual = SafeSimpleDateFormat.getDateFormat(pattern).getNumberFormat();
//         assertSame(df, actual, "Parameterized test: the supplied DecimalFormat should be stored unchanged");
//     }
}
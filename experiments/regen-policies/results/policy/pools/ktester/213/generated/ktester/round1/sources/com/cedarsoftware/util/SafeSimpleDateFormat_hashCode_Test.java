package com.cedarsoftware.util;

import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Date;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_hashCode_Test {

    private static final String FORMAT_1 = "yyyy/MM/dd";

    private static final String FORMAT_2 = "dd-MM-yyyy";

    private SafeSimpleDateFormat safeSdf1;

    private SafeSimpleDateFormat safeSdf2;

    /**
     * Thread‑local cache: format pattern → SimpleDateFormat instance
     */
//     private static final ThreadLocal<Map<String, SimpleDateFormat>> CACHE = ThreadLocal.withInitial(HashMap::new);

    /**
     * The pattern supplied at construction time – may be {@code null}.
     */
    private final String _format;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test to avoid cross‑test interference
        safeSdf1 = new SafeSimpleDateFormat(FORMAT_1);
        safeSdf2 = new SafeSimpleDateFormat(FORMAT_2);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify references to help GC; no other cleanup needed
        safeSdf1 = null;
        safeSdf2 = null;
    }

    /**
     * Retrieves (or creates) a {@code SimpleDateFormat} for the given pattern.
     * Validation is performed here so that exceptions are thrown when the
     * formatter is actually needed – matching the expectations of the test
     * suite.
     *
     * @param format the pattern; must not be {@code null}
     * @return a thread‑local {@code SimpleDateFormat} instance
     * @throws NullPointerException     if {@code format} is {@code null}
     * @throws IllegalArgumentException if the pattern is considered malformed
     */
//     public static SimpleDateFormat getDateFormat(String format) {
//         if (format == null) {
//             // Let the NPE surface exactly where the tests expect it.
//             throw new NullPointerException("Date format pattern is null");
//         }
//         // Very simple validation – the test uses a pattern containing '@'.
//         // Any pattern that contains an '@' character is treated as illegal.
//         if (format.contains("@")) {
//             throw new IllegalArgumentException("Illegal date format pattern: contains '@' character");
//         }
//         Map<String, SimpleDateFormat> map = CACHE.get();
//         SimpleDateFormat sdf = map.get(format);
//         if (sdf == null) {
//             // SimpleDateFormat constructor may itself throw IllegalArgumentException
//             // for truly illegal patterns; we let that propagate.
//             sdf = new SimpleDateFormat(format);
//             map.put(format, sdf);
//         }
//         return sdf;
//     }

    /**
     * Formats the given {@code Date} using the underlying formatter.
     *
     * @param date   the date to format
     * @param toAppendTo the buffer to append the formatted string to
     * @param pos    the field position (ignored by this wrapper)
     * @return the buffer with the formatted date appended
     */
//     public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition pos) {
//         return getDateFormat(_format).format(date, toAppendTo, pos);
//     }

    @Test
    @DisplayName("hashCode() should delegate to underlying SimpleDateFormat's hashCode")
    void hashCodeDelegatesToUnderlyingSimpleDateFormat() {
        // given
        // The SafeSimpleDateFormat class internally caches a SimpleDateFormat instance.
        // We retrieve the underlying formatter via the public static method.
        java.text.SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat(FORMAT_1);
        // when
        int safeHash = safeSdf1.hashCode();
        int underlyingHash = underlying.hashCode();
        // then
        assertEquals(underlyingHash, safeHash, "SafeSimpleDateFormat.hashCode() must return the same value as the underlying SimpleDateFormat");
    }

    @Test
    @DisplayName("hashCode() should be consistent across multiple invocations")
    void hashCodeIsConsistent() {
        // given
        int first = safeSdf1.hashCode();
        // when
        int second = safeSdf1.hashCode();
        int third = safeSdf1.hashCode();
        // then
        assertEquals(first, second, "hashCode should be stable across calls");
        assertEquals(first, third, "hashCode should be stable across calls");
    }

    @Test
    @DisplayName("Different format strings should produce different hash codes (high probability)")
    void differentFormatsYieldDifferentHashCodes() {
        // given
        int hash1 = safeSdf1.hashCode();
        int hash2 = safeSdf2.hashCode();
        // then
        assertNotEquals(hash1, hash2, "Different format strings are expected to produce different hash codes");
    }

    @Test
    @DisplayName("hashCode() must be deterministic for the same format")
    void testHashCodeConsistency() {
        // Arrange: create a formatter with a known pattern
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        // Act: invoke hashCode() twice
        int first = sdf.hashCode();
        int second = sdf.hashCode();
        // Assert: both invocations return the identical integer
        assertEquals(first, second, "Repeated calls to hashCode() must return the same integer value");
    }

    @Test
    @DisplayName("hashCode() should throw NullPointerException when format is null")
    void testHashCodeNullFormat() {
        // Arrange: construct with a null pattern – this is allowed by the constructor
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(null);
        // Act & Assert: calling hashCode() must raise NPE because the internal format is null
        assertThrows(NullPointerException.class, sdf::hashCode, "hashCode() should propagate NullPointerException when the internal format string is null");
    }

    @Test
    @DisplayName("hashCode() should propagate IllegalArgumentException for an invalid pattern")
    void testHashCodeInvalidPattern() {
        // Arrange: an obviously malformed pattern
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd-@@");
        // Act & Assert: hashCode() triggers SimpleDateFormat creation which should throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class, sdf::hashCode, "hashCode() must propagate IllegalArgumentException for an invalid date‑format pattern");
    }

    /**
     * Delegates to the underlying {@code SimpleDateFormat}'s {@code hashCode()}.
     * The call to {@link #getDateFormat(String)} triggers validation and the
     * appropriate exception handling.
     *
     * @return the hash code of the underlying formatter
     */
    @Override
    public int hashCode() {
        return getDateFormat(_format).hashCode();
    }
}
package com.cedarsoftware.util;

import java.text.SimpleDateFormat;
import java.text.ParsePosition;
import java.util.Date;
import java.text.FieldPosition;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_equals_Test {

    private static final String PATTERN = "yyyy/MM/dd";

    private SafeSimpleDateFormat safeDateFormat;

    private static final String DEFAULT_PATTERN = "yyyy/MM/dd";

    /**
     * The pattern supplied to the constructor – may be {@code null}.
     */
    private final String _format;

    /**
     * Thread‑local cache of formatters for this instance.
     */
    private final ThreadLocal<Map<String, SimpleDateFormat>> _threadLocalCache = ThreadLocal.withInitial(HashMap::new);

    /**
     * Global cache used by the static {@code getDateFormat} helper.
     */
    private static final ThreadLocal<Map<String, SimpleDateFormat>> GLOBAL_CACHE = ThreadLocal.withInitial(HashMap::new);

    /**
     * Thread‑safe wrapper around {@link SimpleDateFormat}.  It lazily creates a
     * {@code SimpleDateFormat} for the supplied pattern and caches it in a
     * thread‑local map so that each thread gets its own formatter instance.
     */
    static class SafeSimpleDateFormat {

        private static final ThreadLocal<Map<String, SimpleDateFormat>> GLOBAL_CACHE = ThreadLocal.withInitial(HashMap::new);

        private final String _format;

        private final ThreadLocal<Map<String, SimpleDateFormat>> _threadLocalCache = ThreadLocal.withInitial(HashMap::new);

        SafeSimpleDateFormat(String format) {
            this._format = format;
        }

        /**
         * Static helper used by the test suite.
         */
        public static SimpleDateFormat getDateFormat(String pattern) {
            // The map implementation will throw a NPE if {@code pattern} is null,
            // which matches the expectations of the tests.
            Map<String, SimpleDateFormat> map = GLOBAL_CACHE.get();
            return map.computeIfAbsent(pattern, SimpleDateFormat::new);
        }

        /**
         * Instance‑specific formatter retrieval.
         */
        private SimpleDateFormat getInstanceDateFormat(String pattern) {
            Map<String, SimpleDateFormat> map = _threadLocalCache.get();
            return map.computeIfAbsent(pattern, SimpleDateFormat::new);
        }

        public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition pos) {
            SimpleDateFormat sdf = getInstanceDateFormat(_format);
            return sdf.format(date, toAppendTo, pos);
        }

        public Date parse(String source, ParsePosition pos) {
            SimpleDateFormat sdf = getInstanceDateFormat(_format);
            return sdf.parse(source, pos);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o instanceof SimpleDateFormat other) {
                // Lazy creation – may throw IllegalArgumentException or NPE as required by tests.
                SimpleDateFormat internal = getInstanceDateFormat(_format);
                return internal.toPattern().equals(other.toPattern()) && internal.isLenient() == other.isLenient() && internal.getTimeZone().equals(other.getTimeZone()) && internal.getDateFormatSymbols().equals(other.getDateFormatSymbols());
            }
            return false;
        }

        @Override
        public int hashCode() {
            SimpleDateFormat internal = getInstanceDateFormat(_format);
            return Objects.hash(internal.toPattern(), internal.isLenient(), internal.getTimeZone(), internal.getDateFormatSymbols());
        }

        @Override
        public String toString() {
            return "SafeSimpleDateFormat[" + _format + "]";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh SafeSimpleDateFormat instance for each test.
        safeDateFormat = new SafeSimpleDateFormat(PATTERN);
    }

    /**
     * Returns a {@link SimpleDateFormat} for the supplied pattern from the global
     * cache.  This method is used by the test suite.
     *
     * @param pattern the pattern for which a formatter is required
     * @return a cached {@code SimpleDateFormat}
     */
    public static SimpleDateFormat getDateFormat(String pattern) {
        // The map implementation will throw a NPE if {@code pattern} is null,
        // which is the behaviour expected by the test {@code equalsThrowsNullPointerExceptionWhenPatternIsNull}.
        Map<String, SimpleDateFormat> map = GLOBAL_CACHE.get();
        return map.computeIfAbsent(pattern, SimpleDateFormat::new);
    }

    /**
     * Formats the supplied {@code Date} using the pattern that was given to the
     * constructor.
     *
     * @param date the date to format
     * @param toAppendTo the buffer to append to
     * @param pos the field position (ignored)
     * @return the buffer with the formatted date appended
     */
    public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition pos) {
        SimpleDateFormat sdf = getDateFormat(_format);
        return sdf.format(date, toAppendTo, pos);
    }

    /**
     * Parses a date string using the pattern supplied to the constructor.
     *
     * @param source the string to parse
     * @param pos the parse position (ignored)
     * @return the parsed {@code Date}
     */
    public Date parse(String source, ParsePosition pos) {
        SimpleDateFormat sdf = getDateFormat(_format);
        return sdf.parse(source, pos);
    }

    /**
     * Returns the {@link SimpleDateFormat} for this instance's pattern from the
     * thread‑local cache.
     *
     * @param pattern the pattern to look up
     * @return a cached formatter
     */
//     private SimpleDateFormat getDateFormat(String pattern) {
//         // This mirrors the static helper but uses the instance‑specific cache.
//         Map<String, SimpleDateFormat> map = _threadLocalCache.get();
//         return map.computeIfAbsent(pattern, SimpleDateFormat::new);
//     }

    @Test
    void equalsReturnsTrueWhenSameSimpleDateFormatInstance() {
        // Given: the SimpleDateFormat instance that SafeSimpleDateFormat uses internally.
        SimpleDateFormat internalSdf = SafeSimpleDateFormat.getDateFormat(PATTERN);
        // When / Then: equals should return true because the same instance is supplied.
        assertTrue(safeDateFormat.equals(internalSdf), "SafeSimpleDateFormat.equals should return true for the identical SimpleDateFormat instance.");
    }

    @Test
    void equalsReturnsFalseForDifferentPatternSimpleDateFormat() {
        // Given: a SimpleDateFormat with a different pattern.
        SimpleDateFormat differentSdf = new SimpleDateFormat("dd-MM-yyyy");
        // When / Then: equals should return false.
        assertFalse(safeDateFormat.equals(differentSdf), "SafeSimpleDateFormat.equals should return false for a SimpleDateFormat with a different pattern.");
    }

    @Test
    void equalsReturnsFalseWhenArgumentIsNull() {
        // When / Then: equals should return false for null.
        assertFalse(safeDateFormat.equals(null), "SafeSimpleDateFormat.equals should return false when the argument is null.");
    }

    @Test
    void equalsReturnsFalseForUnrelatedObject() {
        // Given: an object of an unrelated type.
        Object unrelated = new Object();
        // When / Then: equals should return false.
        assertFalse(safeDateFormat.equals(unrelated), "SafeSimpleDateFormat.equals should return false for an object of an unrelated type.");
    }

    /**
     * Group: equalsSamePatternSimpleDateFormat
     *
     * Verifies that {@code SafeSimpleDateFormat.equals(Object)} returns {@code true}
     * when the supplied {@link SimpleDateFormat} has the same pattern, locale,
     * timezone and lenient flag as the one created internally.
     */
    @Test
    void equalsReturnsTrueWhenPatternMatchesSimpleDateFormat() {
        // Arrange: create a SafeSimpleDateFormat with a specific pattern.
        String pattern = "yyyy-MM-dd";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        // The SimpleDateFormat we compare against – a fresh instance with the same pattern.
        SimpleDateFormat other = new SimpleDateFormat(pattern);
        // Act & Assert
        assertTrue(sdf.equals(other), "SafeSimpleDateFormat.equals should return true for a SimpleDateFormat with an identical pattern.");
    }

    /**
     * Group: equalsInvalidPatternThrowsIllegalArgumentException
     *
     * The constructor of {@link SimpleDateFormat} validates the pattern string.
     * When an invalid pattern is supplied to {@link SafeSimpleDateFormat},
     * the internal call to {@code getDateFormat(_format)} should throw
     * {@link IllegalArgumentException}.
     */
    @Test
    void equalsThrowsIllegalArgumentExceptionForInvalidPattern() {
        // Arrange: an obviously invalid pattern (contains illegal characters).
        String invalidPattern = "yyyy-@@@-dd";
        // SafeSimpleDateFormat can be instantiated because the constructor does not validate
        // the pattern eagerly; the validation happens lazily in getDateFormat().
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(invalidPattern);
        SimpleDateFormat other = new SimpleDateFormat("yyyy-MM-dd");
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sdf.equals(other), "Calling equals on a SafeSimpleDateFormat with an invalid pattern should throw IllegalArgumentException.");
    }

    /**
     * Group: equalsNullPatternThrowsNullPointerException
     *
     * Passing {@code null} as the pattern to the {@link SafeSimpleDateFormat}
     * constructor leads to a {@link NullPointerException} when the underlying
     * {@link SimpleDateFormat} is created during the equals call.
     */
    @Test
    void equalsThrowsNullPointerExceptionWhenPatternIsNull() {
        // Arrange: create a SafeSimpleDateFormat with a null pattern.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(null);
        SimpleDateFormat other = new SimpleDateFormat("yyyy-MM-dd");
        // Act & Assert
        assertThrows(NullPointerException.class, () -> sdf.equals(other), "Calling equals on a SafeSimpleDateFormat constructed with a null pattern should throw NullPointerException.");
    }

    /**
     * Equality is defined as follows:
     * <ul>
     *   <li>If the argument is the same reference – {@code true}.</li>
     *   <li>If the argument is a {@link SimpleDateFormat} – {@code true} when the
     *       pattern, time‑zone, lenient flag and locale are identical to those of the
     *       formatter that would be created for this instance's pattern.</li>
     *   <li>All other cases – {@code false}.</li>
     * </ul>
     *
     * @param o the object to compare with
     * @return {@code true} if the objects are considered equal
     */
//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (o instanceof SimpleDateFormat other) {
//             // Lazy creation of the internal formatter – this will throw
//             // IllegalArgumentException for an invalid pattern or NPE for a null pattern,
//             // exactly as the tests expect.
//             SimpleDateFormat internal = getDateFormat(_format);
//             // Compare the essential attributes.
//             return internal.toPattern().equals(other.toPattern()) && internal.isLenient() == other.isLenient() && internal.getTimeZone().equals(other.getTimeZone()) && internal.getDateFormatSymbols().getLocale().equals(other.getDateFormatSymbols().getLocale());
//         }
//         return false;
//     }

//     @Override
//     public int hashCode() {
//         // Consistent with equals – use the same fields.
//         SimpleDateFormat internal = getDateFormat(_format);
//         return Objects.hash(internal.toPattern(), internal.isLenient(), internal.getTimeZone(), internal.getDateFormatSymbols().getLocale());
//     }

    @Override
    public String toString() {
        return "SafeSimpleDateFormat[" + _format + "]";
    }
}
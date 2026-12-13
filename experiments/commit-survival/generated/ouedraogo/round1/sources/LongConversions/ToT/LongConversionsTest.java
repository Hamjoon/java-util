package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.time.LocalTime;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link LongConversions}.
 *
 * The class under test has a single static method:
 * <pre>
 *     static LocalTime toLocalTime(Object from, Converter converter)
 * </pre>
 *
 * The method:
 * <ul>
 *   <li>expects {@code from} to be a {@link Long} representing milliseconds since midnight</li>
 *   <li>converts the value to nanoseconds and creates a {@link LocalTime}</li>
 *   <li>throws {@link IllegalArgumentException} when the millisecond value is out of the valid range
 *       (0 ≤ millis ≤ 86 399 999)</li>
 *   <li>does not use the {@code converter} argument (it may be {@code null})</li>
 * </ul>
 *
 * The tests cover:
 * <ol>
 *   <li>Typical conversion values</li>
 *   <li>Boundary values (zero and the maximum valid millisecond)</li>
 *   <li>Invalid values (negative and beyond the day limit)</li>
 *   <li>Incorrect input type (non‑Long)</li>
 *   <li>Passing {@code null} for the unused {@code Converter}</li>
 * </ol>
 */
public class LongConversionsTest {

    /** Helper to compute the expected {@link LocalTime} from milliseconds. */
    private static LocalTime expectedFromMillis(long millis) {
        return LocalTime.ofNanoOfDay(millis * 1_000_000L);
    }

    /* --------------------------------------------------------------
     *  1. Typical conversion
     * -------------------------------------------------------------- */
    @Test
    public void toLocalTime_TypicalValue() {
        Long millis = 12_345L;                       // 12.345 seconds after midnight
        LocalTime expected = expectedFromMillis(millis);
        LocalTime actual = LongConversions.toLocalTime(millis, null);
        assertEquals("Conversion of a typical millisecond value failed", expected, actual);
    }

    /* --------------------------------------------------------------
     *  2. Edge case – zero milliseconds (midnight)
     * -------------------------------------------------------------- */
    @Test
    public void toLocalTime_ZeroMillis() {
        Long millis = 0L;
        LocalTime expected = expectedFromMillis(millis);
        LocalTime actual = LongConversions.toLocalTime(millis, null);
        assertEquals("Midnight (0 ms) conversion failed", expected, actual);
    }

    /* --------------------------------------------------------------
     *  3. Edge case – maximum valid millisecond of a day
     *     86_399_999 ms == 23:59:59.999
     * -------------------------------------------------------------- */
    @Test
    public void toLocalTime_MaximumValidMillis() {
        Long millis = 86_399_999L;
        LocalTime expected = expectedFromMillis(millis);
        LocalTime actual = LongConversions.toLocalTime(millis, null);
        assertEquals("Maximum valid millisecond conversion failed", expected, actual);
    }

    /* --------------------------------------------------------------
     *  4. Error scenario – negative millisecond value
     * -------------------------------------------------------------- */
    @Test
    public void toLocalTime_NegativeMillis_ThrowsIllegalArgumentException() {
        Long millis = -1L;
        try {
            LongConversions.toLocalTime(millis, null);
            fail("Expected IllegalArgumentException for negative millisecond value");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                       allOf(containsString("Input value [-1]"),
                             containsString("must be >= 0 && <= 86399999")));
        }
    }

    /* --------------------------------------------------------------
     *  5. Error scenario – millisecond value exceeds the day length
     * -------------------------------------------------------------- */
    @Test
    public void toLocalTime_ExceedsDayMillis_ThrowsIllegalArgumentException() {
        Long millis = 86_400_000L; // exactly one day, which is invalid for LocalTime
        try {
            LongConversions.toLocalTime(millis, null);
            fail("Expected IllegalArgumentException for millisecond value beyond end of day");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                       allOf(containsString("Input value [86400000]"),
                             containsString("must be >= 0 && <= 86399999")));
        }
    }

    /* --------------------------------------------------------------
     *  6. Error scenario – input object is not a Long (ClassCastException)
     * -------------------------------------------------------------- */
    @Test
    public void toLocalTime_NonLongInput_ThrowsClassCastException() {
        Integer notALong = 1234; // Integer, not Long
        try {
            LongConversions.toLocalTime(notALong, null);
            fail("Expected ClassCastException when input is not a Long");
        } catch (ClassCastException e) {
            // expected – the method casts without checking the type
        }
    }

    /* --------------------------------------------------------------
     *  7. Verify that a null Converter does not affect conversion
     * -------------------------------------------------------------- */
    @Test
    public void toLocalTime_NullConverter_IsIgnored() {
        Long millis = 5_000L; // 5 seconds after midnight
        LocalTime expected = expectedFromMillis(millis);
        LocalTime actual = LongConversions.toLocalTime(millis, null);
        assertEquals("Conversion should succeed even when Converter is null", expected, actual);
    }
}

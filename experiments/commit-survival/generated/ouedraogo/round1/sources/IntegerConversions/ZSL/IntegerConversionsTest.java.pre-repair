package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.IntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.time.LocalTime;
import static org.junit.Assert.*;

public class IntegerConversionsTest {

    // Helper to create a default Converter instance – the conversion we are testing does not depend on any custom options.
    private Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /**
     * Verify that a range of millisecond values are correctly transformed into {@link LocalTime}
     * by delegating to {@code LongConversions.toLocalTime}.
     */
    @Test
    public void testValidMillisecondConversions() {
        Converter converter = defaultConverter();

        // A few representative values (including edge of day)
        int[] msValues = {
                0,                      // midnight
                1,                      // 1 millisecond after midnight
                999,                    // just before the next second
                1_000,                  // exactly 1 second
                60_000,                 // 1 minute
                3_600_000,              // 1 hour
                12_345_678,             // arbitrary time
                86_399_999              // last millisecond of the day (23:59:59.999)
        };

        for (int ms : msValues) {
            LocalTime expected = LocalTime.ofNanoOfDay(((long) ms) * 1_000_000L);
            LocalTime actual = IntegerConversions.toLocalTime(ms, converter);
            assertEquals("Conversion failed for ms=" + ms, expected, actual);
        }
    }

    /**
     * The method casts the {@code from} argument to {@link Integer}. Supplying a different
     * type must result in a {@link ClassCastException}.
     */
    @Test(expected = ClassCastException.class)
    public void testNonIntegerFromThrowsClassCastException() {
        Converter converter = defaultConverter();
        // Pass a Long instead of Integer – the cast inside the method should fail.
        IntegerConversions.toLocalTime(Long.valueOf(123L), converter);
    }

    /**
     * Passing {@code null} for the {@code from} argument should result in a {@link NullPointerException}
     * because the cast to {@link Integer} dereferences a null reference.
     */
    @Test(expected = NullPointerException.class)
    public void testNullFromThrowsNullPointerException() {
        Converter converter = defaultConverter();
        IntegerConversions.toLocalTime(null, converter);
    }

    /**
     * Passing {@code null} for the {@code converter} argument should also result in a
     * {@link NullPointerException} when the delegated {@code LongConversions.toLocalTime}
     * attempts to use the converter.
     */
    @Test(expected = NullPointerException.class)
    public void testNullConverterThrowsNullPointerException() {
        // The {@code from} argument is a valid Integer, but the converter is null.
        IntegerConversions.toLocalTime(Integer.valueOf(0), null);
    }

    /**
     * Verify that the method correctly handles negative millisecond values.
     * The expected behaviour of {@code LongConversions.toLocalTime} for negative
     * values is to produce a {@link LocalTime} that represents the negative offset
     * from midnight (which results in a time on the previous day). We calculate the
     * expected result using the same formula the library uses.
     */
    @Test
    public void testNegativeMillisecondConversion() {
        Converter converter = defaultConverter();

        int negativeMs = -1; // -1 millisecond should map to 23:59:59.999 of the previous day
        // Normalise to positive nanoseconds within a 24‑hour period
        long nanosInDay = 24L * 60 * 60 * 1_000_000_000L;
        long adjustedNanos = ((long) negativeMs * 1_000_000L) % nanosInDay;
        if (adjustedNanos < 0) {
            adjustedNanos += nanosInDay;
        }
        LocalTime expected = LocalTime.ofNanoOfDay(adjustedNanos);
        LocalTime actual = IntegerConversions.toLocalTime(negativeMs, converter);
        assertEquals("Negative millisecond conversion failed", expected, actual);
    }
}

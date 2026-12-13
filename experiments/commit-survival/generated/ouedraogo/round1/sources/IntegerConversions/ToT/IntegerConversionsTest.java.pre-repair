package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.IntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.DateTimeException;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerConversionsTest {

    /** Helper to create a default Converter instance. */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /**
     * Typical case – converting 0 ms (midnight) to {@link LocalTime}.
     */
    @Test
    public void testZeroMilliseconds() {
        Integer from = 0;                     // 0 ms after start of day
        LocalTime expected = LocalTime.MIDNIGHT;

        LocalTime actual = IntegerConversions.toLocalTime(from, defaultConverter());

        assertEquals("Conversion of 0 ms should yield MIDNIGHT", expected, actual);
    }

    /**
     * Typical case – converting noon (12 hours * 60 min * 60 sec * 1000 ms).
     */
    @Test
    public void testNoonMilliseconds() {
        Integer from = 12 * 60 * 60 * 1000;   // 12 hours in milliseconds
        LocalTime expected = LocalTime.NOON;

        LocalTime actual = IntegerConversions.toLocalTime(from, defaultConverter());

        assertEquals("Conversion of noon milliseconds should yield 12:00", expected, actual);
    }

    /**
     * Edge case – the largest millisecond value that still maps to a valid {@link LocalTime}
     * (23:59:59.999).  This verifies that the conversion does not overflow the day boundary.
     */
    @Test
    public void testMaximumValidMilliseconds() {
        // 23 hours, 59 minutes, 59 seconds, 999 milliseconds
        Integer from = (23 * 60 * 60 * 1000) + (59 * 60 * 1000) + (59 * 1000) + 999;
        LocalTime expected = LocalTime.of(23, 59, 59, 999_000_000); // 999 ms = 999 000 000 ns

        LocalTime actual = IntegerConversions.toLocalTime(from, defaultConverter());

        assertEquals("Conversion of max‑day milliseconds should yield 23:59:59.999", expected, actual);
    }

    /**
     * Edge case – negative millisecond values are not representable as a {@link LocalTime}
     * and should result in a {@link DateTimeException} (thrown by the underlying
     * {@code LongConversions.toLocalTime} implementation).
     */
    @Test(expected = DateTimeException.class)
    public void testNegativeMillisecondsThrows() {
        Integer from = -1; // negative value
        IntegerConversions.toLocalTime(from, defaultConverter());
    }

    /**
     * Error scenario – the {@code from} argument is not an {@link Integer}.
     * The method casts directly to {@code Integer} and therefore must throw a
     * {@link ClassCastException}.
     */
    @Test(expected = ClassCastException.class)
    public void testNonIntegerFromThrowsClassCastException() {
        String from = "not an integer";
        IntegerConversions.toLocalTime(from, defaultConverter());
    }

    /**
     * Error scenario – the {@code from} argument is {@code null}.
     * The cast to {@code Integer} will trigger a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testNullFromThrowsNullPointerException() {
        Object from = null;
        IntegerConversions.toLocalTime(from, defaultConverter());
    }

    /**
     * Error scenario – the {@code converter} argument is {@code null}.
     * The underlying {@code LongConversions.toLocalTime} expects a non‑null converter,
     * so a {@link NullPointerException} should be propagated.
     */
    @Test(expected = NullPointerException.class)
    public void testNullConverterThrowsNullPointerException() {
        Integer from = 0;
        IntegerConversions.toLocalTime(from, null);
    }
}

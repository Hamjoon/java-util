package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.IntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LongConversions;
import org.junit.Test;

import java.time.LocalTime;

import static org.junit.Assert.*;

public class IntegerConversionsTest {

    /**
     * Helper method to create a default {@link Converter} instance.
     * The default options are sufficient for the built‑in conversions
     * (e.g., {@code Long} → {@code LocalTime}) used by {@code IntegerConversions}.
     */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toLocalTime_convertsZeroMilliseconds() {
        Converter converter = defaultConverter();
        Integer input = 0; // 0 ms since start of day
        LocalTime expected = LocalTime.of(0, 0, 0, 0);

        LocalTime result = IntegerConversions.toLocalTime(input, converter);

        assertEquals("Zero milliseconds should map to midnight", expected, result);
    }

    @Test
    public void toLocalTime_convertsExactMinute() {
        Converter converter = defaultConverter();
        Integer input = 60_000; // 60,000 ms = 1 minute
        LocalTime expected = LocalTime.of(0, 1);

        LocalTime result = IntegerConversions.toLocalTime(input, converter);

        assertEquals("60,000 ms should map to 00:01", expected, result);
    }

    @Test
    public void toLocalTime_convertsExactHour() {
        Converter converter = defaultConverter();
        Integer input = 3_600_000; // 3,600,000 ms = 1 hour
        LocalTime expected = LocalTime.of(1, 0);

        LocalTime result = IntegerConversions.toLocalTime(input, converter);

        assertEquals("3,600,000 ms should map to 01:00", expected, result);
    }

    @Test
    public void toLocalTime_convertsWithMillisecondsRemainder() {
        Converter converter = defaultConverter();
        // 1 hour, 2 minutes, 3 seconds and 456 milliseconds
        int ms = (int) ( (1 * 60 * 60 * 1000)   // hour
                       + (2 * 60 * 1000)       // minutes
                       + (3 * 1000)            // seconds
                       + 456 );                 // milliseconds

        LocalTime expected = LocalTime.of(1, 2, 3, 456_000_000); // 456 ms = 456,000,000 ns

        LocalTime result = IntegerConversions.toLocalTime(ms, converter);

        assertEquals("Mixed time components should be converted correctly", expected, result);
    }

    @Test
    public void toLocalTime_matchesLongConversionsResult() {
        Converter converter = defaultConverter();
        Integer input = 123_456; // arbitrary value

        // Expected result obtained by calling the LongConversions method directly
        LocalTime expected = LongConversions.toLocalTime((long) input, converter);

        LocalTime result = IntegerConversions.toLocalTime(input, converter);

        assertEquals("IntegerConversions should delegate to LongConversions unchanged", expected, result);
    }

    @Test(expected = NullPointerException.class)
    public void toLocalTime_nullInput_throwsNPE() {
        Converter converter = defaultConverter();
        IntegerConversions.toLocalTime(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void toLocalTime_nonIntegerInput_throwsClassCastException() {
        Converter converter = defaultConverter();
        // Passing a Long forces the cast inside the method to fail
        IntegerConversions.toLocalTime(Long.valueOf(1000L), converter);
    }

    @Test(expected = java.time.DateTimeException.class)
    public void toLocalTime_negativeMilliseconds_throwsDateTimeException() {
        Converter converter = defaultConverter();
        Integer negativeMs = -1; // -1 ms is not representable as a LocalTime
        IntegerConversions.toLocalTime(negativeMs, converter);
    }
}

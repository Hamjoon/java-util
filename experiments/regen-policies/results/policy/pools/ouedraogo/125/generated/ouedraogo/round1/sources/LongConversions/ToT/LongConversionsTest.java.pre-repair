package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.time.LocalTime;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LongConversionsTest {

    // Helper to create a dummy Converter – the implementation is irrelevant for LongConversions
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toLocalTimeTypicalValue() {
        // 1 hour, 2 minutes, 3 seconds, 456 milliseconds
        long millis = 1L * 60 * 60 * 1000      // 1 hour
                    + 2L * 60 * 1000          // 2 minutes
                    + 3L * 1000               // 3 seconds
                    + 456L;                   // 456 ms

        LocalTime expected = LocalTime.of(1, 2, 3, 456_000_000);
        LocalTime actual = LongConversions.toLocalTime(millis, dummyConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void toLocalTimeZeroMillis() {
        long millis = 0L;
        LocalTime expected = LocalTime.MIDNIGHT;
        LocalTime actual = LongConversions.toLocalTime(millis, dummyConverter());

        assertEquals(expected, actual);
    }

    @Test
    public void toLocalTimeMaximumValidMillis() {
        // 86,399,999 ms = 23:59:59.999
        long millis = 86_399_999L;
        LocalTime expected = LocalTime.of(23, 59, 59, 999_000_000);
        LocalTime actual = LongConversions.toLocalTime(millis, dummyConverter());

        assertEquals(expected, actual);
    }

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Test
    public void toLocalTimeOverflowMillisThrowsIllegalArgumentException() {
        // 86,400,000 ms would be 24:00:00 which is out of range for LocalTime
        long millis = 86_400_000L;

        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage(containsString("Input value [86_400_000] for conversion to LocalTime must be >= 0 && <= 86399999"));

        LongConversions.toLocalTime(millis, dummyConverter());
    }

    @Test
    public void toLocalTimeNegativeMillisThrowsIllegalArgumentException() {
        long millis = -1L;

        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage(containsString("Input value [-1] for conversion to LocalTime must be >= 0 && <= 86399999"));

        LongConversions.toLocalTime(millis, dummyConverter());
    }

    @Test
    public void toLocalTimeNonLongObjectThrowsClassCastException() {
        Object notALong = "12345";

        thrown.expect(ClassCastException.class);
        LongConversions.toLocalTime(notALong, dummyConverter());
    }

    @Test
    public void toLocalTimeConverterArgumentCanBeNull() {
        // The method does not use the converter argument, so null should be acceptable.
        long millis = 10_000L; // 10 seconds
        LocalTime expected = LocalTime.ofSecondOfDay(10);
        LocalTime actual = LongConversions.toLocalTime(millis, null);

        assertEquals(expected, actual);
    }
}

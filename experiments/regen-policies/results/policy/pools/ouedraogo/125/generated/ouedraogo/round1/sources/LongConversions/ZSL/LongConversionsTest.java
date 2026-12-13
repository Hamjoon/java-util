package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalTime;

import static org.junit.Assert.*;

public class LongConversionsTest {

    /** Helper method to create a dummy Converter – the implementation under test does not use it. */
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToLocalTimeZeroMillis() {
        Long input = 0L;
        LocalTime expected = LocalTime.ofNanoOfDay(0L);
        LocalTime actual = LongConversions.toLocalTime(input, dummyConverter());
        assertEquals("Conversion of 0 ms should yield midnight", expected, actual);
    }

    @Test
    public void testToLocalTimeOneSecond() {
        Long input = 1_000L; // 1000 milliseconds = 1 second
        LocalTime expected = LocalTime.of(0, 0, 1, 0);
        LocalTime actual = LongConversions.toLocalTime(input, dummyConverter());
        assertEquals("Conversion of 1000 ms should yield 00:00:01", expected, actual);
    }

    @Test
    public void testToLocalTimeJustBeforeMidnight() {
        Long input = 86_399_999L; // one millisecond before 24 hours
        // 86_399_999 ms = 23:59:59.999
        LocalTime expected = LocalTime.of(23, 59, 59, 999_000_000);
        LocalTime actual = LongConversions.toLocalTime(input, dummyConverter());
        assertEquals("Conversion of max allowed ms should yield 23:59:59.999", expected, actual);
    }

    @Test
    public void testToLocalTimeMaximumAllowed() {
        Long input = 86_399_998L; // two milliseconds before 24 hours
        // 86_399_998 ms = 23:59:59.998
        LocalTime expected = LocalTime.of(23, 59, 59, 998_000_000);
        LocalTime actual = LongConversions.toLocalTime(input, dummyConverter());
        assertEquals("Conversion of 86_399_998 ms should yield 23:59:59.998", expected, actual);
    }

    @Test
    public void testToLocalTimeNegativeMillisThrows() {
        Long input = -1L;
        try {
            LongConversions.toLocalTime(input, dummyConverter());
            fail("Expected IllegalArgumentException for negative milliseconds");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the offending value",
                    e.getMessage().contains("Input value [-1]"));
        }
    }

    @Test
    public void testToLocalTimeExceedsMaximumThrows() {
        Long input = 86_400_000L; // exactly 24 hours, which is out of range
        try {
            LongConversions.toLocalTime(input, dummyConverter());
            fail("Expected IllegalArgumentException for milliseconds equal to 24h");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention the upper bound",
                    e.getMessage().contains("must be >= 0 && <= 86399999"));
        }
    }

    @Test
    public void testToLocalTimeInvalidObjectTypeThrowsClassCastException() {
        Integer notALong = 12345; // not a Long, will cause ClassCastException before validation
        try {
            LongConversions.toLocalTime(notALong, dummyConverter());
            fail("Expected ClassCastException when passing non‑Long object");
        } catch (ClassCastException e) {
            // Expected path – nothing more to assert
        }
    }
}

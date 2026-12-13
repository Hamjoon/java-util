package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.time.LocalTime;
import static org.junit.Assert.*;

public class LongConversionsTest {

    /** Helper to create a dummy Converter – the implementation is not used by LongConversions. */
    private Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testZeroMillisConvertsToMidnight() {
        Long millis = 0L;
        LocalTime result = LongConversions.toLocalTime(millis, dummyConverter());
        assertEquals("Midnight should be returned for 0 ms", LocalTime.MIDNIGHT, result);
    }

    @Test
    public void testTypicalMillisConversion() {
        Long millis = 12_345L; // 12.345 seconds
        LocalTime expected = LocalTime.ofNanoOfDay(millis * 1_000_000L);
        LocalTime result = LongConversions.toLocalTime(millis, dummyConverter());
        assertEquals("12,345 ms should be converted to 00:00:12.345", expected, result);
    }

    @Test
    public void testMaximumValidMillisConversion() {
        Long maxMillis = 86_399_999L; // last millisecond of the day
        LocalTime expected = LocalTime.of(23, 59, 59, 999_000_000);
        LocalTime result = LongConversions.toLocalTime(maxMillis, dummyConverter());
        assertEquals("Maximum valid millisecond should map to 23:59:59.999", expected, result);
    }

    @Test
    public void testNegativeMillisThrowsIllegalArgumentException() {
        Long negative = -1L;
        try {
            LongConversions.toLocalTime(negative, dummyConverter());
            fail("Expected IllegalArgumentException for negative millisecond value");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the invalid value",
                    e.getMessage().contains("[" + negative + "]"));
        }
    }

    @Test
    public void testMillisBeyondDayThrowsIllegalArgumentException() {
        Long tooLarge = 86_400_000L; // 24 hours exactly – out of range
        try {
            LongConversions.toLocalTime(tooLarge, dummyConverter());
            fail("Expected IllegalArgumentException for millisecond value beyond a day");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the invalid value",
                    e.getMessage().contains("[" + tooLarge + "]"));
        }
    }

    @Test
    public void testNonLongInputCausesClassCastException() {
        Integer notALong = 12345;
        try {
            LongConversions.toLocalTime(notALong, dummyConverter());
            fail("Expected ClassCastException when input is not a Long");
        } catch (ClassCastException e) {
            // Expected path – the method casts the input to Long directly.
        }
    }

    @Test
    public void testNullConverterIsAccepted() {
        Long millis = 1_000L; // 1 second
        // The converter argument is not used; passing null should still work.
        LocalTime result = LongConversions.toLocalTime(millis, null);
        LocalTime expected = LocalTime.ofNanoOfDay(millis * 1_000_000L);
        assertEquals("Conversion should succeed even when converter is null", expected, result);
    }
}

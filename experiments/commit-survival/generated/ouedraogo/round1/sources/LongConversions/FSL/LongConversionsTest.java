package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LongConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.LocalTime;

import static org.junit.Assert.*;

public class LongConversionsTest {

    // Helper to create a dummy Converter (the implementation is not used by LongConversions)
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToLocalTime_ZeroMillis_ReturnsMidnight() {
        LocalTime result = LongConversions.toLocalTime(0L, dummyConverter());
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    public void testToLocalTime_TypicalValue() {
        long millis = 12_345L; // 12.345 seconds
        LocalTime expected = LocalTime.ofNanoOfDay(millis * 1_000_000L);
        LocalTime result = LongConversions.toLocalTime(millis, dummyConverter());
        assertEquals(expected, result);
    }

    @Test
    public void testToLocalTime_MaximumAllowedMillis() {
        long maxMillis = 86_399_999L; // one millisecond before next day
        LocalTime expected = LocalTime.ofNanoOfDay(maxMillis * 1_000_000L);
        LocalTime result = LongConversions.toLocalTime(maxMillis, dummyConverter());
        assertEquals(expected, result);
    }

    @Test
    public void testToLocalTime_NullConverter_IsIgnored() {
        // The converter argument is not used; passing null must still work.
        LocalTime result = LongConversions.toLocalTime(0L, null);
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    public void testToLocalTime_NullFrom_ThrowsIllegalArgumentException() {
        try {
            LongConversions.toLocalTime(null, dummyConverter());
            fail("Expected IllegalArgumentException for null 'from' value");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Input value [null]"));
        }
    }

    @Test
    public void testToLocalTime_NegativeMillis_ThrowsIllegalArgumentException() {
        long negative = -1L;
        try {
            LongConversions.toLocalTime(negative, dummyConverter());
            fail("Expected IllegalArgumentException for negative millis");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Input value [" + negative + "]"));
        }
    }

    @Test
    public void testToLocalTime_AboveMaximumMillis_ThrowsIllegalArgumentException() {
        long tooLarge = 86_400_000L; // exactly one day, which is out of range
        try {
            LongConversions.toLocalTime(tooLarge, dummyConverter());
            fail("Expected IllegalArgumentException for millis > 86,399,999");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Input value [" + tooLarge + "]"));
        }
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalTime_NonLongObject_ThrowsClassCastException() {
        // Passing an Integer will cause a ClassCastException before the try/catch block.
        LongConversions.toLocalTime(Integer.valueOf(123), dummyConverter());
    }

    @Test
    public void testToLocalTime_MillisConvertedToCorrectNanoseconds() {
        // Verify the conversion factor (1 ms = 1_000_000 ns) by checking a known value.
        long millis = 1L; // 1 millisecond
        LocalTime expected = LocalTime.ofNanoOfDay(1_000_000L);
        LocalTime result = LongConversions.toLocalTime(millis, dummyConverter());
        assertEquals(expected, result);
    }
}

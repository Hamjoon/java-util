package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.LocalTime;
import java.time.DateTimeException;
import org.junit.Test;
import static org.junit.Assert.*;

public class LongConversionsTest {

    /** Helper to create a dummy Converter – the implementation is irrelevant for the tests. */
    private static Converter dummyConverter() {
        // Converter has a public constructor taking ConverterOptions.
        // Using default options is sufficient because LongConversions does not use the converter.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testZeroMillisConvertsToMidnight() {
        Long millis = 0L;
        LocalTime result = LongConversions.toLocalTime(millis, dummyConverter());
        assertEquals("Midnight should be represented as 00:00", LocalTime.MIDNIGHT, result);
    }

    @Test
    public void testTypicalMillisConversion() {
        // 12:34:56.789 -> (12*3600 + 34*60 + 56) seconds = 45296 seconds
        // millis = 45296 * 1000 + 789 = 45,296,789
        Long millis = 45_296_789L;
        LocalTime expected = LocalTime.of(12, 34, 56, 789_000_000);
        LocalTime actual = LongConversions.toLocalTime(millis, dummyConverter());
        assertEquals("Conversion of typical timestamp failed", expected, actual);
    }

    @Test
    public void testMaximumAllowedMillisConversion() {
        // Maximum allowed millis = 86,399,999 (one millisecond before next day)
        Long maxMillis = 86_399_999L;
        // This corresponds to 23:59:59.999
        LocalTime expected = LocalTime.of(23, 59, 59, 999_000_000);
        LocalTime actual = LongConversions.toLocalTime(maxMillis, dummyConverter());
        assertEquals("Conversion of maximum allowed millis failed", expected, actual);
    }

    @Test
    public void testNegativeMillisThrowsIllegalArgumentException() {
        Long negative = -1L;
        try {
            LongConversions.toLocalTime(negative, dummyConverter());
            fail("Expected IllegalArgumentException for negative millis");
        } catch (IllegalArgumentException e) {
            // Verify message contains the offending value
            assertTrue(e.getMessage().contains("Input value [-1]"));
            // Verify the cause is a DateTimeException (thrown by LocalTime.ofNanoOfDay)
            assertNotNull("Cause should be present", e.getCause());
            assertTrue(e.getCause() instanceof DateTimeException);
        }
    }

    @Test
    public void testTooLargeMillisThrowsIllegalArgumentException() {
        Long tooLarge = 86_400_000L; // exactly one day in millis – out of range
        try {
            LongConversions.toLocalTime(tooLarge, dummyConverter());
            fail("Expected IllegalArgumentException for millis exceeding the day length");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Input value [86400000]"));
            assertNotNull(e.getCause());
            assertTrue(e.getCause() instanceof DateTimeException);
        }
    }

    @Test(expected = ClassCastException.class)
    public void testNonLongInputCausesClassCastException() {
        // The method casts the input to Long without checking; passing a String should trigger ClassCastException.
        String notALong = "12345";
        LongConversions.toLocalTime(notALong, dummyConverter());
    }
}

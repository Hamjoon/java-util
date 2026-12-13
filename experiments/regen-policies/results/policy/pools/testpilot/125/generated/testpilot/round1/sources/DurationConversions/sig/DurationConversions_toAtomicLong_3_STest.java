package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DurationConversions#toAtomicLong(Object, Converter)}.
 */
public class DurationConversions_toAtomicLong_3_STest {

    @Test
    public void testToAtomicLong() {
        // --------------------------------------------------------------------
        // 1) Convert a java.time.Duration – the method should return the number
        //    of milliseconds wrapped in an AtomicLong.
        // --------------------------------------------------------------------
        Duration duration = Duration.ofSeconds(3, 500_000_000); // 3.5 seconds = 3500 ms
        Converter mockConverter = Mockito.mock(Converter.class);

        AtomicLong fromDuration = DurationConversions.toAtomicLong(duration, mockConverter);
        assertNotNull("Result must not be null", fromDuration);
        assertEquals("Duration should be converted to milliseconds", 3500L, fromDuration.get());

        // The converter must not be consulted for a Duration instance.
        Mockito.verifyZeroInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 2) Convert a Number – the numeric value should be used directly.
        // --------------------------------------------------------------------
        Long number = 12_345L;
        AtomicLong fromNumber = DurationConversions.toAtomicLong(number, mockConverter);
        assertNotNull(fromNumber);
        assertEquals("Number should be transferred unchanged", 12_345L, fromNumber.get());

        // --------------------------------------------------------------------
        // 3) Convert a String that represents a number – it should be parsed.
        // --------------------------------------------------------------------
        String numericString = "6789";
        AtomicLong fromString = DurationConversions.toAtomicLong(numericString, mockConverter);
        assertNotNull(fromString);
        assertEquals("String should be parsed to a long", 6_789L, fromString.get());

        // Verify that the mock converter was never invoked for any of the above
        // conversions (the method handles these types itself).
        Mockito.verifyZeroInteractions(mockConverter);
    }
}

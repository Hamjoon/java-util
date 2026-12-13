package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toLocalTime(Object, Converter)}.
 */
public class BigDecimalConversions_toLocalTime_4_STest {

    @Test
    public void testToLocalTime() {
        // Arrange – a mock Converter (the method under test does not use it for the cases we cover)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should yield null
        assertNull("Null source must return null",
                BigDecimalConversions.toLocalTime(null, mockConverter));

        // 2. Passing a LocalTime should return the same instance (no conversion needed)
        LocalTime now = LocalTime.now().withNano(0); // strip nanos for deterministic equality
        assertSame("Passing a LocalTime should return the same instance",
                now, BigDecimalConversions.toLocalTime(now, mockConverter));

        // 3. A BigDecimal representing whole seconds since midnight should be parsed correctly
        int secondsSinceMidnight = 12 * 3600 + 34 * 60 + 56; // 45296 seconds
        BigDecimal bdSeconds = new BigDecimal(secondsSinceMidnight);
        LocalTime expected = LocalTime.of(12, 34, 56);
        LocalTime actual = BigDecimalConversions.toLocalTime(bdSeconds, mockConverter);
        assertEquals("BigDecimal seconds should be parsed to LocalTime.of(12,34,56)",
                expected, actual);

        // 4. A BigDecimal with a fractional part should produce the correct nanosecond component
        BigDecimal bdWithNanos = new BigDecimal("45296.123456789"); // .123456789 seconds = 123,456,789 nanos
        LocalTime expectedNanos = LocalTime.of(12, 34, 56, 123_456_789);
        LocalTime actualNanos = BigDecimalConversions.toLocalTime(bdWithNanos, mockConverter);
        assertEquals("BigDecimal with fractional seconds should be parsed to the correct LocalTime with nanos",
                expectedNanos, actualNanos);
    }
}

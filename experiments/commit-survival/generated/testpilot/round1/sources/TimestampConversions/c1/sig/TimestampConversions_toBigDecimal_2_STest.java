package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import java.math.BigDecimal;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code TimestampConversions.toBigDecimal(Object, Converter)} method.
 */
public class TimestampConversions_toBigDecimal_2_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a known timestamp with both milliseconds and sub‑millisecond (nanosecond) part
        long millis = 1_622_548_800_123L;          // 2021‑06‑01 12:00:00.123 UTC
        int nanos   = 456_789_000;                // adds 0.456789 seconds → 0.789 milliseconds
        Timestamp ts = new Timestamp(millis);
        ts.setNanos(nanos);                       // Timestamp stores the full nanosecond value

        // A mock Converter – the conversion path for Timestamp should never delegate to it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: perform the conversion
        BigDecimal actual = TimestampConversions.toBigDecimal(ts, mockConverter);

        // Expected value:
        //   whole milliseconds part: 1622548800123
        //   fractional part from nanos: (nanos % 1_000_000) = 789_000 → 0.789 milliseconds
        //   => 1622548800123.789
        BigDecimal expected = new BigDecimal("1622548800123.789");

        // Assert: the conversion result matches the expected BigDecimal
        assertEquals("BigDecimal conversion of Timestamp is incorrect",
                     0, expected.compareTo(actual));

        // Verify that the mock Converter was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
